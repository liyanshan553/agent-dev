package cn.bugstack.ai.domain.yyy.service;

import cn.bugstack.ai.domain.agent.model.entity.ExecuteCommandEntity;
import cn.bugstack.ai.domain.agent.service.IAgentDispatchService;
import cn.bugstack.ai.domain.yyy.adapter.repository.IHealthDetectionRepository;
import cn.bugstack.ai.domain.yyy.model.entity.HealthAnalysisCommandEntity;
import cn.bugstack.ai.domain.yyy.model.entity.HealthNotificationEntity;
import cn.bugstack.ai.domain.yyy.model.entity.StudentHealthRecordEntity;
import cn.bugstack.ai.domain.yyy.model.valobj.NotificationTypeEnumVO;
import cn.bugstack.ai.domain.yyy.model.valobj.RiskLevelEnumVO;
import cn.bugstack.ai.domain.yyy.model.valobj.SendStatusEnumVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyEmitter;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * 心理健康检测服务实现
 * <p>
 * 核心流程：
 * 1. 接收咨询记录 → 调用LoRA微调模型分析 → 识别风险等级
 * 2. 心理状态通过MCP服务自动写入Excel
 * 3. 识别到高风险学生时，通过MCP服务自动发送邮件给相关负责人
 *
 * @author xiaofuge bugstack.cn @小傅哥
 */
@Slf4j
@Service
public class HealthDetectionService implements IHealthDetectionService {

    @Resource
    private IHealthDetectionRepository healthDetectionRepository;

    @Resource
    private IAgentDispatchService agentDispatchService;

    @Override
    public void analyzeHealthRecord(HealthAnalysisCommandEntity command, ResponseBodyEmitter emitter) throws Exception {
        log.info("开始分析学生心理健康记录，studentId: {}, studentName: {}", command.getStudentId(), command.getStudentName());

        // 1. 构建AI分析提示词 - 使用LoRA微调模型的专用提示
        String analysisPrompt = buildAnalysisPrompt(command);

        // 2. 通过Agent调度服务执行AI分析
        ExecuteCommandEntity executeCommand = ExecuteCommandEntity.builder()
                .aiAgentId(command.getAiAgentId())
                .message(analysisPrompt)
                .sessionId(command.getSessionId())
                .maxStep(4)
                .build();

        // 3. 调度AI智能体执行分析（SSE流式输出）
        agentDispatchService.dispatch(executeCommand, emitter);

        log.info("心理健康分析任务已提交，studentId: {}", command.getStudentId());
    }

    @Override
    public void exportToExcel(List<String> recordIds) throws Exception {
        log.info("开始导出心理健康记录到Excel，记录数: {}", recordIds.size());

        List<StudentHealthRecordEntity> records = new ArrayList<>();
        for (String recordId : recordIds) {
            StudentHealthRecordEntity record = healthDetectionRepository.queryByRecordId(recordId);
            if (record != null) {
                records.add(record);
            }
        }

        if (records.isEmpty()) {
            log.warn("未找到需要导出的记录");
            return;
        }

        // 构建MCP Excel导出命令 - 通过Agent执行MCP工具
        String excelCommand = buildExcelExportCommand(records);
        ExecuteCommandEntity executeCommand = ExecuteCommandEntity.builder()
                .aiAgentId("health-agent")
                .message(excelCommand)
                .sessionId(UUID.randomUUID().toString())
                .maxStep(2)
                .build();

        ResponseBodyEmitter emitter = new ResponseBodyEmitter(Long.MAX_VALUE);
        agentDispatchService.dispatch(executeCommand, emitter);

        // 更新导出状态
        for (StudentHealthRecordEntity record : records) {
            record.setExcelExported(true);
            healthDetectionRepository.updateHealthRecord(record);
        }

        log.info("Excel导出完成，已导出{}条记录", records.size());
    }

