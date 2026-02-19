package cn.bugstack.ai.domain.yyy.service;

import cn.bugstack.ai.domain.yyy.model.entity.HealthAnalysisCommandEntity;
import cn.bugstack.ai.domain.yyy.model.entity.HealthNotificationEntity;
import cn.bugstack.ai.domain.yyy.model.entity.StudentHealthRecordEntity;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyEmitter;

import java.util.List;

/**
 * 心理健康检测服务接口
 *
 * @author xiaofuge bugstack.cn @小傅哥
 */
public interface IHealthDetectionService {

    /**
     * 分析心理咨询记录 - 通过AI智能体（LoRA微调模型）分析咨询内容，识别风险等级
     *
     * @param command 分析命令实体
     * @param emitter SSE流式输出
     */
    void analyzeHealthRecord(HealthAnalysisCommandEntity command, ResponseBodyEmitter emitter) throws Exception;

    /**
     * 触发Excel导出 - 通过MCP服务将心理状态数据写入Excel
     *
     * @param recordIds 需要导出的记录ID列表
     */
    void exportToExcel(List<String> recordIds) throws Exception;

    /**
     * 触发高风险通知 - 通过MCP服务自动发送邮件给相关负责人
     *
     * @param recordId 记录ID
     */
    void notifyHighRisk(String recordId) throws Exception;

    /**
     * 查询学生心理健康记录
     */
    List<StudentHealthRecordEntity> queryStudentRecords(String studentId);

    /**
     * 查询高风险未通知记录
     */
    List<StudentHealthRecordEntity> queryHighRiskUnnotified();

    /**
     * 查询通知日志
     */
    List<HealthNotificationEntity> queryNotificationLogs(String recordId);

    /**
     * 查询所有记录
     */
    List<StudentHealthRecordEntity> queryAllRecords();

    /**
     * 重试失败的通知
     */
    void retryFailedNotifications() throws Exception;

    /**
     * 批量导出未导出的记录到Excel
     */
    void exportUnexportedToExcel() throws Exception;

}
