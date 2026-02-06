package com.bank.receipt.facade;

import com.bank.receipt.dto.response.ReceiptDetailVO;
import com.bank.receipt.dto.response.ReceiptStatusVO;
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
import org.springframework.stereotype.Component;

/**
 * 回单业务编排层 (Facade)
 * 负责聚合 OCR / LLM / 校验结果，统一返回前端所需的数据结构
 * Controller 仅调用 Facade，不直接处理业务逻辑
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ReceiptFacade {

    private final ReceiptRepository receiptRepository;
    private final OcrResultRepository ocrResultRepository;
    private final LlmResultRepository llmResultRepository;
    private final ValidationResultRepository validationResultRepository;

    /**
     * 获取回单完整详情 (聚合 OCR + LLM + 校验结果)
     * 
     * @param receiptId 回单ID
     * @return ReceiptDetailVO 前端期望的详情结构
     */
    public ReceiptDetailVO getReceiptDetail(String receiptId) {
        log.info("Fetching receipt detail for receiptId: {}", receiptId);

        // 查询回单基本信息
        Receipt receipt = receiptRepository.findByReceiptId(receiptId)
            .orElseThrow(() -> new RuntimeException("Receipt not found: " + receiptId));

        // 查询 OCR 结果
        OcrResult ocrResult = ocrResultRepository.findByReceiptId(receiptId).orElse(null);

        // 查询 LLM 抽取结果
        LlmResult llmResult = llmResultRepository.findByReceiptId(receiptId).orElse(null);

        // 查询校验结果
        ValidationResult validationResult = validationResultRepository.findByReceiptId(receiptId).orElse(null);

        // 构建返回 VO
        return ReceiptDetailVO.builder()
            .receiptId(receipt.getReceiptId())
            .fileName(receipt.getFileName())
            .filePath(receipt.getFilePath())
            .status(receipt.getStatus())
            .uploadTime(receipt.getUploadTime())
            .ocrResult(buildOcrResultVO(ocrResult))
            .llmResult(buildLlmResultVO(llmResult))
            .validationResult(buildValidationResultVO(validationResult))
            .build();
    }

    /**
     * 获取回单处理状态 (用于前端轮询)
     * 
     * @param receiptId 回单ID
     * @return ReceiptStatusVO 简洁的状态结构
     */
    public ReceiptStatusVO getReceiptStatus(String receiptId) {
        log.debug("Fetching receipt status for receiptId: {}", receiptId);

        Receipt receipt = receiptRepository.findByReceiptId(receiptId)
            .orElseThrow(() -> new RuntimeException("Receipt not found: " + receiptId));

        return ReceiptStatusVO.builder()
            .status(receipt.getStatus())
            .build();
    }

    /**
     * 构建 OCR 结果 VO
     */
    private ReceiptDetailVO.OcrResultVO buildOcrResultVO(OcrResult ocrResult) {
        if (ocrResult == null) {
            return null;
        }

        return ReceiptDetailVO.OcrResultVO.builder()
            .ocrText(ocrResult.getOcrText())
            .confidence(ocrResult.getConfidence())
            .processingTimeMs(ocrResult.getProcessingTimeMs())
            .build();
    }

    /**
     * 构建 LLM 抽取结果 VO
     */
    private ReceiptDetailVO.LlmResultVO buildLlmResultVO(LlmResult llmResult) {
        if (llmResult == null) {
            return null;
        }

        return ReceiptDetailVO.LlmResultVO.builder()
            .payer(llmResult.getPayer())
            .payerAccount(llmResult.getPayerAccount())
            .payee(llmResult.getPayee())
            .payeeAccount(llmResult.getPayeeAccount())
            .amount(llmResult.getAmount())
            .transactionDate(llmResult.getTransactionDate())
            .remark(llmResult.getRemark())
            .processingTimeMs(llmResult.getProcessingTimeMs())
            .build();
    }

    /**
     * 构建校验结果 VO
     */
    private ReceiptDetailVO.ValidationResultVO buildValidationResultVO(ValidationResult validationResult) {
        if (validationResult == null) {
            return null;
        }

        return ReceiptDetailVO.ValidationResultVO.builder()
            .overallValid(validationResult.getOverallValid())
            .payerValid(validationResult.getPayerValid())
            .payeeValid(validationResult.getPayeeValid())
            .amountValid(validationResult.getAmountValid())
            .accountValid(validationResult.getAccountValid())
            .dateValid(validationResult.getDateValid())
            .validationErrors(validationResult.getValidationErrors())
            .build();
    }
}
