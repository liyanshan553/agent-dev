package cn.bugstack.ai.infrastructure.adapter.repository;

import cn.bugstack.ai.domain.yyy.adapter.repository.IHealthDetectionRepository;
import cn.bugstack.ai.domain.yyy.model.entity.HealthNotificationEntity;
import cn.bugstack.ai.domain.yyy.model.entity.StudentHealthRecordEntity;
import cn.bugstack.ai.domain.yyy.model.valobj.NotificationTypeEnumVO;
import cn.bugstack.ai.domain.yyy.model.valobj.RiskLevelEnumVO;
import cn.bugstack.ai.domain.yyy.model.valobj.SendStatusEnumVO;
import cn.bugstack.ai.infrastructure.dao.IHealthNotificationLogDao;
import cn.bugstack.ai.infrastructure.dao.IStudentHealthRecordDao;
import cn.bugstack.ai.infrastructure.dao.po.HealthNotificationLog;
import cn.bugstack.ai.infrastructure.dao.po.StudentHealthRecord;
import com.alibaba.fastjson.JSON;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 健康检测仓储服务实现
 *
 * @author xiaofuge bugstack.cn @小傅哥
 */
@Slf4j
@Repository
public class HealthDetectionRepository implements IHealthDetectionRepository {

    @Resource
    private IStudentHealthRecordDao studentHealthRecordDao;

    @Resource
    private IHealthNotificationLogDao healthNotificationLogDao;

    @Override
    public void saveHealthRecord(StudentHealthRecordEntity record) {
        StudentHealthRecord po = convertToPO(record);
        po.setCreateTime(LocalDateTime.now());
        po.setUpdateTime(LocalDateTime.now());
        po.setStatus(1);
        studentHealthRecordDao.insert(po);
    }

    @Override
    public void updateHealthRecord(StudentHealthRecordEntity record) {
        StudentHealthRecord po = convertToPO(record);
        po.setUpdateTime(LocalDateTime.now());
        studentHealthRecordDao.updateByRecordId(po);
    }

    @Override
    public StudentHealthRecordEntity queryByRecordId(String recordId) {
        StudentHealthRecord po = studentHealthRecordDao.queryByRecordId(recordId);
        if (po == null) return null;
        return convertToEntity(po);
    }

    @Override
    public List<StudentHealthRecordEntity> queryByStudentId(String studentId) {
        List<StudentHealthRecord> poList = studentHealthRecordDao.queryByStudentId(studentId);
        return convertToEntityList(poList);
    }

    @Override
    public List<StudentHealthRecordEntity> queryByRiskLevel(String riskLevel) {
        List<StudentHealthRecord> poList = studentHealthRecordDao.queryByRiskLevel(riskLevel);
        return convertToEntityList(poList);
    }

    @Override
    public List<StudentHealthRecordEntity> queryHighRiskUnnotified() {
        List<StudentHealthRecord> poList = studentHealthRecordDao.queryHighRiskUnnotified();
        return convertToEntityList(poList);
    }

    @Override
    public List<StudentHealthRecordEntity> queryUnexportedRecords() {
        List<StudentHealthRecord> poList = studentHealthRecordDao.queryUnexportedRecords();
        return convertToEntityList(poList);
    }

    @Override
    public void saveNotificationLog(HealthNotificationEntity notification) {
        HealthNotificationLog po = convertToNotificationPO(notification);
        po.setCreateTime(LocalDateTime.now());
        po.setUpdateTime(LocalDateTime.now());
        healthNotificationLogDao.insert(po);
    }

    @Override
    public void updateNotificationStatus(String notificationId, String sendStatus, String errorMessage) {
        healthNotificationLogDao.updateSendStatus(notificationId, sendStatus, errorMessage);
    }

    @Override
    public List<HealthNotificationEntity> queryNotificationsByRecordId(String recordId) {
        List<HealthNotificationLog> poList = healthNotificationLogDao.queryByRecordId(recordId);
        return convertToNotificationEntityList(poList);
    }

    @Override
    public List<HealthNotificationEntity> queryFailedNotifications() {
        List<HealthNotificationLog> poList = healthNotificationLogDao.queryFailedNotifications();
        return convertToNotificationEntityList(poList);
    }

    @Override
    public List<StudentHealthRecordEntity> queryAllRecords() {
        List<StudentHealthRecord> poList = studentHealthRecordDao.queryAll();
        return convertToEntityList(poList);
    }

    // ==================== PO <-> Entity 转换方法 ====================

