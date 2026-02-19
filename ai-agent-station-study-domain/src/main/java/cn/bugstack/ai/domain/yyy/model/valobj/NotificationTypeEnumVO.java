package cn.bugstack.ai.domain.yyy.model.valobj;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 通知类型枚举值对象
 *
 * @author xiaofuge bugstack.cn @小傅哥
 */
@Getter
@AllArgsConstructor
@NoArgsConstructor
public enum NotificationTypeEnumVO {

    EMAIL("email", "邮件通知"),
    EXCEL("excel", "Excel导出"),
    SMS("sms", "短信通知"),
    ;

    private String code;
    private String info;

}
