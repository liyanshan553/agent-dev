package cn.bugstack.ai.api.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 心理健康分析请求DTO
 *
 * @author xiaofuge bugstack.cn @小傅哥
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class HealthAnalysisRequestDTO {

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

    /** 使用的智能体ID（默认health-agent） */
    private String aiAgentId;

    /** 会话ID */
    private String sessionId;

}
