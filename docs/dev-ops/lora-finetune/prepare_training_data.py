#!/usr/bin/env python3
"""
心理咨询记录 LoRA 微调 - 训练数据准备脚本

数据来源：
1. 历史心理咨询记录（从 student_health_record 表导出）
2. 专业标注数据（心理咨询师人工标注的风险等级）
3. 公开心理健康对话数据集增强

输出格式：Alpaca 格式（LLaMA-Factory 标准格式）
{
    "instruction": "系统提示词",
    "input": "咨询内容",
    "output": "结构化分析结果(JSON)"
}
"""

import json
import os
import random
import re
from typing import List, Dict

# ========== 配置 ==========

SYSTEM_PROMPT = "你是一个专业的心理健康分析助手，请分析以下心理咨询记录，输出结构化的风险评估结果。"

OUTPUT_DIR = "./data"
TRAIN_FILE = os.path.join(OUTPUT_DIR, "mental_health_train.json")
EVAL_FILE = os.path.join(OUTPUT_DIR, "mental_health_eval.json")
TRAIN_RATIO = 0.9  # 90% 训练集，10% 验证集


# ========== 数据清洗 ==========

def clean_counseling_text(text: str) -> str:
    """清洗咨询记录文本"""
    # 去除多余空白
    text = re.sub(r'\s+', ' ', text).strip()
    # 脱敏：替换真实姓名为代称
    text = re.sub(r'(?:姓名|名字)[：:]\s*\S{2,4}', '', text)
    # 脱敏：替换手机号
    text = re.sub(r'1[3-9]\d{9}', '1**********', text)
    # 脱敏：替换身份证号
    text = re.sub(r'\d{17}[\dXx]', '******************', text)
    return text


def validate_output_format(output: str) -> bool:
    """验证输出格式是否符合要求"""
    try:
        # 提取JSON部分
        json_match = re.search(r'\{[\s\S]*\}', output)
        if not json_match:
            return False
        data = json.loads(json_match.group())

        required_fields = ['riskScore', 'riskLevel', 'emotionTags', 'riskFactors', 'suggestions', 'aiAnalysis']
        for field in required_fields:
            if field not in data:
                return False

        # 验证风险评分范围
        if not (0 <= data['riskScore'] <= 100):
            return False

        # 验证风险等级
        valid_levels = ['normal', 'low', 'medium', 'high', 'critical']
        if data['riskLevel'] not in valid_levels:
            return False

        return True
    except (json.JSONDecodeError, KeyError, TypeError):
        return False


# ========== 从数据库导出记录 ==========

def export_from_database(db_config: Dict) -> List[Dict]:
    """
    从 student_health_record 表导出已标注的记录
    需要安装：pip install pymysql

    注意：实际使用时取消注释并配置数据库连接
    """
    records = []

    # --- 取消注释以连接实际数据库 ---
    # import pymysql
    # connection = pymysql.connect(
    #     host=db_config['host'],
    #     port=db_config['port'],
    #     user=db_config['user'],
    #     password=db_config['password'],
    #     database=db_config['database'],
    #     charset='utf8mb4'
    # )
    #
    # try:
    #     with connection.cursor(pymysql.cursors.DictCursor) as cursor:
    #         sql = """
    #             SELECT content, ai_analysis, risk_level, risk_score,
    #                    risk_factors, emotion_tags, suggestions
    #             FROM student_health_record
    #             WHERE status = 1
    #               AND ai_analysis IS NOT NULL
    #               AND risk_score IS NOT NULL
    #         """
    #         cursor.execute(sql)
    #         rows = cursor.fetchall()
    #
    #         for row in rows:
    #             record = {
    #                 "instruction": SYSTEM_PROMPT,
    #                 "input": clean_counseling_text(row['content']),
    #                 "output": json.dumps({
    #                     "riskScore": row['risk_score'],
    #                     "riskLevel": row['risk_level'],
    #                     "emotionTags": json.loads(row['emotion_tags']) if row['emotion_tags'] else [],
    #                     "riskFactors": json.loads(row['risk_factors']) if row['risk_factors'] else [],
    #                     "suggestions": row['suggestions'] or "",
    #                     "aiAnalysis": row['ai_analysis'] or ""
    #                 }, ensure_ascii=False, indent=2)
    #             }
    #             records.append(record)
    # finally:
    #     connection.close()

    return records


# ========== 数据增强 ==========

