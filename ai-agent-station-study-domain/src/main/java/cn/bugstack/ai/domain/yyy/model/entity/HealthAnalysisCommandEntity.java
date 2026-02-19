package cn.bugstack.ai.domain.yyy.model.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 健康分析命令实体 - 用于触发AI心理分析
 *
 * @author xiaofuge bugstack.cn @小傅哥
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class HealthAnalysisCommandEntity {

    /** 学生ID */
    private String studentId;

    /** 学生姓名 */
    private String studentName;

    /** 咨询师ID */
    private String counselorId;

    /** 咨询师姓名 */
    private String counselorName;

    /** 咨询内容 */
    private String counselingContent;

    /** 使用的智能体ID */
    private String aiAgentId;

    /** 会话ID */
    private String sessionId;

}
