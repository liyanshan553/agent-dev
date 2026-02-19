#!/usr/bin/env python3
"""
心理健康 LoRA 微调模型 - 评估脚本

评估指标：
1. 风险等级分类准确率 (Accuracy)
2. 高风险召回率 (Recall) - 确保不漏报
3. JSON 格式合规率
4. 各等级 F1-Score

使用方法：
  python eval_model.py --model_url http://localhost:11434 --model_name mental-health-lora
"""

import json
import re
import argparse
import requests
from typing import Dict, List, Tuple
from collections import defaultdict


def call_ollama(url: str, model: str, prompt: str) -> str:
    """调用 Ollama API（OpenAI 兼容格式）"""
    response = requests.post(
        f"{url}/v1/chat/completions",
        json={
            "model": model,
            "messages": [
                {
                    "role": "system",
                    "content": "你是一个专业的心理健康分析助手，请分析以下心理咨询记录，输出结构化的风险评估结果。"
                },
                {"role": "user", "content": prompt}
            ],
            "temperature": 0.1,
            "max_tokens": 1024
        },
        timeout=120
    )
    response.raise_for_status()
    return response.json()["choices"][0]["message"]["content"]


def extract_risk_level(output: str) -> str:
    """从模型输出中提取风险等级"""
    try:
        json_match = re.search(r'\{[\s\S]*\}', output)
        if json_match:
            data = json.loads(json_match.group())
            return data.get("riskLevel", "unknown")
    except (json.JSONDecodeError, KeyError):
        pass
    return "unknown"


def extract_risk_score(output: str) -> int:
    """从模型输出中提取风险评分"""
    try:
        json_match = re.search(r'\{[\s\S]*\}', output)
        if json_match:
            data = json.loads(json_match.group())
            return data.get("riskScore", -1)
    except (json.JSONDecodeError, KeyError):
        pass
    return -1


def check_json_format(output: str) -> bool:
    """检查输出是否为合规JSON格式"""
    try:
        json_match = re.search(r'\{[\s\S]*\}', output)
        if not json_match:
            return False
        data = json.loads(json_match.group())
        required = ['riskScore', 'riskLevel', 'emotionTags', 'riskFactors', 'suggestions', 'aiAnalysis']
        return all(field in data for field in required)
    except (json.JSONDecodeError, KeyError):
        return False


def compute_metrics(predictions: List[str], labels: List[str]) -> Dict:
    """计算分类指标"""
    levels = ['normal', 'low', 'medium', 'high', 'critical']

    # 总体准确率
    correct = sum(1 for p, l in zip(predictions, labels) if p == l)
    accuracy = correct / len(labels) if labels else 0

    # 各等级的 Precision / Recall / F1
    metrics = {}
    for level in levels:
        tp = sum(1 for p, l in zip(predictions, labels) if p == level and l == level)
        fp = sum(1 for p, l in zip(predictions, labels) if p == level and l != level)
        fn = sum(1 for p, l in zip(predictions, labels) if p != level and l == level)

        precision = tp / (tp + fp) if (tp + fp) > 0 else 0
        recall = tp / (tp + fn) if (tp + fn) > 0 else 0
        f1 = 2 * precision * recall / (precision + recall) if (precision + recall) > 0 else 0

        metrics[level] = {
            'precision': round(precision, 4),
            'recall': round(recall, 4),
            'f1': round(f1, 4),
            'support': sum(1 for l in labels if l == level)
        }

    # 高风险召回率（high + critical 的合并召回率）
    high_risk_labels = sum(1 for l in labels if l in ('high', 'critical'))
    high_risk_correct = sum(1 for p, l in zip(predictions, labels)
                          if l in ('high', 'critical') and p in ('high', 'critical'))
    high_risk_recall = high_risk_correct / high_risk_labels if high_risk_labels > 0 else 0

    return {
        'accuracy': round(accuracy, 4),
        'high_risk_recall': round(high_risk_recall, 4),
        'per_class': metrics
    }


def main():
    parser = argparse.ArgumentParser(description='评估心理健康 LoRA 微调模型')
    parser.add_argument('--model_url', default='http://localhost:11434', help='Ollama API 地址')
    parser.add_argument('--model_name', default='mental-health-lora', help='模型名称')
    parser.add_argument('--eval_file', default='./data/mental_health_eval.json', help='评估数据集路径')
    args = parser.parse_args()

    # 加载评估数据
    with open(args.eval_file, 'r', encoding='utf-8') as f:
        eval_data = json.load(f)

    print(f"评估数据: {len(eval_data)} 条")
    print(f"模型地址: {args.model_url}")
    print(f"模型名称: {args.model_name}")
    print("=" * 60)

    predictions = []
    labels = []
    json_valid_count = 0
    score_errors = []

    for i, item in enumerate(eval_data):
        print(f"\n[{i+1}/{len(eval_data)}] 评估中...")

        # 真实标签
        true_level = extract_risk_level(item["output"])
        true_score = extract_risk_score(item["output"])
        labels.append(true_level)

        # 模型预测
        try:
            model_output = call_ollama(args.model_url, args.model_name, item["input"])
            pred_level = extract_risk_level(model_output)
            pred_score = extract_risk_score(model_output)
            predictions.append(pred_level)

            # 检查JSON格式
            if check_json_format(model_output):
                json_valid_count += 1

            # 计算评分误差
            if pred_score >= 0 and true_score >= 0:
                score_errors.append(abs(pred_score - true_score))

            status = "OK" if pred_level == true_level else "MISS"
            print(f"  真实: {true_level}({true_score}) -> 预测: {pred_level}({pred_score}) [{status}]")

        except Exception as e:
            print(f"  ERROR: {e}")
            predictions.append("unknown")

    # 计算指标
    metrics = compute_metrics(predictions, labels)

    print("\n" + "=" * 60)
    print("评估结果")
    print("=" * 60)
    print(f"\n总体准确率 (Accuracy):     {metrics['accuracy']*100:.1f}%")
    print(f"高风险召回率 (Recall):     {metrics['high_risk_recall']*100:.1f}%")
    print(f"JSON 格式合规率:           {json_valid_count/len(eval_data)*100:.1f}%")

    if score_errors:
        avg_score_error = sum(score_errors) / len(score_errors)
        print(f"平均评分误差 (MAE):        {avg_score_error:.1f} 分")

    print(f"\n各等级详细指标:")
    print(f"{'等级':<12} {'Precision':<12} {'Recall':<12} {'F1':<12} {'样本数':<8}")
    print("-" * 56)
    for level, m in metrics['per_class'].items():
        print(f"{level:<12} {m['precision']:<12} {m['recall']:<12} {m['f1']:<12} {m['support']:<8}")

    # 判断是否达标
    print("\n" + "=" * 60)
    if metrics['accuracy'] >= 0.85:
        print(f"PASS: 识别准确率 {metrics['accuracy']*100:.1f}% >= 85% 目标")
    else:
        print(f"FAIL: 识别准确率 {metrics['accuracy']*100:.1f}% < 85% 目标")
        print("建议：增加训练数据量 / 调整LoRA参数(增大rank) / 增加训练轮数")

    if metrics['high_risk_recall'] >= 0.95:
        print(f"PASS: 高风险召回率 {metrics['high_risk_recall']*100:.1f}% >= 95% 目标")
    else:
        print(f"WARN: 高风险召回率 {metrics['high_risk_recall']*100:.1f}% < 95% 目标（不可漏报）")


if __name__ == "__main__":
    main()
