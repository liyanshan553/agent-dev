package cn.bugstack.ai.trigger.job;

import cn.bugstack.ai.domain.yyy.model.entity.StudentHealthRecordEntity;
import cn.bugstack.ai.domain.yyy.service.IHealthDetectionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;

/**
 * 心理健康检测定时任务
 * <p>
 * 1. 定时扫描高风险未通知记录，自动通过MCP邮件服务发送通知
 * 2. 定时将未导出的记录通过MCP服务写入Excel
 * 3. 定时重试失败的通知
 *
 * @author xiaofuge bugstack.cn @小傅哥
 */
@Slf4j
@Component
public class HealthDetectionJob {

    @Resource
    private IHealthDetectionService healthDetectionService;

    /**
     * 定时扫描高风险未通知记录 - 每5分钟执行一次
     * 当识别到高风险学生时，通过MCP服务自动发送邮件给相关负责人
     */
    @Scheduled(cron = "0 */5 * * * ?")
    public void scanHighRiskAndNotify() {
        try {
            List<StudentHealthRecordEntity> records = healthDetectionService.queryHighRiskUnnotified();
            if (records.isEmpty()) {
                return;
            }

            log.info("扫描到{}条高风险未通知记录，开始发送通知", records.size());
            for (StudentHealthRecordEntity record : records) {
                try {
                    healthDetectionService.notifyHighRisk(record.getRecordId());
                } catch (Exception e) {
                    log.error("发送通知失败，recordId: {}", record.getRecordId(), e);
                }
            }
        } catch (Exception e) {
            log.error("扫描高风险记录任务异常", e);
        }
    }

    /**
     * 定时导出未导出记录到Excel - 每天早8点执行
     * 心理状态通过MCP服务自动写入Excel
     */
    @Scheduled(cron = "0 0 8 * * ?")
    public void exportToExcel() {
        try {
            log.info("开始定时导出心理健康记录到Excel");
            healthDetectionService.exportUnexportedToExcel();
            log.info("定时Excel导出完成");
        } catch (Exception e) {
            log.error("定时Excel导出任务异常", e);
        }
    }

    /**
     * 定时重试失败的通知 - 每10分钟执行一次
     */
    @Scheduled(cron = "0 */10 * * * ?")
    public void retryFailedNotifications() {
        try {
            healthDetectionService.retryFailedNotifications();
        } catch (Exception e) {
            log.error("重试失败通知任务异常", e);
        }
    }

}
