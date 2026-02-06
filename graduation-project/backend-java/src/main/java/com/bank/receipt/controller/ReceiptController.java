package com.bank.receipt.controller;

import com.bank.receipt.dto.response.ReceiptDetailVO;
import com.bank.receipt.dto.response.ReceiptStatusVO;
import com.bank.receipt.dto.response.RecognizeResponse;
import com.bank.receipt.dto.response.UploadResponse;
import com.bank.receipt.entity.Receipt;
import com.bank.receipt.exception.BusinessException;
import com.bank.receipt.exception.ErrorCode;
import com.bank.receipt.facade.ReceiptFacade;
import com.bank.receipt.service.ReceiptService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Slf4j
@RestController
@RequestMapping("/receipts")
@RequiredArgsConstructor
public class ReceiptController {

    private final ReceiptService receiptService;
    private final ReceiptFacade receiptFacade;

    @PostMapping("/upload")
    public ResponseEntity<UploadResponse> uploadReceipt(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "usePreprocessing", defaultValue = "false") boolean usePreprocessing) {
        try {
            log.info("Received upload request for file: {}", file.getOriginalFilename());

            Receipt receipt = receiptService.createReceipt(file);

            receiptService.processReceiptAsync(receipt.getReceiptId(), file, usePreprocessing);

            UploadResponse response = UploadResponse.builder()
                .receiptId(receipt.getReceiptId())
                .fileName(receipt.getFileName())
                .status(receipt.getStatus())
                .uploadTime(receipt.getUploadTime())
                .message("Receipt uploaded successfully, processing started")
                .build();

            return ResponseEntity.status(HttpStatus.ACCEPTED).body(response);

        } catch (Exception e) {
            log.error("Upload failed for file: {}", file.getOriginalFilename(), e);
            throw new BusinessException(ErrorCode.UPLOAD_FAILED, "Failed to upload receipt: " + e.getMessage());
        }
    }

    @PostMapping("/recognize")
    public ResponseEntity<RecognizeResponse> recognizeReceipt(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "usePreprocessing", defaultValue = "false") boolean usePreprocessing) {
        try {
            log.info("Received recognize request for file: {}", file.getOriginalFilename());

            Receipt receipt = receiptService.createReceipt(file);

            RecognizeResponse response = receiptService.processReceiptSync(receipt.getReceiptId(), file, usePreprocessing);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("Recognition failed for file: {}", file.getOriginalFilename(), e);
            throw new BusinessException(ErrorCode.RECOGNITION_FAILED, "Failed to recognize receipt: " + e.getMessage());
        }
    }

    @GetMapping("/{receiptId}")
    public ResponseEntity<ReceiptDetailVO> getReceipt(@PathVariable String receiptId) {
        try {
            log.info("Fetching receipt detail for receiptId: {}", receiptId);
            ReceiptDetailVO detail = receiptFacade.getReceiptDetail(receiptId);
            return ResponseEntity.ok(detail);
        } catch (Exception e) {
            log.error("Failed to get receipt: {}", receiptId, e);
            throw new BusinessException(ErrorCode.RECEIPT_NOT_FOUND, "Failed to get receipt: " + e.getMessage());
        }
    }

    @GetMapping("/{receiptId}/status")
    public ResponseEntity<ReceiptStatusVO> getReceiptStatus(@PathVariable String receiptId) {
        try {
            log.debug("Fetching receipt status for receiptId: {}", receiptId);
            ReceiptStatusVO status = receiptFacade.getReceiptStatus(receiptId);
            return ResponseEntity.ok(status);
        } catch (Exception e) {
            log.error("Failed to get receipt status: {}", receiptId, e);
            throw new BusinessException(ErrorCode.RECEIPT_NOT_FOUND, "Failed to get receipt status: " + e.getMessage());
        }
    }
}
