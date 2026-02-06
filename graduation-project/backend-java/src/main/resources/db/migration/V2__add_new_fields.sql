-- 数据库迁移脚本 (可选，JPA ddl-auto: update 会自动执行)
-- 用于手动执行或生产环境部署

-- 1. LlmResult 表新增 payer_account 和 payee_account 字段
ALTER TABLE llm_result ADD COLUMN IF NOT EXISTS payer_account VARCHAR(50) AFTER payer;
ALTER TABLE llm_result ADD COLUMN IF NOT EXISTS payee_account VARCHAR(50) AFTER payee;

-- 2. Statistics 表新增 partial_receipts 字段
ALTER TABLE statistics ADD COLUMN IF NOT EXISTS partial_receipts INT DEFAULT 0 AFTER successful_receipts;
