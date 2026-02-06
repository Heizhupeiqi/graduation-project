package com.bank.receipt.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "validation_result")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ValidationResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "receipt_id", unique = true, nullable = false, length = 64)
    private String receiptId;

    @Column(name = "amount_valid")
    private Boolean amountValid;

    @Column(name = "account_valid")
    private Boolean accountValid;

    @Column(name = "date_valid")
    private Boolean dateValid;

    @Column(name = "payer_valid")
    private Boolean payerValid;

    @Column(name = "payee_valid")
    private Boolean payeeValid;

    @Column(name = "overall_valid")
    private Boolean overallValid;

    @Column(name = "validation_errors", columnDefinition = "TEXT")
    private String validationErrors;

    @Column(name = "create_time")
    @CreationTimestamp
    private LocalDateTime createTime;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "receipt_id", referencedColumnName = "receipt_id", insertable = false, updatable = false)
    private Receipt receipt;
}
