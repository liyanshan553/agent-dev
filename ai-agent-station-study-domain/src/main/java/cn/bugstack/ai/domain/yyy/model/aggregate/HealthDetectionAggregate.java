package cn.bugstack.ai.domain.yyy.model.aggregate;

import cn.bugstack.ai.domain.yyy.model.entity.HealthNotificationEntity;
import cn.bugstack.ai.domain.yyy.model.entity.StudentHealthRecordEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 健康检测聚合根 - 包含完整的检测记录和通知信息
 *
 * @author xiaofuge bugstack.cn @小傅哥
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class HealthDetectionAggregate {

    /** 心理健康记录 */
    private StudentHealthRecordEntity healthRecord;

    /** 通知记录列表 */
    private List<HealthNotificationEntity> notifications;

    /** 是否需要Excel导出 */
    private boolean needExcelExport;

    /** 是否需要邮件通知 */
    private boolean needEmailNotify;

}
