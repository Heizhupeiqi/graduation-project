# 银行回单识别系统

## 项目简介

银行回单识别系统是一个基于OCR和LLM技术的智能识别系统，用于自动识别银行回单中的关键信息字段。该系统采用前后端分离架构，支持银行回单图片上传、OCR文本识别、LLM语义字段提取、字段验证和识别准确性统计等功能。

## 技术架构

### 系统架构

```mermaid
flowchart TD
    A[Vue前端] -->|HTTP请求| B[Java Spring Boot]
    B -->|OCR/LLM请求| C[Python FastAPI]
    C -->|返回识别结果| B
    B -->|返回处理结果| A
    B -->|存储数据| D[MySQL数据库]
```

### 技术栈

| 模块 | 技术 | 版本 | 职责 |
|------|------|------|------|
| 前端 | Vue 3 | 3.3.8 | 用户界面、文件上传、结果展示 |
| 前端框架 | Element Plus | 2.4.4 | UI组件库 |
| 后端 | Java | 17 | 业务逻辑编排、数据存储、规则验证 |
| 后端框架 | Spring Boot | 3.2.0 | RESTful API、依赖注入、AOP |
| 数据库 | MySQL | 8.0+ | 数据持久化、统计信息存储 |
| AI服务 | Python | 3.9+ | OCR文本识别、LLM语义提取 |
| AI框架 | FastAPI | 0.104.1 | AI服务接口、异步处理 |
| OCR引擎 | PaddleOCR | 2.7.0 | 文本识别、版面分析 |
| LLM模型 | Qwen-7B-Chat | - | 语义字段提取、自然语言处理 |

### Python AI服务依赖版本（节选，对应 `backend-python/requirements.txt`）

| 库名 | 版本 | 说明 |
|------|------|------|
| fastapi | 0.104.1 | 提供AI服务的Web框架 |
| uvicorn[standard] | 0.24.0 | FastAPI ASGI服务器 |
| pydantic | 2.5.0 | 请求/响应模型校验 |
| python-multipart | 0.0.6 | 处理表单与文件上传 |
| paddlepaddle | 2.6.2 | PaddleOCR底层深度学习框架 |
| paddleocr | 2.7.0 | OCR文本识别与版面分析 |
| transformers | 4.37.2 | 大语言模型推理框架 |
| torch | 2.1.2 | 张量计算与模型加速 |
| accelerate | 0.25.0 | 多设备/多卡推理加速 |
| safetensors | 0.4.1 | 安全高效的权重文件格式 |
| sentencepiece | 0.1.99 | 子词分词模型支持 |
| tiktoken | 0.5.2 | 分词与token统计工具 |
| einops | 0.8.0 | 张量维度变换工具 |
| transformers-stream-generator | 0.0.5 | 流式生成输出支持 |
| numpy | 1.26.4 | 数值计算基础库 |
| pillow | 10.2.0 | 图像处理 |
| opencv-python | 4.6.0.66 | 图像读取与预处理 |
| python-dotenv | 1.0.0 | 读取 `.env` 配置 |
| loguru | 0.7.2 | 日志记录与格式化 |
| httpx | 0.27.2 | HTTP客户端，请求下游服务 |

## 项目结构

```
graduation-project/
├── backend-java/            # Java后端服务
│   ├── src/main/java/com/bank/receipt/  # Java源代码
│   ├── src/main/resources/  # 配置文件
│   ├── pom.xml              # Maven依赖
│   └── target/              # 编译输出
├── backend-python/          # Python AI服务
│   ├── app/                 # Python源代码（FastAPI、服务逻辑）
│   ├── models/              # 模型文件（当前目录主要为 Qwen-7B-Chat）
│   │   ├── assets/           # 模型自带资源
│   │   ├── examples/         # 示例
│   │   ├── config.json
│   │   ├── generation_config.json
│   │   ├── model-00001-of-00008.safetensors
│   │   ├── model-00002-of-00008.safetensors
│   │   ├── model-00003-of-00008.safetensors
│   │   ├── model-00004-of-00008.safetensors
│   │   ├── model-00005-of-00008.safetensors
│   │   ├── model-00006-of-00008.safetensors
│   │   ├── model-00007-of-00008.safetensors
│   │   ├── model-00008-of-00008.safetensors
│   │   ├── model.safetensors.index.json
│   │   ├── tokenizer_config.json
│   │   ├── qwen.tiktoken
│   │   └── README.md
│   ├── requirements.txt     # Python依赖（见上文依赖版本表）
│   ├── .env.example         # 环境变量示例
│   ├── .env                 # 实际环境配置（从 .env.example 复制修改）
│   └── logs/                # 运行日志（运行后生成）
├── frontend-vue/            # Vue前端
│   ├── src/                 # Vue源代码
│   ├── package.json         # 前端依赖
│   └── vite.config.js       # Vite配置
├── sql/                     # 数据库脚本
│   └── schema.sql           # 数据库表结构
├── start-all.bat            # 启动所有服务
├── start-python-service.bat # 启动Python服务
├── start-java-service.bat   # 启动Java服务
└── start-frontend.bat       # 启动前端服务
```

