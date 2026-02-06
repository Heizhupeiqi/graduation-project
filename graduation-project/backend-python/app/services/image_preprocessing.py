import cv2
import numpy as np
from PIL import Image
from typing import Optional
from app.utils.logger import get_logger

logger = get_logger("ImagePreprocessing")


class ImagePreprocessingService:
    
    @staticmethod
    def preprocess_image(image: Image.Image) -> Image.Image:
        try:
            if image.mode != 'L':
                image = image.convert('L')
            img_array = np.array(image)
            
            img_array = cv2.threshold(
                img_array, 0, 255, cv2.THRESH_BINARY + cv2.THRESH_OTSU
            )[1]
            
            kernel = np.ones((1, 1), np.uint8)
            img_array = cv2.dilate(img_array, kernel, iterations=1)
            img_array = cv2.erode(img_array, kernel, iterations=1)
            
            return Image.fromarray(img_array)
            
        except Exception as e:
            logger.error(f"Image preprocessing failed: {str(e)}")
            return image
    
    @staticmethod
    def denoise_image(image: Image.Image) -> Image.Image:
        try:
            if image.mode != 'L':
                image = image.convert('L')
            img_array = np.array(image)
            
            denoised = cv2.fastNlMeansDenoising(img_array, h=10)
            
            return Image.fromarray(denoised)
            
        except Exception as e:
            logger.error(f"Image denoising failed: {str(e)}")
            return image
    
    @staticmethod
    def enhance_contrast(image: Image.Image) -> Image.Image:
        try:
            if image.mode != 'L':
                image = image.convert('L')
            img_array = np.array(image)
            
            clahe = cv2.createCLAHE(clipLimit=2.0, tileGridSize=(8, 8))
            enhanced = clahe.apply(img_array)
            
            return Image.fromarray(enhanced)
            
        except Exception as e:
            logger.error(f"Contrast enhancement failed: {str(e)}")
            return image
    
    @staticmethod
    def resize_image(image: Image.Image, max_width: int = 2000) -> Image.Image:
        try:
            width, height = image.size
            
            if width <= max_width:
                return image
            
            ratio = max_width / width
            new_height = int(height * ratio)
            
            return image.resize((max_width, new_height), Image.LANCZOS)
            
        except Exception as e:
            logger.error(f"Image resizing failed: {str(e)}")
            return image
