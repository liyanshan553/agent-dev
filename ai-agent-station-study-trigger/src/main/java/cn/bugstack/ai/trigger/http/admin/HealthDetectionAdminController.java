package cn.bugstack.ai.trigger.http.admin;

import cn.bugstack.ai.api.IHealthDetectionAdminService;
import cn.bugstack.ai.api.dto.ExcelExportRequestDTO;
import cn.bugstack.ai.api.dto.HealthNotificationResponseDTO;
import cn.bugstack.ai.api.dto.StudentHealthRecordResponseDTO;
import cn.bugstack.ai.api.response.Response;
import cn.bugstack.ai.domain.yyy.model.entity.HealthNotificationEntity;
import cn.bugstack.ai.domain.yyy.model.entity.StudentHealthRecordEntity;
import cn.bugstack.ai.domain.yyy.service.IHealthDetectionService;
import cn.bugstack.ai.types.enums.ResponseCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

/**
 * 心理健康检测管理控制器
 *
 * @author xiaofuge bugstack.cn @小傅哥
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/admin/health-detection")
@CrossOrigin(origins = "*", allowedHeaders = "*", methods = {RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.DELETE, RequestMethod.OPTIONS})
public class HealthDetectionAdminController implements IHealthDetectionAdminService {

    @Resource
    private IHealthDetectionService healthDetectionService;

    @Override
    @GetMapping("/query-all")
    public Response<List<StudentHealthRecordResponseDTO>> queryAllRecords() {
        try {
            log.info("查询所有心理健康记录");
            List<StudentHealthRecordEntity> records = healthDetectionService.queryAllRecords();
            List<StudentHealthRecordResponseDTO> responseDTOs = convertToResponseDTOs(records);
            return Response.<List<StudentHealthRecordResponseDTO>>builder()
                    .code(ResponseCode.SUCCESS.getCode())
                    .info(ResponseCode.SUCCESS.getInfo())
                    .data(responseDTOs)
                    .build();
        } catch (Exception e) {
            log.error("查询所有心理健康记录失败", e);
            return Response.<List<StudentHealthRecordResponseDTO>>builder()
                    .code(ResponseCode.UN_ERROR.getCode())
                    .info(ResponseCode.UN_ERROR.getInfo())
                    .data(null)
                    .build();
        }
    }

    @Override
    @GetMapping("/query-by-student/{studentId}")
    public Response<List<StudentHealthRecordResponseDTO>> queryByStudentId(@PathVariable("studentId") String studentId) {
        try {
            log.info("根据学生ID查询心理健康记录：{}", studentId);
            List<StudentHealthRecordEntity> records = healthDetectionService.queryStudentRecords(studentId);
            List<StudentHealthRecordResponseDTO> responseDTOs = convertToResponseDTOs(records);
            return Response.<List<StudentHealthRecordResponseDTO>>builder()
                    .code(ResponseCode.SUCCESS.getCode())
                    .info(ResponseCode.SUCCESS.getInfo())
                    .data(responseDTOs)
                    .build();
        } catch (Exception e) {
            log.error("根据学生ID查询心理健康记录失败", e);
            return Response.<List<StudentHealthRecordResponseDTO>>builder()
                    .code(ResponseCode.UN_ERROR.getCode())
                    .info(ResponseCode.UN_ERROR.getInfo())
                    .data(null)
                    .build();
        }
    }

    @Override
    @GetMapping("/query-by-risk-level/{riskLevel}")
    public Response<List<StudentHealthRecordResponseDTO>> queryByRiskLevel(@PathVariable("riskLevel") String riskLevel) {
        try {
            log.info("根据风险等级查询心理健康记录：{}", riskLevel);
            // 复用 queryAllRecords 并按风险等级过滤
            List<StudentHealthRecordEntity> records = healthDetectionService.queryAllRecords();
            List<StudentHealthRecordEntity> filtered = new ArrayList<>();
            for (StudentHealthRecordEntity record : records) {
                if (record.getRiskLevel() != null && record.getRiskLevel().getCode().equals(riskLevel)) {
                    filtered.add(record);
                }
            }
            List<StudentHealthRecordResponseDTO> responseDTOs = convertToResponseDTOs(filtered);
            return Response.<List<StudentHealthRecordResponseDTO>>builder()
                    .code(ResponseCode.SUCCESS.getCode())
                    .info(ResponseCode.SUCCESS.getInfo())
                    .data(responseDTOs)
                    .build();
        } catch (Exception e) {
            log.error("根据风险等级查询心理健康记录失败", e);
            return Response.<List<StudentHealthRecordResponseDTO>>builder()
                    .code(ResponseCode.UN_ERROR.getCode())
                    .info(ResponseCode.UN_ERROR.getInfo())
                    .data(null)
                    .build();
        }
    }

    @Override
    @GetMapping("/query-high-risk-unnotified")
    public Response<List<StudentHealthRecordResponseDTO>> queryHighRiskUnnotified() {
        try {
            log.info("查询高风险未通知记录");
            List<StudentHealthRecordEntity> records = healthDetectionService.queryHighRiskUnnotified();
            List<StudentHealthRecordResponseDTO> responseDTOs = convertToResponseDTOs(records);
            return Response.<List<StudentHealthRecordResponseDTO>>builder()
                    .code(ResponseCode.SUCCESS.getCode())
                    .info(ResponseCode.SUCCESS.getInfo())
                    .data(responseDTOs)
                    .build();
        } catch (Exception e) {
            log.error("查询高风险未通知记录失败", e);
            return Response.<List<StudentHealthRecordResponseDTO>>builder()
                    .code(ResponseCode.UN_ERROR.getCode())
                    .info(ResponseCode.UN_ERROR.getInfo())
                    .data(null)
                    .build();
        }
    }

    @Override
    @PostMapping("/export-excel")
    public Response<Boolean> exportToExcel(@RequestBody ExcelExportRequestDTO request) {
        try {
            log.info("手动触发Excel导出，记录数：{}", request.getRecordIds() != null ? request.getRecordIds().size() : "全部未导出");
            if (request.getRecordIds() != null && !request.getRecordIds().isEmpty()) {
                healthDetectionService.exportToExcel(request.getRecordIds());
            } else {
                healthDetectionService.exportUnexportedToExcel();
            }
            return Response.<Boolean>builder()
                    .code(ResponseCode.SUCCESS.getCode())
                    .info("Excel导出任务已提交")
                    .data(true)
                    .build();
        } catch (Exception e) {
            log.error("Excel导出失败", e);
            return Response.<Boolean>builder()
                    .code(ResponseCode.UN_ERROR.getCode())
                    .info("Excel导出失败：" + e.getMessage())
                    .data(false)
                    .build();
        }
    }

    @Override
    @PostMapping("/trigger-notification/{recordId}")
    public Response<Boolean> triggerNotification(@PathVariable("recordId") String recordId) {
        try {
            log.info("手动触发高风险通知，recordId：{}", recordId);
            healthDetectionService.notifyHighRisk(recordId);
            return Response.<Boolean>builder()
                    .code(ResponseCode.SUCCESS.getCode())
                    .info("通知发送成功")
                    .data(true)
                    .build();
        } catch (Exception e) {
            log.error("触发高风险通知失败，recordId：{}", recordId, e);
            return Response.<Boolean>builder()
                    .code(ResponseCode.UN_ERROR.getCode())
                    .info("通知发送失败：" + e.getMessage())
                    .data(false)
                    .build();
        }
    }

    @Override
    @GetMapping("/query-notifications/{recordId}")
    public Response<List<HealthNotificationResponseDTO>> queryNotificationLogs(@PathVariable("recordId") String recordId) {
        try {
            log.info("查询通知日志，recordId：{}", recordId);
            List<HealthNotificationEntity> notifications = healthDetectionService.queryNotificationLogs(recordId);
            List<HealthNotificationResponseDTO> responseDTOs = new ArrayList<>();
            for (HealthNotificationEntity notification : notifications) {
                HealthNotificationResponseDTO dto = HealthNotificationResponseDTO.builder()
                        .notificationId(notification.getNotificationId())
                        .recordId(notification.getRecordId())
                        .studentName(notification.getStudentName())
                        .riskLevel(notification.getRiskLevel())
                        .notificationType(notification.getNotificationType() != null ? notification.getNotificationType().getCode() : null)
                        .recipient(notification.getRecipient())
                        .subject(notification.getSubject())
                        .sendStatus(notification.getSendStatus() != null ? notification.getSendStatus().getCode() : null)
                        .sendTime(notification.getSendTime() != null ? notification.getSendTime().toString() : null)
                        .retryCount(notification.getRetryCount())
                        .errorMessage(notification.getErrorMessage())
                        .build();
                responseDTOs.add(dto);
            }
            return Response.<List<HealthNotificationResponseDTO>>builder()
                    .code(ResponseCode.SUCCESS.getCode())
                    .info(ResponseCode.SUCCESS.getInfo())
                    .data(responseDTOs)
                    .build();
        } catch (Exception e) {
            log.error("查询通知日志失败", e);
            return Response.<List<HealthNotificationResponseDTO>>builder()
                    .code(ResponseCode.UN_ERROR.getCode())
                    .info(ResponseCode.UN_ERROR.getInfo())
                    .data(null)
                    .build();
        }
    }

    @Override
    @PostMapping("/retry-failed-notifications")
    public Response<Boolean> retryFailedNotifications() {
        try {
            log.info("重试失败的通知");
            healthDetectionService.retryFailedNotifications();
            return Response.<Boolean>builder()
                    .code(ResponseCode.SUCCESS.getCode())
                    .info("重试任务已提交")
                    .data(true)
                    .build();
        } catch (Exception e) {
            log.error("重试失败通知异常", e);
            return Response.<Boolean>builder()
                    .code(ResponseCode.UN_ERROR.getCode())
                    .info("重试失败：" + e.getMessage())
                    .data(false)
                    .build();
        }
    }

    /**
     * Entity列表转ResponseDTO列表
     */
    private List<StudentHealthRecordResponseDTO> convertToResponseDTOs(List<StudentHealthRecordEntity> records) {
        List<StudentHealthRecordResponseDTO> result = new ArrayList<>();
        for (StudentHealthRecordEntity record : records) {
            StudentHealthRecordResponseDTO dto = StudentHealthRecordResponseDTO.builder()
                    .recordId(record.getRecordId())
                    .studentId(record.getStudentId())
                    .studentName(record.getStudentName())
                    .counselorName(record.getCounselorName())
                    .riskLevel(record.getRiskLevel() != null ? record.getRiskLevel().getCode() : null)
                    .riskLevelInfo(record.getRiskLevel() != null ? record.getRiskLevel().getInfo() : null)
                    .riskScore(record.getRiskScore())
                    .emotionTags(record.getEmotionTags())
                    .riskFactors(record.getRiskFactors())
                    .suggestions(record.getSuggestions())
                    .aiAnalysis(record.getAiAnalysis())
                    .excelExported(record.getExcelExported())
                    .emailNotified(record.getEmailNotified())
                    .build();
            result.add(dto);
        }
        return result;
    }

}
