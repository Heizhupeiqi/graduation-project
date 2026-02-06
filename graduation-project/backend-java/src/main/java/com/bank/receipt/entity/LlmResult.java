package com.bank.receipt.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "llm_result")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LlmResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "receipt_id", unique = true, nullable = false, length = 64)
    private String receiptId;

    @Column(name = "payer", length = 200)
    private String payer;

    @Column(name = "payer_account", length = 50)
    private String payerAccount;

    @Column(name = "payee", length = 200)
    private String payee;

    @Column(name = "payee_account", length = 50)
    private String payeeAccount;

    @Column(name = "amount", length = 50)
    private String amount;

    @Column(name = "account", length = 50)
    private String account;

    @Column(name = "transaction_date", length = 50)
    private String transactionDate;

    @Column(name = "transaction_type", length = 100)
    private String transactionType;

    @Column(name = "bank_name", length = 200)
    private String bankName;

    @Column(name = "remark", length = 500)
    private String remark;

    @Column(name = "raw_response", columnDefinition = "TEXT")
    private String rawResponse;

    @Column(name = "processing_time_ms")
    private Long processingTimeMs;

    @Column(name = "success")
    private Boolean success;

    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    @Column(name = "create_time")
    @CreationTimestamp
    private LocalDateTime createTime;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "receipt_id", referencedColumnName = "receipt_id", insertable = false, updatable = false)
    private Receipt receipt;
}
