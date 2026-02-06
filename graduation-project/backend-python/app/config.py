import os
from dotenv import load_dotenv

load_dotenv()

class Settings:
    APP_NAME = "Bank Receipt AI Service"
    APP_VERSION = "1.0.0"
    
    HOST = os.getenv("HOST", "0.0.0.0")
    PORT = int(os.getenv("PORT", "5000"))
    
    OCR_USE_GPU = os.getenv("OCR_USE_GPU", "false").lower() == "true"
    OCR_LANG = os.getenv("OCR_LANG", "ch")
    
    # PaddleOCR 模型路径配置（避免中文路径问题）
    OCR_MODEL_BASE = os.getenv("OCR_MODEL_BASE", "D:/Environment/paddle_models/ocr")
    OCR_DET_MODEL_DIR = os.getenv("OCR_DET_MODEL_DIR", "D:/Environment/paddle_models/ocr/det")
    OCR_REC_MODEL_DIR = os.getenv("OCR_REC_MODEL_DIR", "D:/Environment/paddle_models/ocr/rec")
    OCR_CLS_MODEL_DIR = os.getenv("OCR_CLS_MODEL_DIR", "D:/Environment/paddle_models/ocr/cls")
    
    LLM_MODEL_PATH = os.getenv("LLM_MODEL_PATH", "./models")
    LLM_USE_GPU = os.getenv("LLM_USE_GPU", "true").lower() == "true"
    LLM_MAX_LENGTH = int(os.getenv("LLM_MAX_LENGTH", "256"))  # 进一步减少token，提升CPU模式速度
    LLM_TEMPERATURE = float(os.getenv("LLM_TEMPERATURE", "0.7"))
    
    UPLOAD_DIR = os.getenv("UPLOAD_DIR", "./uploads")
    MAX_UPLOAD_SIZE = int(os.getenv("MAX_UPLOAD_SIZE", 10 * 1024 * 1024))
    
    ALLOWED_EXTENSIONS = {".jpg", ".jpeg", ".png", ".bmp", ".tiff"}
    
    LOG_LEVEL = os.getenv("LOG_LEVEL", "INFO")

settings = Settings()
