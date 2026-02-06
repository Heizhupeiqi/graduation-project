package com.bank.receipt.repository;

import com.bank.receipt.entity.LlmResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface LlmResultRepository extends JpaRepository<LlmResult, Long> {

    Optional<LlmResult> findByReceiptId(String receiptId);

    List<LlmResult> findAllByCreateTimeBetween(LocalDateTime start, LocalDateTime end);
}
