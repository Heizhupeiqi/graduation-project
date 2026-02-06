from fastapi import FastAPI, HTTPException, status
from fastapi.middleware.cors import CORSMiddleware
from contextlib import asynccontextmanager
from datetime import datetime

from app.config import settings
from app.models.request import OcrRequest, LlmExtractRequest, HealthCheckRequest
from app.models.response import OcrResponse, LlmExtractResponse, HealthCheckResponse
from app.services.ocr_service import OcrService
from app.services.llm_service import LlmService
from app.utils.logger import get_logger

logger = get_logger("MainApp")

ocr_service = None
llm_service = None


@asynccontextmanager
async def lifespan(app: FastAPI):
    global ocr_service, llm_service
    
    logger.info(f"Starting {settings.APP_NAME} v{settings.APP_VERSION}")
    
    try:
        ocr_service = OcrService()
        logger.info("OCR Service initialized")
    except Exception as e:
        logger.warning(f"OCR Service initialization failed: {str(e)}")
    
    try:
        llm_service = LlmService()
        logger.info("LLM Service initialized")
    except Exception as e:
        logger.warning(f"LLM Service initialization failed: {str(e)}")
    
    yield
    
    logger.info("Shutting down application")


app = FastAPI(
    title=settings.APP_NAME,
    version=settings.APP_VERSION,
    lifespan=lifespan
)

app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)


@app.get("/health", response_model=HealthCheckResponse)
async def health_check():
    return HealthCheckResponse(
        status="healthy",
        service_name=settings.APP_NAME,
        version=settings.APP_VERSION,
        timestamp=datetime.now(),
        ocr_available=ocr_service.is_available() if ocr_service else False,
        llm_available=llm_service.is_available() if llm_service else False
    )


@app.post("/api/v1/ocr", response_model=OcrResponse)
async def ocr_recognize(request: OcrRequest):
    if ocr_service is None or not ocr_service.is_available():
        raise HTTPException(
            status_code=status.HTTP_503_SERVICE_UNAVAILABLE,
            detail="OCR service is not available"
        )
    
    try:
        result = ocr_service.process_ocr(
            base64_image=request.image_data,
            use_preprocessing=request.use_preprocessing
        )
        return OcrResponse(**result)
    except Exception as e:
        logger.error(f"OCR request failed: {str(e)}")
        raise HTTPException(
            status_code=status.HTTP_500_INTERNAL_SERVER_ERROR,
            detail=str(e)
        )


@app.post("/api/v1/llm/extract", response_model=LlmExtractResponse)
async def llm_extract(request: LlmExtractRequest):
    if llm_service is None or not llm_service.is_available():
        raise HTTPException(
            status_code=status.HTTP_503_SERVICE_UNAVAILABLE,
            detail="LLM service is not available"
        )
    
    try:
        result = llm_service.extract_fields(request.ocr_text)
        result["receipt_id"] = request.receipt_id
        return LlmExtractResponse(**result)
    except Exception as e:
        logger.error(f"LLM extraction request failed: {str(e)}")
        raise HTTPException(
            status_code=status.HTTP_500_INTERNAL_SERVER_ERROR,
            detail=str(e)
        )


@app.post("/api/v1/recognize", response_model=LlmExtractResponse)
async def recognize_receipt(request: OcrRequest):
    if ocr_service is None or not ocr_service.is_available():
        raise HTTPException(
            status_code=status.HTTP_503_SERVICE_UNAVAILABLE,
            detail="OCR service is not available"
        )
    
    if llm_service is None or not llm_service.is_available():
        raise HTTPException(
            status_code=status.HTTP_503_SERVICE_UNAVAILABLE,
            detail="LLM service is not available"
        )
    
    try:
        ocr_result = ocr_service.process_ocr(
            base64_image=request.image_data,
            use_preprocessing=request.use_preprocessing
        )
        
        if not ocr_result["success"]:
            return LlmExtractResponse(
                success=False,
                receipt_id=None,
                fields={
                    "payer": None,
                    "payee": None,
                    "amount": None,
                    "account": None,
                    "date": None,
                    "transaction_type": None,
                    "bank_name": None,
                    "remark": None
                },
                raw_response=None,
                processing_time_ms=ocr_result["processing_time_ms"],
                error_message=f"OCR failed: {ocr_result['error_message']}"
            )
        
        llm_result = llm_service.extract_fields(ocr_result["text"])
        llm_result["processing_time_ms"] += ocr_result["processing_time_ms"]
        
        if not llm_result["success"]:
            llm_result["error_message"] = f"OCR succeeded but LLM failed: {llm_result['error_message']}"
        
        return LlmExtractResponse(**llm_result)
        
    except Exception as e:
        logger.error(f"Receipt recognition failed: {str(e)}")
        raise HTTPException(
            status_code=status.HTTP_500_INTERNAL_SERVER_ERROR,
            detail=str(e)
        )


if __name__ == "__main__":
    import uvicorn
    uvicorn.run(
        "app.main:app",
        host=settings.HOST,
        port=settings.PORT,
        reload=True,
        log_level=settings.LOG_LEVEL.lower()
    )
