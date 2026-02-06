package com.bank.receipt.repository;

import com.bank.receipt.entity.Receipt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ReceiptRepository extends JpaRepository<Receipt, Long> {

    Optional<Receipt> findByReceiptId(String receiptId);
    
    boolean existsByReceiptId(String receiptId);

    List<Receipt> findAllByUploadTimeBetween(LocalDateTime start, LocalDateTime end);
}
