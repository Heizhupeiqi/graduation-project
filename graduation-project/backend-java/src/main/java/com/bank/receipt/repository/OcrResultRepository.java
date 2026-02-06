package com.bank.receipt.repository;

import com.bank.receipt.entity.OcrResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface OcrResultRepository extends JpaRepository<OcrResult, Long> {

    Optional<OcrResult> findByReceiptId(String receiptId);

    List<OcrResult> findAllByCreateTimeBetween(LocalDateTime start, LocalDateTime end);
}
