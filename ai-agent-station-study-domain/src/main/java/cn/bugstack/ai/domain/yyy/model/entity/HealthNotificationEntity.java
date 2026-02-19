package cn.bugstack.ai.domain.yyy.model.entity;

import cn.bugstack.ai.domain.yyy.model.valobj.NotificationTypeEnumVO;
import cn.bugstack.ai.domain.yyy.model.valobj.SendStatusEnumVO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 健康预警通知实体
 *
 * @author xiaofuge bugstack.cn @小傅哥
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class HealthNotificationEntity {

    /** 通知ID */
    private String notificationId;

    /** 关联咨询记录ID */
    private String recordId;

    /** 学生ID */
    private String studentId;

    /** 学生姓名 */
    private String studentName;

    /** 风险等级 */
    private String riskLevel;

    /** 通知类型 */
    private NotificationTypeEnumVO notificationType;

    /** 接收人 */
    private String recipient;

    /** 通知主题 */
    private String subject;

    /** 通知内容 */
    private String content;

    /** 发送状态 */
    private SendStatusEnumVO sendStatus;

    /** 发送时间 */
    private LocalDateTime sendTime;

    /** 重试次数 */
    private Integer retryCount;

    /** 错误信息 */
    private String errorMessage;

}
