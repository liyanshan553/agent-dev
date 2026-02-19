package cn.bugstack.ai.domain.yyy.model.entity;

import cn.bugstack.ai.domain.yyy.model.valobj.RiskLevelEnumVO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 学生心理健康记录实体
 *
 * @author xiaofuge bugstack.cn @小傅哥
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class StudentHealthRecordEntity {

    /** 记录ID */
    private String recordId;

    /** 学生ID */
    private String studentId;

    /** 学生姓名 */
    private String studentName;

    /** 咨询师ID */
    private String counselorId;

    /** 咨询师姓名 */
    private String counselorName;

    /** 咨询内容记录 */
    private String content;

    /** AI分析结果（LoRA微调模型输出） */
    private String aiAnalysis;

    /** 风险等级 */
    private RiskLevelEnumVO riskLevel;

    /** 风险评分(0-100) */
    private Integer riskScore;

    /** 风险因素 */
    private List<String> riskFactors;

    /** 情绪标签 */
    private List<String> emotionTags;

    /** AI建议措施 */
    private String suggestions;

    /** 是否已导出Excel */
    private Boolean excelExported;

    /** 是否已邮件通知 */
    private Boolean emailNotified;

    /**
     * 判断是否为高风险（需要自动通知）
     */
    public boolean isHighRisk() {
        return riskLevel != null && riskLevel.isAutoNotify();
    }

}
