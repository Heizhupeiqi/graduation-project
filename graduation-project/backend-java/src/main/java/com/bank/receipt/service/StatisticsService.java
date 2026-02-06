package com.bank.receipt.service;

import com.bank.receipt.dto.response.StatisticsResponse;
import com.bank.receipt.entity.OcrResult;
import com.bank.receipt.entity.LlmResult;
import com.bank.receipt.entity.Receipt;
import com.bank.receipt.entity.Statistics;
import com.bank.receipt.entity.ValidationResult;
import com.bank.receipt.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class StatisticsService {

    private final StatisticsRepository statisticsRepository;
    private final ReceiptRepository receiptRepository;
    private final OcrResultRepository ocrResultRepository;
    private final LlmResultRepository llmResultRepository;
    private final ValidationResultRepository validationResultRepository;

    @Transactional
    public synchronized void updateStatistics(String receiptId) {
        LocalDate today = LocalDate.now();
        LocalDateTime startOfDay = today.atStartOfDay();
        LocalDateTime endOfDay = today.atTime(23, 59, 59);

        Statistics statistics = statisticsRepository.findByStatDate(today)
            .orElse(Statistics.builder()
                .statDate(today)
                .totalReceipts(0)
                .successfulReceipts(0)
                .partialReceipts(0)
                .failedReceipts(0)
                .successRate(BigDecimal.ZERO)
                .avgOcrTimeMs(0L)
                .avgLlmTimeMs(0L)
                .avgTotalTimeMs(0L)
                .build());

        List<Receipt> todayReceipts = receiptRepository.findAllByUploadTimeBetween(startOfDay, endOfDay);
        List<OcrResult> todayOcrResults = ocrResultRepository.findAllByCreateTimeBetween(startOfDay, endOfDay);
        List<LlmResult> todayLlmResults = llmResultRepository.findAllByCreateTimeBetween(startOfDay, endOfDay);
        List<ValidationResult> todayValidations = validationResultRepository.findAllByCreateTimeBetween(startOfDay, endOfDay);

        int totalReceipts = todayReceipts.size();
        
        // 完全正确: overallValid = true
        int successfulReceipts = (int) todayValidations.stream()
            .filter(v -> Boolean.TRUE.equals(v.getOverallValid()))
            .count();
        
        // 部分正确: overallValid = false 但至少有一个字段校验通过
        int partialReceipts = (int) todayValidations.stream()
            .filter(v -> !Boolean.TRUE.equals(v.getOverallValid()))
            .filter(v -> hasAnyValidField(v))
            .count();
        
        // 识别有误: 没有任何字段校验通过
        int failedReceipts = totalReceipts - successfulReceipts - partialReceipts;

        BigDecimal successRate = totalReceipts > 0 
            ? BigDecimal.valueOf(successfulReceipts)
                .multiply(BigDecimal.valueOf(100))
                .divide(BigDecimal.valueOf(totalReceipts), 2, RoundingMode.HALF_UP)
            : BigDecimal.ZERO;

        long avgOcrTime = (long) todayOcrResults.stream()
            .filter(OcrResult::getSuccess)
            .mapToLong(OcrResult::getProcessingTimeMs)
            .average()
            .orElse(0.0);

        long avgLlmTime = (long) todayLlmResults.stream()
            .filter(LlmResult::getSuccess)
            .mapToLong(LlmResult::getProcessingTimeMs)
            .average()
            .orElse(0.0);

        long avgTotalTime = avgOcrTime + avgLlmTime;

        statistics.setTotalReceipts(totalReceipts);
        statistics.setSuccessfulReceipts(successfulReceipts);
        statistics.setPartialReceipts(partialReceipts);
        statistics.setFailedReceipts(failedReceipts);
        statistics.setSuccessRate(successRate);
        statistics.setAvgOcrTimeMs(avgOcrTime);
        statistics.setAvgLlmTimeMs(avgLlmTime);
        statistics.setAvgTotalTimeMs(avgTotalTime);
        statistics.setUpdateTime(LocalDateTime.now());

        statisticsRepository.save(statistics);

        log.info("Statistics updated for date: {}, total: {}, success: {}, partial: {}, failed: {}, rate: {}%", 
            today, totalReceipts, successfulReceipts, partialReceipts, failedReceipts, successRate);
    }

    /**
     * 检查是否有任何字段校验通过
     */
    private boolean hasAnyValidField(ValidationResult v) {
        return Boolean.TRUE.equals(v.getPayerValid()) ||
               Boolean.TRUE.equals(v.getPayeeValid()) ||
               Boolean.TRUE.equals(v.getAmountValid()) ||
               Boolean.TRUE.equals(v.getAccountValid()) ||
               Boolean.TRUE.equals(v.getDateValid());
    }

    public StatisticsResponse getStatistics(LocalDate date) {
        Statistics statistics = statisticsRepository.findByStatDate(date)
            .orElse(Statistics.builder()
                .statDate(date)
                .totalReceipts(0)
                .successfulReceipts(0)
                .partialReceipts(0)
                .failedReceipts(0)
                .successRate(BigDecimal.ZERO)
                .avgOcrTimeMs(0L)
                .avgLlmTimeMs(0L)
                .avgTotalTimeMs(0L)
                .build());

        return StatisticsResponse.builder()
            .statDate(statistics.getStatDate())
            .totalReceipts(statistics.getTotalReceipts())
            .successfulReceipts(statistics.getSuccessfulReceipts())
            .partialReceipts(statistics.getPartialReceipts())
            .failedReceipts(statistics.getFailedReceipts())
            .successRate(statistics.getSuccessRate())
            .avgOcrTimeMs(statistics.getAvgOcrTimeMs())
            .avgLlmTimeMs(statistics.getAvgLlmTimeMs())
            .avgTotalTimeMs(statistics.getAvgTotalTimeMs())
            .build();
    }

    public StatisticsResponse getTodayStatistics() {
        return getStatistics(LocalDate.now());
    }
}
