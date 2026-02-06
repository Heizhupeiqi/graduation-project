-- Bank Receipt Recognition System Database Schema
-- Author: Generated for Graduation Project
-- Date: 2024

-- Create database
CREATE DATABASE IF NOT EXISTS bank_receipt 
DEFAULT CHARACTER SET utf8mb4 
DEFAULT COLLATE utf8mb4_unicode_ci;

USE bank_receipt;

-- Drop tables if they exist (for clean setup)
DROP TABLE IF EXISTS `statistics`;
DROP TABLE IF EXISTS `validation_result`;
DROP TABLE IF EXISTS `llm_result`;
DROP TABLE IF EXISTS `ocr_result`;
DROP TABLE IF EXISTS `receipt`;

-- Table: receipt (回单信息表)
CREATE TABLE `receipt` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    `receipt_id` VARCHAR(64) NOT NULL UNIQUE COMMENT '回单唯一标识',
    `file_name` VARCHAR(255) COMMENT '原始文件名',
    `file_path` VARCHAR(500) COMMENT '文件存储路径',
    `file_size` BIGINT COMMENT '文件大小(字节)',
    `file_type` VARCHAR(50) COMMENT '文件类型(MIME类型)',
    `status` VARCHAR(20) NOT NULL DEFAULT 'PENDING' COMMENT '处理状态: PENDING/SUCCESS/FAILED',
    `upload_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '上传时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `error_message` TEXT COMMENT '错误信息',
    INDEX `idx_receipt_id` (`receipt_id`),
    INDEX `idx_status` (`status`),
    INDEX `idx_upload_time` (`upload_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='回单信息表';