    private StudentHealthRecord convertToPO(StudentHealthRecordEntity entity) {
        return StudentHealthRecord.builder()
                .recordId(entity.getRecordId())
                .studentId(entity.getStudentId())
                .studentName(entity.getStudentName())
                .counselorId(entity.getCounselorId())
                .counselorName(entity.getCounselorName())
                .content(entity.getContent())
                .aiAnalysis(entity.getAiAnalysis())
                .riskLevel(entity.getRiskLevel() != null ? entity.getRiskLevel().getCode() : null)
                .riskScore(entity.getRiskScore())
                .riskFactors(entity.getRiskFactors() != null ? JSON.toJSONString(entity.getRiskFactors()) : null)
                .emotionTags(entity.getEmotionTags() != null ? JSON.toJSONString(entity.getEmotionTags()) : null)
                .suggestions(entity.getSuggestions())
                .excelExported(entity.getExcelExported() != null && entity.getExcelExported() ? 1 : 0)
                .emailNotified(entity.getEmailNotified() != null && entity.getEmailNotified() ? 1 : 0)
                .build();
    }

    private StudentHealthRecordEntity convertToEntity(StudentHealthRecord po) {
        List<String> riskFactors = null;
        List<String> emotionTags = null;

        if (po.getRiskFactors() != null && !po.getRiskFactors().isEmpty()) {
            try {
                riskFactors = JSON.parseArray(po.getRiskFactors(), String.class);
            } catch (Exception e) {
                log.warn("解析风险因素JSON失败: {}", po.getRiskFactors());
            }
        }

        if (po.getEmotionTags() != null && !po.getEmotionTags().isEmpty()) {
            try {
                emotionTags = JSON.parseArray(po.getEmotionTags(), String.class);
            } catch (Exception e) {
                log.warn("解析情绪标签JSON失败: {}", po.getEmotionTags());
            }
        }

        return StudentHealthRecordEntity.builder()
                .recordId(po.getRecordId())
                .studentId(po.getStudentId())
                .studentName(po.getStudentName())
                .counselorId(po.getCounselorId())
                .counselorName(po.getCounselorName())
                .content(po.getContent())
                .aiAnalysis(po.getAiAnalysis())
                .riskLevel(RiskLevelEnumVO.getByCode(po.getRiskLevel()))
                .riskScore(po.getRiskScore())
                .riskFactors(riskFactors)
                .emotionTags(emotionTags)
                .suggestions(po.getSuggestions())
                .excelExported(po.getExcelExported() != null && po.getExcelExported() == 1)
                .emailNotified(po.getEmailNotified() != null && po.getEmailNotified() == 1)
                .build();
    }

    private List<StudentHealthRecordEntity> convertToEntityList(List<StudentHealthRecord> poList) {
        List<StudentHealthRecordEntity> result = new ArrayList<>();
        if (poList != null) {
            for (StudentHealthRecord po : poList) {
                result.add(convertToEntity(po));
            }
        }
        return result;
    }

    private HealthNotificationLog convertToNotificationPO(HealthNotificationEntity entity) {
        return HealthNotificationLog.builder()
                .notificationId(entity.getNotificationId())
                .recordId(entity.getRecordId())
                .studentId(entity.getStudentId())
                .studentName(entity.getStudentName())
                .riskLevel(entity.getRiskLevel())
                .notificationType(entity.getNotificationType() != null ? entity.getNotificationType().getCode() : null)
                .recipient(entity.getRecipient())
                .subject(entity.getSubject())
                .content(entity.getContent())
                .sendStatus(entity.getSendStatus() != null ? entity.getSendStatus().getCode() : null)
                .sendTime(entity.getSendTime())
                .retryCount(entity.getRetryCount())
                .errorMessage(entity.getErrorMessage())
                .build();
    }

    private HealthNotificationEntity convertToNotificationEntity(HealthNotificationLog po) {
        NotificationTypeEnumVO notificationType = null;
        SendStatusEnumVO sendStatus = null;

        if (po.getNotificationType() != null) {
            for (NotificationTypeEnumVO type : NotificationTypeEnumVO.values()) {
                if (type.getCode().equals(po.getNotificationType())) {
                    notificationType = type;
                    break;
                }
            }
        }

        if (po.getSendStatus() != null) {
            for (SendStatusEnumVO status : SendStatusEnumVO.values()) {
                if (status.getCode().equals(po.getSendStatus())) {
                    sendStatus = status;
                    break;
                }
            }
        }

        return HealthNotificationEntity.builder()
                .notificationId(po.getNotificationId())
                .recordId(po.getRecordId())
                .studentId(po.getStudentId())
                .studentName(po.getStudentName())
                .riskLevel(po.getRiskLevel())
                .notificationType(notificationType)
                .recipient(po.getRecipient())
                .subject(po.getSubject())
                .content(po.getContent())
                .sendStatus(sendStatus)
                .sendTime(po.getSendTime())
                .retryCount(po.getRetryCount())
                .errorMessage(po.getErrorMessage())
                .build();
    }

    private List<HealthNotificationEntity> convertToNotificationEntityList(List<HealthNotificationLog> poList) {
        List<HealthNotificationEntity> result = new ArrayList<>();
        if (poList != null) {
            for (HealthNotificationLog po : poList) {
                result.add(convertToNotificationEntity(po));
            }
        }
        return result;
    }

}
