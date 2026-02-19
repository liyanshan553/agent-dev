package cn.bugstack.ai.domain.yyy.model.valobj;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.HashMap;
import java.util.Map;

/**
 * 风险等级枚举值对象
 *
 * @author xiaofuge bugstack.cn @小傅哥
 */
@Getter
@AllArgsConstructor
@NoArgsConstructor
public enum RiskLevelEnumVO {

    NORMAL("normal", "正常", 0, false),
    LOW("low", "低风险", 30, false),
    MEDIUM("medium", "中风险", 50, false),
    HIGH("high", "高风险", 70, true),
    CRITICAL("critical", "危急", 85, true),
    ;

    private String code;
    private String info;
    /** 风险评分阈值 */
    private int threshold;
    /** 是否需要自动通知 */
    private boolean autoNotify;

    private static final Map<String, RiskLevelEnumVO> CODE_MAP = new HashMap<>();

    static {
        for (RiskLevelEnumVO enumVO : values()) {
            CODE_MAP.put(enumVO.getCode(), enumVO);
        }
    }

    public static RiskLevelEnumVO getByCode(String code) {
        return CODE_MAP.getOrDefault(code, NORMAL);
    }

    /**
     * 根据评分获取风险等级
     */
    public static RiskLevelEnumVO getByScore(int score) {
        if (score >= CRITICAL.threshold) return CRITICAL;
        if (score >= HIGH.threshold) return HIGH;
        if (score >= MEDIUM.threshold) return MEDIUM;
        if (score >= LOW.threshold) return LOW;
        return NORMAL;
    }

}
