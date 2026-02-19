package cn.bugstack.ai.api.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 健康预警通知响应DTO
 *
 * @author xiaofuge bugstack.cn @小傅哥
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class HealthNotificationResponseDTO {

    /** 通知ID */
    private String notificationId;

    /** 关联咨询记录ID */
    private String recordId;

    /** 学生姓名 */
    private String studentName;

    /** 风险等级 */
    private String riskLevel;

    /** 通知类型 */
    private String notificationType;

    /** 接收人 */
    private String recipient;

    /** 通知主题 */
    private String subject;

    /** 发送状态 */
    private String sendStatus;

    /** 发送时间 */
    private String sendTime;

    /** 重试次数 */
    private Integer retryCount;

    /** 错误信息 */
    private String errorMessage;

}
