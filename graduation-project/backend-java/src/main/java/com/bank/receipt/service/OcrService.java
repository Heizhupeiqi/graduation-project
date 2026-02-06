package com.bank.receipt.service;

import com.bank.receipt.dto.response.RecognizeResponse;
import com.bank.receipt.entity.OcrResult;
import com.bank.receipt.repository.OcrResultRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.binary.Base64;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class OcrService {

    private final RestTemplate restTemplate;
    private final OcrResultRepository ocrResultRepository;

    @Value("${ai-service.base-url}")
    private String aiServiceBaseUrl;

    @Value("${ai-service.ocr-endpoint}")
    private String ocrEndpoint;

    public RecognizeResponse.ProcessingTime performOcr(String receiptId, MultipartFile file, boolean usePreprocessing) {
        long startTime = System.currentTimeMillis();
        String url = aiServiceBaseUrl + ocrEndpoint;

        try {
            String base64Image = Base64.encodeBase64String(file.getBytes());

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("image_data", base64Image);
            requestBody.put("use_preprocessing", usePreprocessing);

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
                String text = (String) body.get("text");
                Double confidence = (Double) body.get("confidence");
                String errorMessage = (String) body.get("error_message");

                OcrResult ocrResult = OcrResult.builder()
                    .receiptId(receiptId)
                    .ocrText(text)
                    .confidence(confidence)
                    .processingTimeMs(processingTime)
                    .success(success)
                    .errorMessage(errorMessage)
                    .build();

                ocrResultRepository.save(ocrResult);

                log.info("OCR completed for receiptId: {}, success: {}, time: {}ms", receiptId, success, processingTime);

                return RecognizeResponse.ProcessingTime.builder()
                    .ocrTimeMs(processingTime)
                    .build();
            } else {
                throw new RuntimeException("OCR service returned non-OK status");
            }

        } catch (Exception e) {
            long processingTime = System.currentTimeMillis() - startTime;
            log.error("OCR failed for receiptId: {}, error: {}", receiptId, e.getMessage(), e);

            OcrResult ocrResult = OcrResult.builder()
                .receiptId(receiptId)
                .ocrText("")
                .confidence(0.0)
                .processingTimeMs(processingTime)
                .success(false)
                .errorMessage(e.getMessage())
                .build();

            ocrResultRepository.save(ocrResult);

            throw new RuntimeException("OCR processing failed: " + e.getMessage(), e);
        }
    }
}
