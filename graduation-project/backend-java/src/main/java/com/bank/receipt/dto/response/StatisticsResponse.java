package com.bank.receipt.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 统计数据响应 VO - 用于前端统计页面展示
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StatisticsResponse {

    private LocalDate statDate;
    private Integer totalReceipts;
    private Integer successfulReceipts;
    /** 部分正确数量 (有字段校验通过但不是全部通过) */
    private Integer partialReceipts;
    private Integer failedReceipts;
    /** 识别率 (百分比数值, 如 84.50) */
    private BigDecimal successRate;
    private Long avgOcrTimeMs;
    private Long avgLlmTimeMs;
    private Long avgTotalTimeMs;
}
