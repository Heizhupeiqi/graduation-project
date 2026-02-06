package com.bank.receipt.service;

import com.bank.receipt.dto.response.RecognizeResponse;
import com.bank.receipt.entity.LlmResult;
import com.bank.receipt.entity.OcrResult;
import com.bank.receipt.entity.Receipt;
import com.bank.receipt.entity.ValidationResult;
import com.bank.receipt.repository.LlmResultRepository;
import com.bank.receipt.repository.OcrResultRepository;
import com.bank.receipt.repository.ReceiptRepository;
import com.bank.receipt.repository.ValidationResultRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReceiptService {

    private final ReceiptRepository receiptRepository;
    private final OcrResultRepository ocrResultRepository;
    private final OcrService ocrService;
    private final LlmService llmService;
    private final ValidationService validationService;
    private final StatisticsService statisticsService;
    private final LlmResultRepository llmResultRepository;
    private final FileStorageService fileStorageService;
    private final ValidationResultRepository validationResultRepository;

    @Async
    public void processReceiptAsync(String receiptId, MultipartFile file, boolean usePreprocessing) {
        try {
            log.info("Starting async processing for receiptId: {}", receiptId);

            // 每个步骤使用独立事务，避免@Async和@Transactional冲突
            performOcrStep(receiptId, file, usePreprocessing);
            performLlmStep(receiptId);
            performValidationStep(receiptId);
            updateReceiptStatusStep(receiptId);

            log.info("Async processing completed for receiptId: {}", receiptId);

        } catch (Exception e) {
            log.error("Async processing failed for receiptId: {}", receiptId, e);
            handleAsyncFailure(receiptId, e);
        } finally {
            statisticsService.updateStatistics(receiptId);
        }
    }

    @Transactional
    protected void performOcrStep(String receiptId, MultipartFile file, boolean usePreprocessing) {
        ocrService.performOcr(receiptId, file, usePreprocessing);
    }

    @Transactional
    protected void performLlmStep(String receiptId) {
        OcrResult ocrResult = ocrResultRepository.findByReceiptId(receiptId)
            .orElseThrow(() -> new RuntimeException("OCR result not found"));
        llmService.performExtraction(receiptId, ocrResult.getOcrText());
    }

    @Transactional
    protected void performValidationStep(String receiptId) {
        LlmResult llmResult = llmResultRepository.findByReceiptId(receiptId)
            .orElseThrow(() -> new RuntimeException("LLM result not found"));
        validationService.validateFields(receiptId);
    }

    @Transactional
    protected void updateReceiptStatusStep(String receiptId) {
        Receipt receipt = receiptRepository.findByReceiptId(receiptId)
            .orElseThrow(() -> new RuntimeException("Receipt not found"));

        ValidationResult validationResult = validationResultRepository.findByReceiptId(receiptId).orElse(null);
        
        if (validationResult != null && Boolean.TRUE.equals(validationResult.getOverallValid())) {
            receipt.setStatus("SUCCESS");
        } else {
            receipt.setStatus("FAILED");
            if (validationResult != null) {
                receipt.setErrorMessage(validationResult.getValidationErrors());
            }
        }

        receiptRepository.save(receipt);
    }

    @Transactional
    protected void handleAsyncFailure(String receiptId, Exception e) {
        Receipt receipt = receiptRepository.findByReceiptId(receiptId).orElse(null);
        
        if (receipt != null) {
            receipt.setStatus("FAILED");
            receipt.setErrorMessage(e.getMessage());
            receiptRepository.save(receipt);
        }
    }

    @Transactional
    public RecognizeResponse processReceiptSync(String receiptId, MultipartFile file, boolean usePreprocessing) {
        try {
            log.info("Starting sync processing for receiptId: {}", receiptId);

            RecognizeResponse.ProcessingTime ocrTime = ocrService.performOcr(receiptId, file, usePreprocessing);

            OcrResult ocrResult = ocrResultRepository.findByReceiptId(receiptId)
                .orElseThrow(() -> new RuntimeException("OCR result not found"));

            RecognizeResponse.ProcessingTime llmTime = llmService.performExtraction(receiptId, ocrResult.getOcrText());

            LlmResult llmResult = llmResultRepository.findByReceiptId(receiptId)
                .orElseThrow(() -> new RuntimeException("LLM result not found"));

            RecognizeResponse.ValidationResultInfo validation = validationService.validateFields(receiptId);

            Receipt receipt = receiptRepository.findByReceiptId(receiptId)
                .orElseThrow(() -> new RuntimeException("Receipt not found"));

            if (validation.getOverallValid()) {
                receipt.setStatus("SUCCESS");
            } else {
                receipt.setStatus("FAILED");
                receipt.setErrorMessage(validation.getValidationErrors());
            }

            receiptRepository.save(receipt);

            RecognizeResponse.ProcessingTime totalTime = RecognizeResponse.ProcessingTime.builder()
                .ocrTimeMs(ocrTime.getOcrTimeMs())
                .llmTimeMs(llmTime.getLlmTimeMs())
                .totalTimeMs(ocrTime.getOcrTimeMs() + llmTime.getLlmTimeMs())
                .build();

            RecognizeResponse.ReceiptFields fields = RecognizeResponse.ReceiptFields.builder()
                .payer(llmResult.getPayer())
                .payee(llmResult.getPayee())
                .amount(llmResult.getAmount())
                .account(llmResult.getAccount())
                .date(llmResult.getTransactionDate())
                .transactionType(llmResult.getTransactionType())
                .bankName(llmResult.getBankName())
                .remark(llmResult.getRemark())
                .build();

            log.info("Sync processing completed for receiptId: {}, status: {}", receiptId, receipt.getStatus());

            return RecognizeResponse.builder()
                .receiptId(receiptId)
                .success(validation.getOverallValid())
                .fields(fields)
                .processingTime(totalTime)
                .validation(validation)
                .errorMessage(validation.getOverallValid() ? null : validation.getValidationErrors())
                .build();

        } catch (Exception e) {
            log.error("Sync processing failed for receiptId: {}", receiptId, e);

            Receipt receipt = receiptRepository.findByReceiptId(receiptId)
                .orElse(null);

            if (receipt != null) {
                receipt.setStatus("FAILED");
                receipt.setErrorMessage(e.getMessage());
                receiptRepository.save(receipt);
            }

            throw new RuntimeException("Receipt processing failed: " + e.getMessage(), e);
        } finally {
            statisticsService.updateStatistics(receiptId);
        }
    }

    @Transactional
    public Receipt createReceipt(MultipartFile file) {
        String receiptId = generateReceiptId();

        // 保存文件到磁盘并获取路径
        String filePath;
        try {
            filePath = fileStorageService.storeFile(file, receiptId);
            log.info("File stored for receiptId: {}, path: {}", receiptId, filePath);
            
            if (filePath == null || filePath.isEmpty()) {
                throw new RuntimeException("File storage returned null or empty path");
            }
        } catch (Exception e) {
            log.error("Failed to store file for receiptId: {}", receiptId, e);
            throw new RuntimeException("File storage failed: " + e.getMessage(), e);
        }

        Receipt receipt = Receipt.builder()
            .receiptId(receiptId)
            .fileName(file.getOriginalFilename())
            .filePath(filePath)
            .fileSize(file.getSize())
            .fileType(file.getContentType())
            .status("PENDING")
            .uploadTime(LocalDateTime.now())
            .build();

        return receiptRepository.save(receipt);
    }

    public Receipt getReceipt(String receiptId) {
        return receiptRepository.findByReceiptId(receiptId)
            .orElseThrow(() -> new RuntimeException("Receipt not found: " + receiptId));
    }

    private String generateReceiptId() {
        return "REC" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
