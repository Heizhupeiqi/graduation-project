package com.bank.receipt.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "statistics")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Statistics {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "stat_date", nullable = false)
    private LocalDate statDate;

    @Column(name = "total_receipts")
    private Integer totalReceipts;

    @Column(name = "successful_receipts")
    private Integer successfulReceipts;

    @Column(name = "partial_receipts")
    private Integer partialReceipts;

    @Column(name = "failed_receipts")
    private Integer failedReceipts;

    @Column(name = "success_rate", precision = 5, scale = 2)
    private BigDecimal successRate;

    @Column(name = "avg_ocr_time_ms")
    private Long avgOcrTimeMs;

    @Column(name = "avg_llm_time_ms")
    private Long avgLlmTimeMs;

    @Column(name = "avg_total_time_ms")
    private Long avgTotalTimeMs;

    @Column(name = "create_time")
    @CreationTimestamp
    private LocalDateTime createTime;

    @Column(name = "update_time")
    private LocalDateTime updateTime;
}
