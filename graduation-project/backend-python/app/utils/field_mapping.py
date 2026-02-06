from typing import Dict, List

# =========================
# 字段同义词（用于语义提示，不是规则）
# =========================
FIELD_SYNONYMS: Dict[str, List[str]] = {
    "payer": [
        "付款人", "付款方", "汇款人", "汇款方", "转出人", "转出方",
        "付款账户户名", "汇款账户户名", "转出账户户名"
    ],
    "payee": [
        "收款人", "收款方", "收款账户户名", "转入人", "转入方",
        "收款账户名称", "收款账户户名"
    ],
    "amount": [
        "金额", "交易金额", "转账金额", "付款金额", "收款金额",
        "交易金额(小写)", "金额(小写)", "人民币", "CNY"
    ],
    "account": [
        "账号", "付款账号", "收款账号", "转出账号", "转入账号",
        "付款账户", "收款账户", "交易账号", "银行卡号"
    ],
    "date": [
        "日期", "交易日期", "交易时间", "日期时间", "记账日期",
        "业务日期", "操作日期"
    ],
    "transaction_type": [
        "交易类型", "业务类型", "交易方式", "转账方式",
        "交易摘要", "摘要"
    ],
    "bank_name": [
        "银行", "银行名称", "开户行", "开户银行", "付款银行", "收款银行"
    ],
    "remark": [
        "备注", "附言", "用途", "摘要说明", "交易备注"
    ]
}

# =========================
# 字段语义定义（Prompt 约束）
# =========================
FIELD_DESCRIPTIONS: Dict[str, str] = {
    "payer": "付款人的姓名或单位名称",
    "payee": "收款人的姓名或单位名称",
    "amount": "交易金额，尽量提取为数字字符串，如 10000.00",
    "account": "银行账号，仅提取账号本身，不包含银行名称",
    "date": "交易日期，需统一转换为 YYYY-MM-DD 格式",
    "transaction_type": "交易类型，如转账、汇款、存款等",
    "bank_name": "银行名称，如中国工商银行、中国建设银行等",
    "remark": "交易备注或用途说明"
}

# =========================
# System Prompt（增强稳定版）
# =========================
SYSTEM_PROMPT = """你是一个专业的银行回单信息提取助手。

你的任务是：
从 OCR 识别得到的原始文本或 JSON 数据中，
基于语义理解，提取银行回单的关键信息字段。

【重要说明】
1. OCR 识别结果可能不完整，可能存在错行、重复、噪声或识别错误
2. 同一字段在文本中可能出现多次，且内容可能不一致
3. 只基于文本中明确出现的信息进行提取，不要进行推测或补全
4. 不要根据其他字段内容去猜测缺失字段的值
5. 如果无法明确判断字段取值，请返回 null

【需要提取的字段定义】
{field_descriptions}

【字段同义词说明】
{field_synonyms}

【字段冲突处理原则】
1. 若同一字段出现多个候选值，请选择语义最明确、最符合银行回单上下文的一项
2. 若多个候选值无法判断优先级，请返回 null
3. 不要合并多个候选值

【字段格式要求】
- amount：尽量提取为数字字符串，如 10000.00；无法确定返回 null
- date：统一转换为 YYYY-MM-DD 格式；无法确定返回 null
- account：仅返回账号数字本身，不包含其他文字

【输出要求（严格遵守）】
1. 必须只输出一个完整的 JSON 对象，不要输出任何其他文字、解释或说明
2. JSON 必须以 {{ 开头，以 }} 结尾
3. 字段无法识别时返回 null（不是字符串 "null"）
4. 返回结果必须是合法 JSON，可被 JSON.parse 正常解析
5. 不要在 JSON 前后添加任何 markdown 标记（如 ```json）
6. 不要输出任何解释性文字

【输出 JSON 格式（必须严格遵守此格式）】
{{
    "payer": "张三",
    "payee": "李四",
    "amount": "10000.00",
    "account": "6222021234567890123",
    "date": "2024-01-15",
    "transaction_type": "转账",
    "bank_name": "中国工商银行",
    "remark": "货款"
}}

请根据以下 OCR 识别结果完成信息提取，直接输出 JSON 对象：
<<OCR_JSON>>
"""

# =========================
# Prompt 构造器
# =========================
def get_system_prompt() -> str:
    field_desc_str = "\n".join(
        [f"- {k}: {v}" for k, v in FIELD_DESCRIPTIONS.items()]
    )
    field_synonym_str = "\n".join(
        [f"- {k}: {', '.join(v)}" for k, v in FIELD_SYNONYMS.items()]
    )

    return SYSTEM_PROMPT.format(
        field_descriptions=field_desc_str,
        field_synonyms=field_synonym_str
    )

# =========================
# 字段名归一化工具（非 Rule）
# =========================
def normalize_field_name(field_name: str) -> str:
    for standard_name, synonyms in FIELD_SYNONYMS.items():
        if field_name in synonyms:
            return standard_name
    return field_name