## 快速开始

### 环境准备

1. **安装必要的软件**
   - Python 3.9+ (推荐 3.10)
   - Java 17+
   - Maven 3.8+
   - Node.js 16+
   - MySQL 8.0+

2. **数据库初始化**
   - 启动MySQL服务
   - 创建数据库：`CREATE DATABASE bank_receipt CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;`
   - 执行SQL脚本：`mysql -u root -p bank_receipt < sql/schema.sql`

3. **模型准备**
   - PaddleOCR模型：默认在首次运行时自动下载（如需离线/固定目录，可参考 PaddleOCR 文档配置）
   - Qwen-7B-Chat模型：放置于 `backend-python/models/`（与 Python 服务 `LLM_MODEL_PATH` 默认值 `./models` 对应）

### 启动服务

#### 方法一：一键启动所有服务

```bash
# 双击运行
start-all.bat
```

#### 方法二：单独启动各服务

1. **启动Python AI服务**
   ```bash
   start-python-service.bat
   ```

2. **启动Java后端服务**
   ```bash
   start-java-service.bat
   ```

3. **启动Vue前端服务**
   ```bash
   start-frontend.bat
   ```

### 访问系统

- **前端界面**：http://localhost:3000
- **Java后端API**：http://localhost:8080/api
- **Python AI服务**：http://localhost:8000
- **Java健康检查**：http://localhost:8080/actuator/health
- **Python健康检查**：http://localhost:8000/health

## 配置说明

### Java后端配置

**配置文件**：`backend-java/src/main/resources/application.yml`

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/bank_receipt
    username: your_username  # 修改为实际用户名
    password: your_password  # 修改为实际密码

ai-service:
  base-url: http://localhost:8000
  ocr-endpoint: /api/v1/ocr
  llm-extract-endpoint: /api/v1/llm/extract
  recognize-endpoint: /api/v1/recognize
```

### Python AI服务配置

**配置文件**：`backend-python/.env` (从 .env.example 复制)

```env
# Server Configuration
HOST=0.0.0.0
PORT=8000

# OCR Configuration
OCR_USE_GPU=false  # 有GPU时设置为true
OCR_LANG=ch        # 语言：ch(中文), en(英文)

