# ************************************************************
# 心理健康检测扩展表
# 数据库: ai-agent-station-study
# ************************************************************

USE `ai-agent-station-study`;

# 转储表 student_health_record
# ------------------------------------------------------------
# 学生心理咨询记录表

DROP TABLE IF EXISTS `student_health_record`;

CREATE TABLE `student_health_record` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `record_id` varchar(64) NOT NULL COMMENT '记录ID（唯一标识）',
  `student_id` varchar(64) NOT NULL COMMENT '学生ID',
  `student_name` varchar(50) NOT NULL COMMENT '学生姓名',
  `counselor_id` varchar(64) DEFAULT NULL COMMENT '咨询师ID',
  `counselor_name` varchar(50) DEFAULT NULL COMMENT '咨询师姓名',
  `content` text COMMENT '咨询内容记录',
  `ai_analysis` text COMMENT 'AI分析结果（LoRA微调模型输出）',
  `risk_level` varchar(20) NOT NULL DEFAULT 'normal' COMMENT '风险等级(normal:正常, low:低风险, medium:中风险, high:高风险, critical:危急)',
  `risk_score` int DEFAULT '0' COMMENT '风险评分(0-100)',
  `risk_factors` varchar(1024) DEFAULT NULL COMMENT '风险因素（JSON数组）',
  `emotion_tags` varchar(512) DEFAULT NULL COMMENT '情绪标签（JSON数组，如焦虑、抑郁、压力等）',
  `suggestions` text COMMENT 'AI建议措施',
  `excel_exported` tinyint(1) DEFAULT '0' COMMENT '是否已导出Excel(0:否,1:是)',
  `email_notified` tinyint(1) DEFAULT '0' COMMENT '是否已邮件通知(0:否,1:是)',
  `status` tinyint(1) DEFAULT '1' COMMENT '状态(0:禁用,1:启用)',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_record_id` (`record_id`),
  KEY `idx_student_id` (`student_id`),
  KEY `idx_risk_level` (`risk_level`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='学生心理咨询记录表';


# 转储表 health_notification_log
# ------------------------------------------------------------
# 健康预警通知日志表

DROP TABLE IF EXISTS `health_notification_log`;

CREATE TABLE `health_notification_log` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `notification_id` varchar(64) NOT NULL COMMENT '通知ID（唯一标识）',
  `record_id` varchar(64) NOT NULL COMMENT '关联咨询记录ID',
  `student_id` varchar(64) NOT NULL COMMENT '学生ID',
  `student_name` varchar(50) NOT NULL COMMENT '学生姓名',
  `risk_level` varchar(20) NOT NULL COMMENT '风险等级',
  `notification_type` varchar(20) NOT NULL COMMENT '通知类型(email/excel/sms)',
  `recipient` varchar(128) NOT NULL COMMENT '接收人（邮箱地址或负责人姓名）',
  `subject` varchar(256) DEFAULT NULL COMMENT '通知主题',
  `content` text COMMENT '通知内容',
  `send_status` varchar(20) NOT NULL DEFAULT 'pending' COMMENT '发送状态(pending:待发送, sending:发送中, success:成功, failed:失败)',
  `send_time` datetime DEFAULT NULL COMMENT '发送时间',
  `retry_count` int DEFAULT '0' COMMENT '重试次数',
  `error_message` varchar(512) DEFAULT NULL COMMENT '错误信息',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_notification_id` (`notification_id`),
  KEY `idx_record_id` (`record_id`),
  KEY `idx_student_id` (`student_id`),
  KEY `idx_send_status` (`send_status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='健康预警通知日志表';


# 转储表 health_detection_config
# ------------------------------------------------------------
# 健康检测配置表

DROP TABLE IF EXISTS `health_detection_config`;

CREATE TABLE `health_detection_config` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `config_key` varchar(64) NOT NULL COMMENT '配置键',
  `config_value` varchar(2048) NOT NULL COMMENT '配置值（JSON格式）',
  `description` varchar(256) DEFAULT NULL COMMENT '配置说明',
  `status` tinyint(1) DEFAULT '1' COMMENT '状态(0:禁用,1:启用)',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_config_key` (`config_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='健康检测配置表';

# 初始化配置数据
INSERT INTO `health_detection_config` (`config_key`, `config_value`, `description`, `status`)
VALUES
  ('risk_threshold_high', '{"score": 70, "autoNotify": true, "notifyTypes": ["email"]}', '高风险阈值配置，评分>=70自动邮件通知', 1),
  ('risk_threshold_critical', '{"score": 85, "autoNotify": true, "notifyTypes": ["email", "sms"]}', '危急风险阈值配置，评分>=85自动邮件+短信通知', 1),
  ('excel_export_schedule', '{"cron": "0 0 8 * * ?", "exportPath": "/data/health-reports/"}', 'Excel定时导出配置，每天早8点导出', 1),
  ('notification_recipients', '{"default": ["counselor@school.edu"], "high": ["counselor@school.edu", "dean@school.edu"], "critical": ["counselor@school.edu", "dean@school.edu", "principal@school.edu"]}', '通知接收人配置，按风险等级分发', 1),
  ('lora_model_config', '{"modelName": "mental-health-lora-v1", "baseModel": "qwen2.5-7b", "accuracy": 0.85, "endpoint": "http://localhost:11434/api/generate"}', 'LoRA微调模型配置', 1);


# 初始化MCP工具配置 - Excel写入和邮件发送
# ------------------------------------------------------------

INSERT INTO `ai_client_tool_mcp` (`mcp_id`, `mcp_name`, `transport_type`, `transport_config`, `request_timeout`, `status`)
VALUES
  ('excel-writer', 'Excel写入MCP服务', 'sse', '{"baseUri":"http://localhost:3001","sseEndpoint":"/sse"}', 180, 1),
  ('email-sender', '邮件发送MCP服务', 'sse', '{"baseUri":"http://localhost:3002","sseEndpoint":"/sse"}', 180, 1);

# 初始化心理健康检测智能体
# ------------------------------------------------------------

INSERT INTO `ai_agent` (`agent_id`, `agent_name`, `description`, `channel`, `strategy`, `status`)
VALUES
  ('health-agent', '心理健康检测智能体', '基于LoRA微调模型的学生心理健康检测与预警系统，支持MCP自动Excel导出和邮件通知', 'agent', 'autoAgentExecuteStrategy', 1);


# 初始化 LoRA 微调模型的 API 配置（Ollama 部署，兼容 OpenAI 格式）
# ------------------------------------------------------------
# Spring AI 通过 AiClientApi 表配置来连接不同的 LLM 服务
# Ollama 部署的 LoRA 模型暴露 OpenAI 兼容 API，因此可无缝集成

INSERT INTO `ai_client_api` (`api_id`, `base_url`, `api_key`, `completions_path`, `embeddings_path`, `status`)
VALUES
  ('lora-ollama-api', 'http://localhost:11434', 'ollama', '/v1/chat/completions', '/v1/embeddings', 1);

# 注册 LoRA 微调模型
INSERT INTO `ai_client_model` (`model_id`, `api_id`, `model_name`, `model_type`, `model_usage`, `status`)
VALUES
  ('mental-health-lora', 'lora-ollama-api', 'mental-health-lora', 'openai', 'health_detection', 1);

# 创建心理健康检测客户端
INSERT INTO `ai_client` (`client_id`, `client_name`, `description`, `status`)
VALUES
  ('health-detection-client', '心理健康检测客户端', '使用LoRA微调模型的心理健康分析客户端', 1);

# 配置客户端关联关系（客户端 → 模型 → MCP工具）
INSERT INTO `ai_client_config` (`source_type`, `source_id`, `target_type`, `target_id`, `status`)
VALUES
  ('client', 'health-detection-client', 'model', 'mental-health-lora', 1),
  ('client', 'health-detection-client', 'tool_mcp', 'excel-writer', 1),
  ('client', 'health-detection-client', 'tool_mcp', 'email-sender', 1),
  ('model', 'mental-health-lora', 'tool_mcp', 'excel-writer', 1),
  ('model', 'mental-health-lora', 'tool_mcp', 'email-sender', 1);

# 配置 Agent → Client 关联（flow_config）
INSERT INTO `ai_agent_flow_config` (`agent_id`, `client_id`, `client_name`, `client_type`, `sequence`, `step_prompt`)
VALUES
  ('health-agent', 'health-detection-client', '心理健康检测客户端', 'analyzer', 1, '分析学生心理咨询记录，使用LoRA微调模型识别风险等级，并通过MCP工具自动导出Excel和发送邮件通知');
