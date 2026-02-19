package cn.bugstack.ai.infrastructure.dao.po;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 学生心理咨询记录表 PO
 *
 * @author bugstack虫洞栈
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class StudentHealthRecord {

    /** 主键ID */
    private Long id;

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

    /** AI分析结果 */
    private String aiAnalysis;

    /** 风险等级 */
    private String riskLevel;

    /** 风险评分 */
    private Integer riskScore;

    /** 风险因素（JSON数组） */
    private String riskFactors;

    /** 情绪标签（JSON数组） */
    private String emotionTags;

    /** AI建议措施 */
    private String suggestions;

    /** 是否已导出Excel */
    private Integer excelExported;

    /** 是否已邮件通知 */
    private Integer emailNotified;

    /** 状态 */
    private Integer status;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;

}