    @Override
    public void notifyHighRisk(String recordId) throws Exception {
        log.info("开始发送高风险学生通知，recordId: {}", recordId);

        StudentHealthRecordEntity record = healthDetectionRepository.queryByRecordId(recordId);
        if (record == null) {
            log.warn("未找到记录，recordId: {}", recordId);
            return;
        }

        if (!record.isHighRisk()) {
            log.info("该记录非高风险，无需通知，recordId: {}, riskLevel: {}", recordId, record.getRiskLevel());
            return;
        }

        // 1. 构建邮件通知内容
        String emailContent = buildEmailNotificationContent(record);
        String emailSubject = String.format("【心理健康预警】学生%s - %s级别预警", record.getStudentName(), record.getRiskLevel().getInfo());

        // 2. 创建通知记录
        HealthNotificationEntity notification = HealthNotificationEntity.builder()
                .notificationId(UUID.randomUUID().toString().replace("-", ""))
                .recordId(recordId)
                .studentId(record.getStudentId())
                .studentName(record.getStudentName())
                .riskLevel(record.getRiskLevel().getCode())
                .notificationType(NotificationTypeEnumVO.EMAIL)
                .recipient("counselor@school.edu")
                .subject(emailSubject)
                .content(emailContent)
                .sendStatus(SendStatusEnumVO.SENDING)
                .retryCount(0)
                .build();

        healthDetectionRepository.saveNotificationLog(notification);

        // 3. 通过MCP服务发送邮件 - 构建Agent命令
        String emailCommand = buildEmailSendCommand(emailSubject, emailContent, notification.getRecipient());
        ExecuteCommandEntity executeCommand = ExecuteCommandEntity.builder()
                .aiAgentId("health-agent")
                .message(emailCommand)
                .sessionId(UUID.randomUUID().toString())
                .maxStep(2)
                .build();

        try {
            ResponseBodyEmitter emitter = new ResponseBodyEmitter(Long.MAX_VALUE);
            agentDispatchService.dispatch(executeCommand, emitter);

            // 更新通知状态为成功
            healthDetectionRepository.updateNotificationStatus(notification.getNotificationId(),
                    SendStatusEnumVO.SUCCESS.getCode(), null);

            // 更新记录的通知标记
            record.setEmailNotified(true);
            healthDetectionRepository.updateHealthRecord(record);

            notification.setSendStatus(SendStatusEnumVO.SUCCESS);
            notification.setSendTime(LocalDateTime.now());

            log.info("高风险通知发送成功，recordId: {}, studentName: {}", recordId, record.getStudentName());

        } catch (Exception e) {
            log.error("高风险通知发送失败，recordId: {}, error: {}", recordId, e.getMessage(), e);
            healthDetectionRepository.updateNotificationStatus(notification.getNotificationId(),
                    SendStatusEnumVO.FAILED.getCode(), e.getMessage());
            throw e;
        }
    }

    @Override
    public List<StudentHealthRecordEntity> queryStudentRecords(String studentId) {
        return healthDetectionRepository.queryByStudentId(studentId);
    }

    @Override
    public List<StudentHealthRecordEntity> queryHighRiskUnnotified() {
        return healthDetectionRepository.queryHighRiskUnnotified();
    }

    @Override
    public List<HealthNotificationEntity> queryNotificationLogs(String recordId) {
        return healthDetectionRepository.queryNotificationsByRecordId(recordId);
    }

    @Override
    public List<StudentHealthRecordEntity> queryAllRecords() {
        return healthDetectionRepository.queryAllRecords();
    }

    @Override
    public void retryFailedNotifications() throws Exception {
        List<HealthNotificationEntity> failedNotifications = healthDetectionRepository.queryFailedNotifications();
        log.info("重试失败通知，共{}条", failedNotifications.size());

        for (HealthNotificationEntity notification : failedNotifications) {
            if (notification.getRetryCount() >= 3) {
                log.warn("通知重试次数已达上限，跳过，notificationId: {}", notification.getNotificationId());
                continue;
            }

            try {
                notifyHighRisk(notification.getRecordId());
            } catch (Exception e) {
                log.error("重试通知失败，notificationId: {}", notification.getNotificationId(), e);
            }
        }
    }

    @Override
    public void exportUnexportedToExcel() throws Exception {
        List<StudentHealthRecordEntity> records = healthDetectionRepository.queryUnexportedRecords();
        if (records.isEmpty()) {
            log.info("无未导出记录");
            return;
        }

        List<String> recordIds = new ArrayList<>();
        for (StudentHealthRecordEntity record : records) {
            recordIds.add(record.getRecordId());
        }

        exportToExcel(recordIds);
    }