def augment_data(records: List[Dict]) -> List[Dict]:
    """
    数据增强策略：
    1. 同义词替换：替换情绪描述词
    2. 句子重组：打乱非关键语句顺序
    3. 背景信息变化：修改年级、性别等背景信息
    """
    augmented = []
    synonyms = {
        "失眠": ["睡不着觉", "入睡困难", "整夜翻来覆去"],
        "焦虑": ["紧张不安", "心里发慌", "坐立不安"],
        "抑郁": ["情绪低落", "心情很差", "提不起精神"],
        "压力大": ["压力很重", "喘不过气", "负担很重"],
        "自卑": ["觉得自己不行", "没有自信", "看不起自己"],
        "孤独": ["很孤单", "没有朋友", "感觉被孤立"],
    }

    for record in records:
        text = record["input"]
        for word, replacements in synonyms.items():
            if word in text:
                new_text = text.replace(word, random.choice(replacements))
                new_record = record.copy()
                new_record["input"] = new_text
                augmented.append(new_record)
                break  # 每条记录只增强一次

    return augmented


# ========== 主流程 ==========

def main():
    print("=" * 60)
    print("心理咨询记录 LoRA 微调 - 数据准备")
    print("=" * 60)

    os.makedirs(OUTPUT_DIR, exist_ok=True)

    # 1. 加载已有训练数据
    all_records = []
    if os.path.exists(TRAIN_FILE):
        with open(TRAIN_FILE, 'r', encoding='utf-8') as f:
            existing = json.load(f)
            all_records.extend(existing)
            print(f"已加载现有训练数据: {len(existing)} 条")

    # 2. 从数据库导出（如有配置）
    db_config = {
        'host': '127.0.0.1',
        'port': 3306,
        'user': 'root',
        'password': '12345678',
        'database': 'ai-agent-station-study'
    }
    db_records = export_from_database(db_config)
    if db_records:
        all_records.extend(db_records)
        print(f"从数据库导出: {len(db_records)} 条")

    # 3. 数据清洗和验证
    valid_records = []
    invalid_count = 0
    for record in all_records:
        if validate_output_format(record.get("output", "")):
            record["input"] = clean_counseling_text(record["input"])
            valid_records.append(record)
        else:
            invalid_count += 1

    print(f"有效记录: {len(valid_records)} 条，无效记录: {invalid_count} 条")

    # 4. 数据增强
    augmented = augment_data(valid_records)
    all_valid = valid_records + augmented
    print(f"数据增强后总计: {len(all_valid)} 条 (增强 {len(augmented)} 条)")

    # 5. 去重
    seen = set()
    unique_records = []
    for record in all_valid:
        key = record["input"][:100]
        if key not in seen:
            seen.add(key)
            unique_records.append(record)
    print(f"去重后: {len(unique_records)} 条")

    # 6. 划分训练集和验证集
    random.shuffle(unique_records)
    split_idx = int(len(unique_records) * TRAIN_RATIO)
    train_data = unique_records[:split_idx]
    eval_data = unique_records[split_idx:]

    # 7. 保存
    with open(TRAIN_FILE, 'w', encoding='utf-8') as f:
        json.dump(train_data, f, ensure_ascii=False, indent=2)

    with open(EVAL_FILE, 'w', encoding='utf-8') as f:
        json.dump(eval_data, f, ensure_ascii=False, indent=2)

    print(f"\n训练集: {len(train_data)} 条 -> {TRAIN_FILE}")
    print(f"验证集: {len(eval_data)} 条 -> {EVAL_FILE}")

    # 8. 统计风险等级分布
    risk_dist = {}
    for record in unique_records:
        try:
            json_match = re.search(r'\{[\s\S]*\}', record["output"])
            if json_match:
                data = json.loads(json_match.group())
                level = data.get("riskLevel", "unknown")
                risk_dist[level] = risk_dist.get(level, 0) + 1
        except (json.JSONDecodeError, KeyError):
            pass

    print(f"\n风险等级分布:")
    for level, count in sorted(risk_dist.items()):
        print(f"  {level}: {count} 条 ({count/len(unique_records)*100:.1f}%)")

    print(f"\n建议：为达到85%识别准确率，训练集建议至少 500+ 条标注数据")
    print(f"当前数据量: {len(train_data)} 条")
    if len(train_data) < 500:
        print(f"⚠ 数据量不足，建议继续收集和标注更多心理咨询记录")


if __name__ == "__main__":
    main()
