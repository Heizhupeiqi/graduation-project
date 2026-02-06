package com.bank.receipt.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 回单详情 VO - 用于前端详情页面展示
 * 包含 OCR、LLM、校验结果的聚合数据
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReceiptDetailVO {

    private String receiptId;
    private String fileName;
    private String filePath;
    private String status;
    private LocalDateTime uploadTime;

    private OcrResultVO ocrResult;
    private LlmResultVO llmResult;
    private ValidationResultVO validationResult;

    /**
     * OCR 识别结果 VO
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OcrResultVO {
        private String ocrText;
        private Double confidence;
        private Long processingTimeMs;
    }

    /**
     * LLM 抽取结果 VO
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LlmResultVO {
        private String payer;
        private String payerAccount;
        private String payee;
        private String payeeAccount;
        private String amount;
        private String transactionDate;
        private String remark;
        private Long processingTimeMs;
    }

    /**
     * 校验结果 VO
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ValidationResultVO {
        private Boolean overallValid;
        private Boolean payerValid;
        private Boolean payeeValid;
        private Boolean amountValid;
        private Boolean accountValid;
        private Boolean dateValid;
        private String validationErrors;
    }
}
