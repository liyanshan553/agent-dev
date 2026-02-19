package cn.bugstack.ai.api;

import cn.bugstack.ai.api.dto.ExcelExportRequestDTO;
import cn.bugstack.ai.api.dto.HealthNotificationResponseDTO;
import cn.bugstack.ai.api.dto.StudentHealthRecordResponseDTO;
import cn.bugstack.ai.api.response.Response;

import java.util.List;

/**
 * 心理健康检测管理服务接口
 *
 * @author xiaofuge bugstack.cn @小傅哥
 */
public interface IHealthDetectionAdminService {

    /**
     * 查询所有心理健康记录
     */
    Response<List<StudentHealthRecordResponseDTO>> queryAllRecords();

    /**
     * 根据学生ID查询记录
     */
    Response<List<StudentHealthRecordResponseDTO>> queryByStudentId(String studentId);

    /**
     * 根据风险等级查询记录
     */
    Response<List<StudentHealthRecordResponseDTO>> queryByRiskLevel(String riskLevel);

    /**
     * 查询高风险未通知记录
     */
    Response<List<StudentHealthRecordResponseDTO>> queryHighRiskUnnotified();

    /**
     * 手动触发Excel导出
     */
    Response<Boolean> exportToExcel(ExcelExportRequestDTO request);

    /**
     * 手动触发高风险通知
     */
    Response<Boolean> triggerNotification(String recordId);

    /**
     * 查询通知日志
     */
    Response<List<HealthNotificationResponseDTO>> queryNotificationLogs(String recordId);

    /**
     * 重试失败的通知
     */
    Response<Boolean> retryFailedNotifications();

}
