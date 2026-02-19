package cn.bugstack.ai.domain.yyy.model.valobj;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 发送状态枚举值对象
 *
 * @author xiaofuge bugstack.cn @小傅哥
 */
@Getter
@AllArgsConstructor
@NoArgsConstructor
public enum SendStatusEnumVO {

    PENDING("pending", "待发送"),
    SENDING("sending", "发送中"),
    SUCCESS("success", "发送成功"),
    FAILED("failed", "发送失败"),
    ;

    private String code;
    private String info;

}
