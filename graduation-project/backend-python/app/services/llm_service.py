import time
import json
import torch
import gc
from transformers import AutoTokenizer, AutoModelForCausalLM
from typing import Dict, Optional
from app.config import settings
from app.utils.logger import get_logger
from app.utils.field_mapping import get_system_prompt

logger = get_logger("LlmService")


class LlmService:
    _instance = None
    _model = None
    _tokenizer = None
    _device = None
    
    def __new__(cls):
        if cls._instance is None:
            cls._instance = super().__new__(cls)
            cls._instance._initialized = False
        return cls._instance
    
    def __init__(self):
        if self._initialized:
            return
        
        try:
            logger.info(f"正在初始化 Qwen 模型，路径: {settings.LLM_MODEL_PATH}")
            
            # 检测设备
            if settings.LLM_USE_GPU and torch.cuda.is_available():
                self._device = "cuda"
                gpu_memory = torch.cuda.get_device_properties(0).total_memory / 1024**3
                logger.info(f"检测到 GPU，显存: {gpu_memory:.1f}GB")
                
                # 警告：4GB 显存只能运行小模型
                if gpu_memory < 6:
                    logger.warning(f"显存较小 ({gpu_memory:.1f}GB)，请确保使用 Qwen-1.8B 模型")
            else:
                self._device = "cpu"
                logger.info("使用 CPU 模式运行（速度较慢）")
            
            logger.info(f"使用设备: {self._device}")
            
            # 加载 tokenizer
            self._tokenizer = AutoTokenizer.from_pretrained(
                settings.LLM_MODEL_PATH,
                trust_remote_code=True
            )
            
            # 加载模型（优化显存使用）
            load_kwargs = {
                "trust_remote_code": True,
                "low_cpu_mem_usage": True,  # 减少 CPU 内存使用
            }
            
            if self._device == "cuda":
                load_kwargs["device_map"] = "auto"
                load_kwargs["torch_dtype"] = torch.float16  # 使用 FP16 节省显存
                
                # 针对 4GB 显存的特殊优化：限制显存使用，留出空间给 KV Cache 和系统
                load_kwargs["max_memory"] = {0: "3.2GiB", "cpu": "12GiB"}
                logger.info("设置显存限制为 3.2GB，超出的部分将映射到内存 (CPU Offload)")
            else:
                load_kwargs["torch_dtype"] = torch.float32
            
            self._model = AutoModelForCausalLM.from_pretrained(
                settings.LLM_MODEL_PATH,
                **load_kwargs
            )
            
            if self._device == "cpu":
                self._model = self._model.to("cpu")
            
            self._model.eval()
            self._initialized = True
            
            # 显示显存使用情况
            if self._device == "cuda":
                used_memory = torch.cuda.memory_allocated() / 1024**3
                logger.info(f"模型加载完成，显存占用: {used_memory:.2f}GB")
            
            logger.info("Qwen 模型初始化成功")
            
        except Exception as e:
            logger.error(f"Qwen 模型初始化失败: {str(e)}")
            logger.error("请检查：1. 模型文件是否完整  2. 显存是否足够  3. 是否使用正确的模型版本")
            self._model = None
            self._tokenizer = None
    
    def generate_response(self, prompt: str, system_prompt: Optional[str] = None) -> str:
        if self._model is None or self._tokenizer is None:
            raise RuntimeError("Model not initialized")
        
        try:
            # 清理显存碎片
            if self._device == "cuda":
                torch.cuda.empty_cache()
                gc.collect()
                
            messages = []
            
            if system_prompt:
                messages.append({"role": "system", "content": system_prompt})
            
            messages.append({"role": "user", "content": prompt})
            
            text = self._tokenizer.apply_chat_template(
                messages,
                tokenize=False,
                add_generation_prompt=True
            )
            
            model_inputs = self._tokenizer([text], return_tensors="pt").to(self._device)
            
            with torch.no_grad():
                generated_ids = self._model.generate(
                    model_inputs.input_ids,
                    max_new_tokens=settings.LLM_MAX_LENGTH,
                    do_sample=False,  # 禁用采样，使用贪心解码（更快）
                    # temperature=settings.LLM_TEMPERATURE,  # 贪心模式不需要
                    # top_p=0.9,  # 贪心模式不需要
                    repetition_penalty=1.1
                )
            
            generated_ids = [
                output_ids[len(input_ids):]
                for input_ids, output_ids in zip(model_inputs.input_ids, generated_ids)
            ]
            
            response = self._tokenizer.batch_decode(generated_ids, skip_special_tokens=True)[0]
            
            # 再次清理
            if self._device == "cuda":
                torch.cuda.empty_cache()
            
            return response.strip()
            
        except Exception as e:
            logger.error(f"Failed to generate response: {str(e)}")
            raise
    
    def extract_fields(self, ocr_text: str) -> Dict:
        start_time = time.time()
        raw_response = ""  # 初始化变量，避免未定义错误
        
        try:
            system_prompt = get_system_prompt()
            user_prompt = f"请从以下银行回单OCR文本中提取关键信息：\n\n{ocr_text}\n\n请按照要求的JSON格式输出结果。"
            
            raw_response = self.generate_response(user_prompt, system_prompt)
            logger.info(f"LLM raw response length: {len(raw_response)}")
            logger.debug(f"LLM raw response: {raw_response[:500]}...")  # 记录前500个字符
            
            # 提取 JSON 部分 - 改进版
            json_start = raw_response.find("{")
            json_end = raw_response.rfind("}") + 1
            
            if json_start >= 0 and json_end > json_start:
                json_str = raw_response[json_start:json_end]
                logger.debug(f"Extracted JSON string length: {len(json_str)}")
                
                try:
                    fields = json.loads(json_str)
                    logger.info(f"成功解析JSON，提取到 {len(fields)} 个字段")
                except json.JSONDecodeError as json_err:
                    logger.error(f"JSON解析失败: {json_err}")
                    logger.error(f"JSON字符串的前200字符: {json_str[:200]}")
                    
                    # 尝试修复常见的JSON格式问题
                    json_str_fixed = self._try_fix_json(json_str)
                    if json_str_fixed:
                        try:
                            fields = json.loads(json_str_fixed)
                            logger.info(f"JSON修复成功，提取到 {len(fields)} 个字段")
                        except:
                            logger.error("JSON修复后仍然无法解析")
                            raise json_err
                    else:
                        raise json_err
            else:
                logger.warning(f"未在响应中找到有效的JSON格式 (json_start={json_start}, json_end={json_end})")
                logger.warning(f"原始响应: {raw_response[:200]}")
                fields = self._get_empty_fields()
            
            processing_time = (time.time() - start_time) * 1000
            
            logger.info(f"LLM extraction completed in {processing_time:.2f}ms")
            
            return {
                "success": True,
                "fields": fields,
                "raw_response": raw_response,
                "processing_time_ms": processing_time,
                "error_message": None
            }
            
        except json.JSONDecodeError as e:
            processing_time = (time.time() - start_time) * 1000
            error_msg = f"JSON解析失败: {str(e)}"
            logger.error(f"{error_msg}")
            logger.error(f"原始响应内容: {raw_response[:500]}")
            
            return {
                "success": False,
                "fields": self._get_empty_fields(),
                "raw_response": raw_response,
                "processing_time_ms": processing_time,
                "error_message": error_msg
            }
            
        except Exception as e:
            processing_time = (time.time() - start_time) * 1000
            error_msg = str(e)
            logger.error(f"LLM extraction failed after {processing_time:.2f}ms: {error_msg}")
            
            return {
                "success": False,
                "fields": self._get_empty_fields(),
                "raw_response": raw_response,
                "processing_time_ms": processing_time,
                "error_message": error_msg
            }
    
    def _get_empty_fields(self) -> Dict:
        """返回空字段字典"""
        return {
            "payer": None,
            "payee": None,
            "amount": None,
            "account": None,
            "date": None,
            "transaction_type": None,
            "bank_name": None,
            "remark": None
        }
    
    def _try_fix_json(self, json_str: str) -> Optional[str]:
        """尝试修复常见的JSON格式问题"""
        try:
            # 1. 去除首尾空白
            fixed = json_str.strip()
            
            # 2. 检查是否缺少开头的 {
            if not fixed.startswith('{'):
                logger.info("尝试添加缺失的开头 {")
                fixed = '{' + fixed
            
            # 3. 检查是否缺少结尾的 }
            if not fixed.endswith('}'):
                logger.info("尝试添加缺失的结尾 }")
                fixed = fixed + '}'
            
            # 4. 尝试解析修复后的JSON
            json.loads(fixed)
            logger.info("JSON修复成功")
            return fixed
            
        except Exception as e:
            logger.warning(f"JSON修复失败: {e}")
            return None
    
    def is_available(self) -> bool:
        return self._model is not None and self._tokenizer is not None
