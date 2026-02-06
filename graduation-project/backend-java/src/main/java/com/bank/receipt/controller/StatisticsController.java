package com.bank.receipt.controller;

import com.bank.receipt.dto.response.StatisticsResponse;
import com.bank.receipt.service.StatisticsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@Slf4j
@RestController
@RequestMapping("/statistics")
@RequiredArgsConstructor
public class StatisticsController {

    private final StatisticsService statisticsService;

    @GetMapping("/today")
    public ResponseEntity<StatisticsResponse> getTodayStatistics() {
        try {
            log.info("Fetching today's statistics");
            StatisticsResponse response = statisticsService.getTodayStatistics();
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Failed to get today's statistics", e);
            throw new RuntimeException("Failed to get today's statistics: " + e.getMessage(), e);
        }
    }

    @GetMapping("/{date}")
    public ResponseEntity<StatisticsResponse> getStatisticsByDate(
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        try {
            log.info("Fetching statistics for date: {}", date);
            StatisticsResponse response = statisticsService.getStatistics(date);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Failed to get statistics for date: {}", date, e);
            throw new RuntimeException("Failed to get statistics: " + e.getMessage(), e);
        }
    }
}
