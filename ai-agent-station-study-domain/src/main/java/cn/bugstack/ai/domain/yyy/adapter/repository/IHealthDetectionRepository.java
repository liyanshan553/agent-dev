package cn.bugstack.ai.domain.yyy.adapter.repository;

import cn.bugstack.ai.domain.yyy.model.entity.HealthNotificationEntity;
import cn.bugstack.ai.domain.yyy.model.entity.StudentHealthRecordEntity;

import java.util.List;

/**
 * 健康检测仓储接口
 *
 * @author xiaofuge bugstack.cn @小傅哥
 */
public interface IHealthDetectionRepository {

    /**
     * 保存学生心理健康记录
     */
    void saveHealthRecord(StudentHealthRecordEntity record);

    /**
     * 更新学生心理健康记录
     */
    void updateHealthRecord(StudentHealthRecordEntity record);

    /**
     * 根据记录ID查询
     */
    StudentHealthRecordEntity queryByRecordId(String recordId);

    /**
     * 根据学生ID查询记录列表
     */
    List<StudentHealthRecordEntity> queryByStudentId(String studentId);

    /**
     * 根据风险等级查询记录
     */
    List<StudentHealthRecordEntity> queryByRiskLevel(String riskLevel);

    /**
     * 查询高风险未通知的记录
     */
    List<StudentHealthRecordEntity> queryHighRiskUnnotified();

    /**
     * 查询未导出Excel的记录
     */
    List<StudentHealthRecordEntity> queryUnexportedRecords();

    /**
     * 保存通知日志
     */
    void saveNotificationLog(HealthNotificationEntity notification);

    /**
     * 更新通知状态
     */
    void updateNotificationStatus(String notificationId, String sendStatus, String errorMessage);

    /**
     * 根据记录ID查询通知日志
     */
    List<HealthNotificationEntity> queryNotificationsByRecordId(String recordId);

    /**
     * 查询失败的通知（用于重试）
     */
    List<HealthNotificationEntity> queryFailedNotifications();

    /**
     * 查询所有记录
     */
    List<StudentHealthRecordEntity> queryAllRecords();

}