-- Table: ocr_result (OCR识别结果表)
CREATE TABLE `ocr_result` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    `receipt_id` VARCHAR(64) NOT NULL UNIQUE COMMENT '回单ID',
    `ocr_text` TEXT COMMENT 'OCR识别的文本内容',
    `confidence` DECIMAL(5,2) COMMENT '识别置信度(0-100)',
    `processing_time_ms` BIGINT COMMENT 'OCR处理耗时(毫秒)',
    `success` TINYINT(1) COMMENT '是否成功: 0-失败, 1-成功',
    `error_message` TEXT COMMENT '错误信息',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX `idx_receipt_id` (`receipt_id`),
    INDEX `idx_create_time` (`create_time`),
    INDEX `idx_success` (`success`),
    CONSTRAINT `fk_ocr_receipt` FOREIGN KEY (`receipt_id`) REFERENCES `receipt` (`receipt_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='OCR识别结果表';

-- Table: llm_result (大模型抽取结果表)
CREATE TABLE `llm_result` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    `receipt_id` VARCHAR(64) NOT NULL UNIQUE COMMENT '回单ID',
    `payer` VARCHAR(200) COMMENT '付款人',
    `payee` VARCHAR(200) COMMENT '收款人',
    `amount` VARCHAR(50) COMMENT '金额',
    `account` VARCHAR(50) COMMENT '账号',
    `transaction_date` VARCHAR(50) COMMENT '交易日期',
    `transaction_type` VARCHAR(100) COMMENT '交易类型',
    `bank_name` VARCHAR(200) COMMENT '银行名称',
    `remark` VARCHAR(500) COMMENT '备注',
    `raw_response` TEXT COMMENT 'LLM原始响应',
    `processing_time_ms` BIGINT COMMENT 'LLM处理耗时(毫秒)',
    `success` TINYINT(1) COMMENT '是否成功: 0-失败, 1-成功',
    `error_message` TEXT COMMENT '错误信息',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX `idx_receipt_id` (`receipt_id`),
    INDEX `idx_create_time` (`create_time`),
    INDEX `idx_success` (`success`),
    INDEX `idx_amount` (`amount`),
    INDEX `idx_account` (`account`),
    CONSTRAINT `fk_llm_receipt` FOREIGN KEY (`receipt_id`) REFERENCES `receipt` (`receipt_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='大模型抽取结果表';

-- Table: validation_result (字段校验结果表)
CREATE TABLE `validation_result` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    `receipt_id` VARCHAR(64) NOT NULL UNIQUE COMMENT '回单ID',
    `amount_valid` TINYINT(1) COMMENT '金额是否有效: 0-无效, 1-有效',
    `account_valid` TINYINT(1) COMMENT '账号是否有效: 0-无效, 1-有效',
    `date_valid` TINYINT(1) COMMENT '日期是否有效: 0-无效, 1-有效',
    `payer_valid` TINYINT(1) COMMENT '付款人是否有效: 0-无效, 1-有效',
    `payee_valid` TINYINT(1) COMMENT '收款人是否有效: 0-无效, 1-有效',
    `overall_valid` TINYINT(1) COMMENT '整体是否有效: 0-无效, 1-有效',
    `validation_errors` TEXT COMMENT '校验错误信息',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX `idx_receipt_id` (`receipt_id`),
    INDEX `idx_create_time` (`create_time`),
    INDEX `idx_overall_valid` (`overall_valid`),
    CONSTRAINT `fk_validation_receipt` FOREIGN KEY (`receipt_id`) REFERENCES `receipt` (`receipt_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='字段校验结果表';

-- Table: statistics (统计信息表)
CREATE TABLE `statistics` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    `stat_date` DATE NOT NULL UNIQUE COMMENT '统计日期',
    `total_receipts` INT DEFAULT 0 COMMENT '总回单数',
    `successful_receipts` INT DEFAULT 0 COMMENT '成功回单数',
    `partial_receipts` INT DEFAULT 0 COMMENT '部分成功回单数',
    `failed_receipts` INT DEFAULT 0 COMMENT '失败回单数',
    `success_rate` DECIMAL(5,2) DEFAULT 0.00 COMMENT '成功率(%)',
    `avg_ocr_time_ms` BIGINT DEFAULT 0 COMMENT '平均OCR耗时(毫秒)',
    `avg_llm_time_ms` BIGINT DEFAULT 0 COMMENT '平均LLM耗时(毫秒)',
    `avg_total_time_ms` BIGINT DEFAULT 0 COMMENT '平均总耗时(毫秒)',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX `idx_stat_date` (`stat_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='统计信息表';

-- Insert sample statistics record for today
INSERT INTO `statistics` (`stat_date`, `total_receipts`, `successful_receipts`, `failed_receipts`, `success_rate`, `avg_ocr_time_ms`, `avg_llm_time_ms`, `avg_total_time_ms`)
VALUES (CURDATE(), 0, 0, 0, 0.00, 0, 0, 0)
ON DUPLICATE KEY UPDATE `stat_date` = `stat_date`;

-- Create view for receipt summary (optional)
CREATE OR REPLACE VIEW `v_receipt_summary` AS
SELECT 
    r.receipt_id,
    r.file_name,
    r.status,
    r.upload_time,
    o.ocr_text,
    o.confidence AS ocr_confidence,
    o.processing_time_ms AS ocr_time,
    l.payer,
    l.payee,
    l.amount,
    l.account,
    l.transaction_date,
    l.transaction_type,
    l.bank_name,
    v.overall_valid,
    (o.processing_time_ms + l.processing_time_ms) AS total_processing_time_ms
FROM receipt r
LEFT JOIN ocr_result o ON r.receipt_id = o.receipt_id
LEFT JOIN llm_result l ON r.receipt_id = l.receipt_id
LEFT JOIN validation_result v ON r.receipt_id = v.receipt_id;

-- Create view for daily statistics (optional)
CREATE OR REPLACE VIEW `v_daily_statistics` AS
SELECT 
    DATE(r.upload_time) AS stat_date,
    COUNT(*) AS total_receipts,
    SUM(CASE WHEN r.status = 'SUCCESS' THEN 1 ELSE 0 END) AS successful_receipts,
    SUM(CASE WHEN r.status = 'FAILED' THEN 1 ELSE 0 END) AS failed_receipts,
    ROUND(SUM(CASE WHEN r.status = 'SUCCESS' THEN 1 ELSE 0 END) * 100.0 / COUNT(*), 2) AS success_rate,
    AVG(o.processing_time_ms) AS avg_ocr_time_ms,
    AVG(l.processing_time_ms) AS avg_llm_time_ms,
    AVG(o.processing_time_ms + l.processing_time_ms) AS avg_total_time_ms
FROM receipt r
LEFT JOIN ocr_result o ON r.receipt_id = o.receipt_id
LEFT JOIN llm_result l ON r.receipt_id = l.receipt_id
GROUP BY DATE(r.upload_time);
