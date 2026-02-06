package com.bank.receipt.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RecognizeResponse {

    private String receiptId;
    private Boolean success;
    private ReceiptFields fields;
    private ProcessingTime processingTime;
    private ValidationResultInfo validation;
    private String errorMessage;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ReceiptFields {
        private String payer;
        private String payee;
        private String amount;
        private String account;
        private String date;
        private String transactionType;
        private String bankName;
        private String remark;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProcessingTime {
        private Long ocrTimeMs;
        private Long llmTimeMs;
        private Long totalTimeMs;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ValidationResultInfo {
        private Boolean amountValid;
        private Boolean accountValid;
        private Boolean dateValid;
        private Boolean payerValid;
        private Boolean payeeValid;
        private Boolean overallValid;
        private String validationErrors;
    }
}
