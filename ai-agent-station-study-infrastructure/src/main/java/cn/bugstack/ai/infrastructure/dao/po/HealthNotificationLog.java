package cn.bugstack.ai.infrastructure.dao.po;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 健康预警通知日志表 PO
 *
 * @author bugstack虫洞栈
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class HealthNotificationLog {

    /** 主键ID */
    private Long id;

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
    private String notificationType;

    /** 接收人 */
    private String recipient;

    /** 通知主题 */
    private String subject;

    /** 通知内容 */
    private String content;

    /** 发送状态 */
    private String sendStatus;

    /** 发送时间 */
    private LocalDateTime sendTime;

    /** 重试次数 */
    private Integer retryCount;

    /** 错误信息 */
    private String errorMessage;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;

}
