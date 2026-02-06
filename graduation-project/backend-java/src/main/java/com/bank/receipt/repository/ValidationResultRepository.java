package com.bank.receipt.repository;

import com.bank.receipt.entity.ValidationResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ValidationResultRepository extends JpaRepository<ValidationResult, Long> {

    Optional<ValidationResult> findByReceiptId(String receiptId);

    List<ValidationResult> findAllByCreateTimeBetween(LocalDateTime start, LocalDateTime end);
}
