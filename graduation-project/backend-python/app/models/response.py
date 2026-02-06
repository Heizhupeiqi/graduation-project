from pydantic import BaseModel, Field
from typing import Optional, Dict, Any
from datetime import datetime


class OcrResponse(BaseModel):
    success: bool
    text: str = Field(..., description="Extracted text from OCR")
    confidence: float = Field(..., description="Average confidence score")
    processing_time_ms: float = Field(..., description="Processing time in milliseconds")
    error_message: Optional[str] = None


class ReceiptField(BaseModel):
    payer: Optional[str] = Field(None, description="付款人")
    payee: Optional[str] = Field(None, description="收款人")
    amount: Optional[str] = Field(None, description="金额")
    account: Optional[str] = Field(None, description="账号")
    date: Optional[str] = Field(None, description="日期")
    transaction_type: Optional[str] = Field(None, description="交易类型")
    bank_name: Optional[str] = Field(None, description="银行名称")
    remark: Optional[str] = Field(None, description="备注")


class LlmExtractResponse(BaseModel):
    success: bool
    receipt_id: Optional[str] = None
    fields: ReceiptField
    raw_response: Optional[str] = Field(None, description="Raw LLM response")
    processing_time_ms: float = Field(..., description="Processing time in milliseconds")
    error_message: Optional[str] = None


class HealthCheckResponse(BaseModel):
    status: str
    service_name: str
    version: str
    timestamp: datetime
    ocr_available: bool
    llm_available: bool
