package com.bank.receipt.exception;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ErrorCode {

    SUCCESS(200, "Success"),
    
    BAD_REQUEST(400, "Bad Request"),
    UNAUTHORIZED(401, "Unauthorized"),
    FORBIDDEN(403, "Forbidden"),
    NOT_FOUND(404, "Not Found"),
    
    INTERNAL_ERROR(500, "Internal Server Error"),
    SERVICE_UNAVAILABLE(503, "Service Unavailable"),
    
    FILE_UPLOAD_FAILED(1001, "File upload failed"),
    FILE_TOO_LARGE(1002, "File size exceeds limit"),
    INVALID_FILE_TYPE(1003, "Invalid file type"),
    UPLOAD_FAILED(1004, "Upload failed"),
    RECOGNITION_FAILED(1005, "Recognition failed"),
    
    OCR_SERVICE_ERROR(2001, "OCR service error"),
    LLM_SERVICE_ERROR(2002, "LLM service error"),
    AI_SERVICE_UNAVAILABLE(2003, "AI service unavailable"),
    
    VALIDATION_ERROR(3001, "Validation error"),
    RECEIPT_NOT_FOUND(3002, "Receipt not found"),
    RECEIPT_PROCESSING_FAILED(3003, "Receipt processing failed");

    private final int code;
    private final String message;
}
