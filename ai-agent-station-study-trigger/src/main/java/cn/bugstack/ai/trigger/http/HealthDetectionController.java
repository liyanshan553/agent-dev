package cn.bugstack.ai.trigger.http;

import cn.bugstack.ai.api.dto.HealthAnalysisRequestDTO;
import cn.bugstack.ai.domain.yyy.model.entity.HealthAnalysisCommandEntity;
import cn.bugstack.ai.domain.yyy.service.IHealthDetectionService;
import com.alibaba.fastjson.JSON;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyEmitter;

import javax.annotation.Resource;

/**
 * 心理健康检测控制器 - SSE流式接口
 *
 * @author xiaofuge bugstack.cn @小傅哥
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/health")
@CrossOrigin(origins = "*", allowedHeaders = "*", methods = {RequestMethod.GET, RequestMethod.POST, RequestMethod.OPTIONS})
public class HealthDetectionController {

    @Resource
    private IHealthDetectionService healthDetectionService;

    /**
     * 分析心理咨询记录 - SSE流式输出
     * 通过LoRA微调模型分析咨询内容，识别风险等级
     * 心理状态通过MCP服务自动写入Excel
     * 高风险学生自动通过MCP服务发送邮件通知
     */
    @RequestMapping(value = "analyze", method = RequestMethod.POST)
    public ResponseBodyEmitter analyzeHealth(@RequestBody HealthAnalysisRequestDTO request, HttpServletResponse response) {
        log.info("心理健康分析请求开始，请求信息：{}", JSON.toJSONString(request));

        try {
            // 设置SSE响应头
            response.setContentType("text/event-stream");
            response.setCharacterEncoding("UTF-8");
            response.setHeader("Cache-Control", "no-cache");
            response.setHeader("Connection", "keep-alive");

            // 创建流式输出对象
            ResponseBodyEmitter emitter = new ResponseBodyEmitter(Long.MAX_VALUE);

            // 构建分析命令实体
            HealthAnalysisCommandEntity command = HealthAnalysisCommandEntity.builder()
                    .studentId(request.getStudentId())
                    .studentName(request.getStudentName())
                    .counselorId(request.getCounselorId())
                    .counselorName(request.getCounselorName())
                    .counselingContent(request.getCounselingContent())
                    .aiAgentId(request.getAiAgentId() != null ? request.getAiAgentId() : "health-agent")
                    .sessionId(request.getSessionId())
                    .build();

            // 调度AI分析
            healthDetectionService.analyzeHealthRecord(command, emitter);

            return emitter;

        } catch (Exception e) {
            log.error("心理健康分析请求处理异常：{}", e.getMessage(), e);
            ResponseBodyEmitter errorEmitter = new ResponseBodyEmitter();
            try {
                errorEmitter.send("分析请求处理异常：" + e.getMessage());
                errorEmitter.complete();
            } catch (Exception ex) {
                log.error("发送错误信息失败：{}", ex.getMessage(), ex);
            }
            return errorEmitter;
        }
    }

}
