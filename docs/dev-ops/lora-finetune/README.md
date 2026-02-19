# 心理咨询记录 LoRA 微调轻量大模型 - 完整实施指南

## 一、整体架构

```
┌─────────────────────────────────────────────────────────────┐
│                    LoRA 微调全流程                            │
│                                                             │
│  1.数据准备          2.模型训练           3.模型部署           │
│  ┌──────────┐      ┌──────────┐       ┌──────────┐         │
│  │心理咨询记录│ ──→  │LoRA微调   │ ──→   │Ollama部署 │         │
│  │清洗&标注  │      │LLaMA-Fac │       │OpenAI兼容 │         │
│  └──────────┘      └──────────┘       └──────────┘         │
│                                            │                │
│                         4.系统集成          ▼                │
│                    ┌──────────────────────────────┐         │
│                    │ Spring AI (OpenAI API 格式)   │         │
│                    │ AiClientApi.baseUrl =         │         │
│                    │   http://localhost:11434      │         │
│                    └──────────────────────────────┘         │
└─────────────────────────────────────────────────────────────┘
```

## 二、基座模型选择

| 模型 | 参数量 | 显存需求(LoRA) | 推荐场景 |
|------|--------|---------------|---------|
| Qwen2.5-7B-Instruct | 7B | 16GB | **推荐**，中文能力强 |
| GLM-4-9B-Chat | 9B | 20GB | 中文优秀，对话能力强 |
| Llama-3.1-8B-Instruct | 8B | 18GB | 英文为主 |
| Qwen2.5-3B-Instruct | 3B | 8GB | 轻量部署，资源有限时选 |

**推荐：Qwen2.5-7B-Instruct** — 中文理解能力强，LoRA微调后心理咨询识别准确率可提升至85%+

## 三、快速开始

```bash
# 1. 准备训练数据
python prepare_training_data.py

# 2. 启动LoRA微调
cd lora-finetune && llamafactory-cli train mental_health_lora.yaml

# 3. 合并模型权重
llamafactory-cli export merge_config.yaml

# 4. 部署到Ollama
ollama create mental-health-lora -f Modelfile

# 5. 在Spring AI中配置API地址指向Ollama
# application-dev.yml -> ai_client_api 表配置 baseUrl = http://localhost:11434
```

## 四、文件结构

```
docs/dev-ops/lora-finetune/
├── README.md                          # 本文件
├── prepare_training_data.py           # 数据准备脚本
├── data/
│   ├── mental_health_train.json       # 训练集示例
│   ├── mental_health_eval.json        # 验证集示例
│   └── dataset_info.json              # LLaMA-Factory数据集注册
├── mental_health_lora.yaml            # LoRA训练配置
├── merge_config.yaml                  # 模型合并配置
├── Modelfile                          # Ollama模型定义文件
├── docker-compose-ollama.yml          # Ollama Docker部署
└── eval_model.py                      # 模型评估脚本
```