# LLM Configuration
LLM_MODEL_PATH=./models  # Qwen-7B-Chat 模型路径（默认加载 backend-python/models/）
LLM_USE_GPU=true                 # 有GPU时设置为true
LLM_MAX_LENGTH=2048              # 最大序列长度
LLM_TEMPERATURE=0.7              # 采样温度
```

### 前端配置

**配置文件**：`frontend-vue/vite.config.js`

```javascript
server: {
  port: 3000,
  proxy: {
    '/api': {
      target: 'http://localhost:8080',
      changeOrigin: true,
      rewrite: (path) => path
    }
  }
}
```

## API接口

### Java后端接口

| 接口路径 | 方法 | 功能 | 请求体 | 响应体 |
|----------|------|------|--------|--------|
| `/api/receipts/upload` | POST | 异步上传回单 | `file: MultipartFile, usePreprocessing: boolean` | `{receiptId, fileName, status, uploadTime, message}` |
| `/api/receipts/recognize` | POST | 同步识别回单 | `file: MultipartFile, usePreprocessing: boolean` | `{receiptId, success, fields, processingTimeMs, errorMessage}` |
| `/api/receipts/{receiptId}` | GET | 获取回单详情 | N/A | `Receipt对象` |
| `/api/receipts/{receiptId}/status` | GET | 获取处理状态 | N/A | `{receiptId, fileName, status, uploadTime, message}` |
| `/api/statistics/today` | GET | 获取今日统计 | N/A | `{totalReceipts, successfulReceipts, failedReceipts, successRate, processingTime}` |
| `/api/statistics/{date}` | GET | 获取指定日期统计 | N/A | `{totalReceipts, successfulReceipts, failedReceipts, successRate, processingTime}` |

### Python AI服务接口

| 接口路径 | 方法 | 功能 | 请求体 | 响应体 |
|----------|------|------|--------|--------|
| `/health` | GET | 健康检查 | N/A | `{status, serviceName, version, timestamp, ocr_available, llm_available}` |
| `/api/v1/ocr` | POST | OCR识别 | `{image_data: string, use_preprocessing: boolean}` | `{success, text, boxes, processing_time_ms, error_message}` |
| `/api/v1/llm/extract` | POST | LLM字段提取 | `{receipt_id: string, ocr_text: string}` | `{success, receipt_id, fields, raw_response, processing_time_ms, error_message}` |
| `/api/v1/recognize` | POST | 完整识别流程 | `{image_data: string, use_preprocessing: boolean}` | `{success, receipt_id, fields, processing_time_ms, error_message}` |

## 数据库设计

### 表结构

1. **receipt** - 回单主表
2. **ocr_result** - OCR识别结果
3. **llm_result** - LLM提取结果
4. **validation_result** - 字段验证结果
5. **statistics** - 统计信息

### 核心字段

- **receipt表**：receipt_id, file_name, status, upload_time, processing_time_ms, error_message
- **ocr_result表**：result_id, receipt_id, text, boxes, processing_time_ms, confidence
- **llm_result表**：result_id, receipt_id, payer, payee, amount, account, date, transaction_type, bank_name, remark
- **validation_result表**：result_id, receipt_id, payer_valid, payee_valid, amount_valid, account_valid, date_valid, overall_valid
- **statistics表**：stat_id, date, total_receipts, successful_receipts, failed_receipts, success_rate, avg_processing_time_ms

## 功能特性

### 1. 智能识别
- **OCR识别**：支持多种银行回单格式，自动识别文本内容
- **LLM提取**：使用大语言模型智能提取关键字段
- **字段映射**：支持字段同义词映射，提高识别准确率

### 2. 数据验证
- **格式验证**：验证金额、账号、日期等字段格式
- **逻辑验证**：验证字段间的逻辑关系
- **错误提示**：提供详细的验证错误信息

### 3. 统计分析
- **实时统计**：记录识别时间、成功率等指标
- **历史查询**：支持按日期查询统计数据
- **可视化展示**：前端提供统计图表

### 4. 工程特性
- **异步处理**：支持大文件和高并发处理
- **异常处理**：统一的错误处理机制
- **日志记录**：详细的操作和错误日志
- **安全防护**：文件大小限制、类型检查

## 性能优化

1. **资源管理**：Python服务使用单例模式管理OCR和LLM服务
2. **并发处理**：Java服务配置异步线程池
3. **缓存策略**：使用Hibernate二级缓存
4. **数据库优化**：添加适当的索引
5. **模型优化**：支持GPU加速、模型量化

## 部署指南

### 开发环境部署

1. **克隆项目**
   ```bash
   git clone <repository-url>
   cd graduation-project
   ```

2. **初始化数据库**
   ```bash
   mysql -u root -p < sql/schema.sql
   ```

3. **启动服务**
   ```bash
   # 方法1：一键启动
   start-all.bat
   
   # 方法2：单独启动
   start-python-service.bat
   start-java-service.bat
   start-frontend.bat
   ```

### 生产环境部署

1. **环境准备**
   - 服务器：Linux/Unix系统
   - 数据库：MySQL 8.0+，配置主从复制
   - 缓存：Redis（可选）
   - 负载均衡：Nginx（可选）

2. **构建部署**
   ```bash
   # 构建Java服务
   cd backend-java
   mvn clean package -DskipTests
   
   # 构建前端
   cd ../frontend-vue
   npm run build
   
   # 部署Python服务
   cd ../backend-python
   pip install -r requirements.txt
   ```

3. **服务管理**
   - 使用systemd管理Java和Python服务
   - 使用Nginx作为前端静态资源服务器和API网关
   - 配置HTTPS和CORS

## 模型配置

### PaddleOCR模型

1. **下载地址**：https://github.com/PaddlePaddle/PaddleOCR/blob/release/2.7/doc/doc_ch/models_list.md

2. **模型放置**：
   
   - 默认情况下，`paddleocr` 在首次运行时会自动下载所需模型到本机缓存目录，本项目无需手动准备 `det/rec/cls` 目录即可运行。
   - 如需离线部署或指定模型目录，请参考 PaddleOCR 官方文档自行配置模型路径。

### Qwen模型

1. **下载地址**：https://modelscope.cn/models/Qwen/Qwen-7B-Chat/summary

2. **模型放置**：
   ```
   backend-python/models/    # 本项目默认从该目录加载 Qwen-7B-Chat
   ├── config.json
   ├── generation_config.json
   ├── model-00001-of-00008.safetensors
   ├── ...
   ├── model-00008-of-00008.safetensors
   ├── model.safetensors.index.json
   ├── tokenizer_config.json
   └── qwen.tiktoken
   ```

## 常见问题

### 1. 服务启动失败

**症状**：Python服务启动时报错"Model not found"
**原因**：缺少OCR或LLM模型文件
**解决**：下载对应模型文件到指定目录

**症状**：Java服务连接数据库失败
**原因**：数据库配置错误或服务未启动
**解决**：检查MySQL服务状态和配置文件

### 2. 识别准确率低

**症状**：OCR识别结果乱码或缺失
**原因**：图片质量差、光线不足、字体特殊
**解决**：使用图片预处理、调整OCR参数

**症状**：LLM字段提取错误
**原因**：模型理解偏差、字段名称不标准
**解决**：更新字段映射表、微调LLM模型

### 3. 性能问题

**症状**：识别速度慢
**原因**：CPU运行、模型体积大、并发过高
**解决**：使用GPU加速、调整线程池配置

**症状**：内存占用高
**原因**：模型加载过多、缓存未清理
**解决**：优化模型加载策略、调整JVM参数

### 4. 前端问题

**症状**：文件上传失败
**原因**：文件大小超过限制、格式不支持
**解决**：检查文件大小和类型，修改配置

**症状**：API请求失败
**原因**：跨域配置错误、服务未启动
**解决**：检查CORS配置和服务状态

## 监控与维护

### 日志管理

- **Java日志**：`backend-java/logs/bank-receipt.log`
- **Python日志**：`backend-python/app/utils/logger.py` 配置
- **前端日志**：浏览器控制台

### 健康检查

- **Java服务**：http://localhost:8080/actuator/health
- **Python服务**：http://localhost:8000/health
- **数据库**：`SELECT 1;`

### 性能监控

- **JVM监控**：使用VisualVM或JConsole
- **Python监控**：使用psutil或Prometheus
- **数据库监控**：使用MySQL Workbench

## 扩展建议

1. **功能扩展**
   - 支持更多银行回单格式
   - 添加批量处理功能
   - 集成电子签名验证

2. **技术升级**
   - 升级到更新版本的模型
   - 引入分布式处理框架
   - 添加缓存层提高性能

3. **部署优化**
   - 容器化部署（Docker）
   - 微服务架构拆分
   - CI/CD自动化部署

## 开发指南

### 代码规范

- **Java**：遵循Google Java Style Guide
- **Python**：遵循PEP 8规范
- **Vue**：遵循Vue官方风格指南

### 开发流程

1. **环境搭建**：安装必要的开发工具
2. **代码修改**：在对应模块进行开发
3. **测试验证**：运行单元测试和集成测试
4. **提交代码**：遵循Git提交规范

### 测试建议

- **单元测试**：测试各个服务的核心功能
- **集成测试**：测试服务间的协作
- **性能测试**：测试系统在高负载下的表现
- **回归测试**：确保修改不会破坏现有功能

## 许可证

本项目采用MIT许可证，详见LICENSE文件。

## 联系方式

- **项目维护**：<your-email@example.com>
- **技术支持**：<support@example.com>
- **文档更新**：2026-01-12

---

**注意**：本项目为毕业设计作品，用于学习和研究目的。在生产环境中使用时，请根据实际需求进行适当的调整和优化。
