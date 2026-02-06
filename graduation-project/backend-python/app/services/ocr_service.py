import os
import base64
import time
import numpy as np
from io import BytesIO
from PIL import Image
from typing import Dict, Tuple

from paddleocr import PaddleOCR

from app.config import settings
from app.utils.logger import get_logger
from app.services.image_preprocessing import ImagePreprocessingService

logger = get_logger("OcrService")



class OcrService:
    _instance = None
    _ocr_engine = None
    
    def __new__(cls):
        if cls._instance is None:
            cls._instance = super().__new__(cls)
            cls._instance._initialized = False
        return cls._instance
    
    def __init__(self):
        if self._initialized:
            return
        
        try:
            logger.info(f"Initializing PaddleOCR with GPU={settings.OCR_USE_GPU}")
            logger.info(f"OCR Model Base: {settings.OCR_MODEL_BASE}")
            logger.info(f"  det_model_dir: {settings.OCR_DET_MODEL_DIR}")
            logger.info(f"  rec_model_dir: {settings.OCR_REC_MODEL_DIR}")
            logger.info(f"  cls_model_dir: {settings.OCR_CLS_MODEL_DIR}")
            
            self._ocr_engine = PaddleOCR(
                use_angle_cls=True,
                lang=settings.OCR_LANG,
                use_gpu=settings.OCR_USE_GPU,
                show_log=False,
                det_model_dir=settings.OCR_DET_MODEL_DIR,
                rec_model_dir=settings.OCR_REC_MODEL_DIR,
                cls_model_dir=settings.OCR_CLS_MODEL_DIR
            )
            self._initialized = True
            logger.info("PaddleOCR initialized successfully")
        except Exception as e:
            logger.error(f"Failed to initialize PaddleOCR: {str(e)}")
            raise
    
    def decode_base64_image(self, base64_data: str) -> Image.Image:
        try:
            image_data = base64.b64decode(base64_data)
            image = Image.open(BytesIO(image_data)).convert('RGB')
            return image
        except Exception as e:
            logger.error(f"Failed to decode base64 image: {str(e)}")
            raise ValueError("Invalid base64 image data")
    
    def extract_text(self, image: Image.Image, use_preprocessing: bool = False) -> Tuple[str, float]:
        try:
            if use_preprocessing:
                preprocessor = ImagePreprocessingService()
                image = preprocessor.resize_image(image)
                image = preprocessor.enhance_contrast(image)
                image = preprocessor.preprocess_image(image)
            
            result = self._ocr_engine.ocr(np.array(image), cls=True)
            
            if not result or not result[0]:
                return "", 0.0
            
            texts = []
            confidences = []
            
            for line in result[0]:
                if line:
                    text = line[1][0]
                    confidence = line[1][1]
                    texts.append(text)
                    confidences.append(confidence)
            
            full_text = "\n".join(texts)
            avg_confidence = sum(confidences) / len(confidences) if confidences else 0.0
            
            return full_text, avg_confidence
            
        except Exception as e:
            logger.error(f"OCR extraction failed: {str(e)}")
            raise
    
    def process_ocr(self, base64_image: str, use_preprocessing: bool = False) -> Dict:
        start_time = time.time()
        
        try:
            image = self.decode_base64_image(base64_image)
            text, confidence = self.extract_text(image, use_preprocessing)
            
            processing_time = (time.time() - start_time) * 1000
            
            logger.info(f"OCR completed in {processing_time:.2f}ms, confidence: {confidence:.2f}")
            
            return {
                "success": True,
                "text": text,
                "confidence": confidence,
                "processing_time_ms": processing_time,
                "error_message": None
            }
            
        except Exception as e:
            processing_time = (time.time() - start_time) * 1000
            error_msg = str(e)
            logger.error(f"OCR failed after {processing_time:.2f}ms: {error_msg}")
            
            return {
                "success": False,
                "text": "",
                "confidence": 0.0,
                "processing_time_ms": processing_time,
                "error_message": error_msg
            }
    
    def is_available(self) -> bool:
        return self._ocr_engine is not None
