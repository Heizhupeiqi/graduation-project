from pydantic import BaseModel, Field
from typing import Optional
from datetime import datetime


class OcrRequest(BaseModel):
    image_data: str = Field(..., description="Base64 encoded image data")
    use_preprocessing: bool = Field(default=False, description="Whether to apply image preprocessing")


class LlmExtractRequest(BaseModel):
    ocr_text: str = Field(..., description="OCR extracted text")
    receipt_id: Optional[str] = Field(None, description="Receipt ID for tracking")
    use_field_mapping: bool = Field(default=True, description="Whether to use field synonym mapping")


class HealthCheckRequest(BaseModel):
    pass
