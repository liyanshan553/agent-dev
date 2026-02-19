package cn.bugstack.ai.api.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 学生心理健康记录响应DTO
 *
 * @author xiaofuge bugstack.cn @小傅哥
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class StudentHealthRecordResponseDTO {

    /** 记录ID */
    private String recordId;

    /** 学生ID */
    private String studentId;

    /** 学生姓名 */
    private String studentName;

    /** 咨询师姓名 */
    private String counselorName;

    /** 风险等级 */
    private String riskLevel;

    /** 风险等级描述 */
    private String riskLevelInfo;

    /** 风险评分 */
    private Integer riskScore;

    /** 情绪标签 */
    private List<String> emotionTags;

    /** 风险因素 */
    private List<String> riskFactors;

    /** AI建议措施 */
    private String suggestions;

    /** AI分析结果 */
    private String aiAnalysis;

    /** 是否已导出Excel */
    private Boolean excelExported;

    /** 是否已邮件通知 */
    private Boolean emailNotified;

    /** 创建时间 */
    private String createTime;

}
