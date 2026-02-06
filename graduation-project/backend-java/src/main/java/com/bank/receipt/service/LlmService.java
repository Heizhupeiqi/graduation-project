package com.bank.receipt.service;

import com.bank.receipt.dto.response.RecognizeResponse;
import com.bank.receipt.entity.LlmResult;
import com.bank.receipt.repository.LlmResultRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class LlmService {

    private final RestTemplate restTemplate;
    private final LlmResultRepository llmResultRepository;

    @Value("${ai-service.base-url}")
    private String aiServiceBaseUrl;

    @Value("${ai-service.llm-extract-endpoint}")
    private String llmExtractEndpoint;

    public RecognizeResponse.ProcessingTime performExtraction(String receiptId, String ocrText) {
        long startTime = System.currentTimeMillis();
        String url = aiServiceBaseUrl + llmExtractEndpoint;

        try {
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("ocr_text", ocrText);
            requestBody.put("receipt_id", receiptId);
            requestBody.put("use_field_mapping", true);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);

            ResponseEntity<Map> response = restTemplate.exchange(
                url,
                HttpMethod.POST,
                request,
                Map.class
            );

            long processingTime = System.currentTimeMillis() - startTime;

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                Map<String, Object> body = response.getBody();
                Boolean success = (Boolean) body.get("success");
                String rawResponse = (String) body.get("raw_response");
                String errorMessage = (String) body.get("error_message");

                Map<String, Object> fieldsMap = (Map<String, Object>) body.get("fields");

                LlmResult llmResult = LlmResult.builder()
                    .receiptId(receiptId)
                    .payer(getStringValue(fieldsMap, "payer"))
                    .payerAccount(getStringValue(fieldsMap, "payer_account"))
                    .payee(getStringValue(fieldsMap, "payee"))
                    .payeeAccount(getStringValue(fieldsMap, "payee_account"))
                    .amount(getStringValue(fieldsMap, "amount"))
                    .account(getStringValue(fieldsMap, "account"))
                    .transactionDate(getStringValue(fieldsMap, "date"))
                    .transactionType(getStringValue(fieldsMap, "transaction_type"))
                    .bankName(getStringValue(fieldsMap, "bank_name"))
                    .remark(getStringValue(fieldsMap, "remark"))
                    .rawResponse(rawResponse)
                    .processingTimeMs(processingTime)
                    .success(success)
                    .errorMessage(errorMessage)
                    .build();

                llmResultRepository.save(llmResult);

                log.info("LLM extraction completed for receiptId: {}, success: {}, time: {}ms", receiptId, success, processingTime);

                return RecognizeResponse.ProcessingTime.builder()
                    .llmTimeMs(processingTime)
                    .build();
            } else {
                throw new RuntimeException("LLM service returned non-OK status");
            }

        } catch (Exception e) {
            long processingTime = System.currentTimeMillis() - startTime;
            log.error("LLM extraction failed for receiptId: {}, error: {}", receiptId, e.getMessage(), e);

            LlmResult llmResult = LlmResult.builder()
                .receiptId(receiptId)
                .payer(null)
                .payee(null)
                .amount(null)
                .account(null)
                .transactionDate(null)
                .transactionType(null)
                .bankName(null)
                .remark(null)
                .rawResponse("")
                .processingTimeMs(processingTime)
                .success(false)
                .errorMessage(e.getMessage())
                .build();

            llmResultRepository.save(llmResult);

            throw new RuntimeException("LLM extraction failed: " + e.getMessage(), e);
        }
    }

    private String getStringValue(Map<String, Object> map, String key) {
        Object value = map.get(key);
        return value != null ? value.toString() : null;
    }
}