    /**
     * 构建AI分析提示词 - LoRA微调模型专用
     */
    private String buildAnalysisPrompt(HealthAnalysisCommandEntity command) {
        return String.format(
                "你是一个专业的心理健康分析助手，基于LoRA微调训练，擅长识别学生心理状态。\n\n" +
                "请分析以下心理咨询记录，并输出结构化评估结果：\n\n" +
                "【学生信息】\n" +
                "- 学生ID：%s\n" +
                "- 学生姓名：%s\n" +
                "- 咨询师：%s\n\n" +
                "【咨询内容】\n%s\n\n" +
                "请按照以下格式输出分析结果：\n" +
                "1. **风险评分**：0-100分（0为最安全，100为最危急）\n" +
                "2. **风险等级**：normal/low/medium/high/critical\n" +
                "3. **情绪标签**：识别到的情绪状态（如焦虑、抑郁、压力、孤独等）\n" +
                "4. **风险因素**：具体的风险点分析\n" +
                "5. **建议措施**：针对性的干预建议\n\n" +
                "请使用MCP工具完成以下操作：\n" +
                "- 调用Excel MCP工具，将分析结果写入心理健康记录Excel文件\n" +
                "- 如果风险评分>=70（高风险），调用邮件MCP工具发送预警邮件给相关负责人",
                command.getStudentId(),
                command.getStudentName(),
                command.getCounselorName(),
                command.getCounselingContent()
        );
    }

    /**
     * 构建MCP Excel导出命令
     */
    private String buildExcelExportCommand(List<StudentHealthRecordEntity> records) {
        StringBuilder sb = new StringBuilder();
        sb.append("请使用Excel MCP工具，将以下心理健康记录导出到Excel文件：\n\n");
        sb.append("文件名：心理健康检测报告_").append(LocalDateTime.now().toLocalDate()).append(".xlsx\n\n");
        sb.append("| 学生ID | 学生姓名 | 风险等级 | 风险评分 | 情绪标签 | 分析时间 |\n");
        sb.append("|--------|----------|----------|----------|----------|----------|\n");

        for (StudentHealthRecordEntity record : records) {
            sb.append(String.format("| %s | %s | %s | %d | %s | %s |\n",
                    record.getStudentId(),
                    record.getStudentName(),
                    record.getRiskLevel() != null ? record.getRiskLevel().getInfo() : "未知",
                    record.getRiskScore() != null ? record.getRiskScore() : 0,
                    record.getEmotionTags() != null ? String.join(",", record.getEmotionTags()) : "",
                    LocalDateTime.now().toLocalDate()
            ));
        }

        return sb.toString();
    }

    /**
     * 构建邮件通知内容
     */
    private String buildEmailNotificationContent(StudentHealthRecordEntity record) {
        return String.format(
                "【心理健康预警通知】\n\n" +
                "尊敬的负责人：\n\n" +
                "系统检测到以下学生存在心理健康风险，请及时关注：\n\n" +
                "学生信息：\n" +
                "- 学生ID：%s\n" +
                "- 学生姓名：%s\n" +
                "- 风险等级：%s\n" +
                "- 风险评分：%d/100\n" +
                "- 情绪标签：%s\n" +
                "- 风险因素：%s\n\n" +
                "AI建议措施：\n%s\n\n" +
                "请尽快采取相应的干预措施。\n\n" +
                "--- AI智能心理健康检测系统",
                record.getStudentId(),
                record.getStudentName(),
                record.getRiskLevel() != null ? record.getRiskLevel().getInfo() : "未知",
                record.getRiskScore() != null ? record.getRiskScore() : 0,
                record.getEmotionTags() != null ? String.join("、", record.getEmotionTags()) : "无",
                record.getRiskFactors() != null ? String.join("、", record.getRiskFactors()) : "无",
                record.getSuggestions() != null ? record.getSuggestions() : "暂无"
        );
    }

    /**
     * 构建MCP邮件发送命令
     */
    private String buildEmailSendCommand(String subject, String content, String recipient) {
        return String.format(
                "请使用邮件MCP工具发送以下预警邮件：\n\n" +
                "收件人：%s\n" +
                "主题：%s\n\n" +
                "邮件正文：\n%s",
                recipient, subject, content
        );
    }

}
