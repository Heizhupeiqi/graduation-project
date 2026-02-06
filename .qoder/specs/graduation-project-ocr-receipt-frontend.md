# 银行回单识别系统前端重构计划

## 一、项目概述

**项目性质**：本科毕业设计 - 实验型前端展示系统  
**技术栈**：Vue 3 + Element Plus + Axios  
**核心目标**：展示 OCR + 大语言模型在银行回单识别中的工作流程与实验结果

## 二、现状分析

### 当前结构
```
frontend-vue/src/
├── App.vue (Tab 导航: 3个页面)
├── api/receipt.js
└── components/
    ├── UploadComponent.vue   (上传与识别)
    ├── ResultComponent.vue   (结果查询)
    └── StatisticsComponent.vue (统计信息)
```

### 与规范差距

| 规范要求 | 当前状态 | 差距 |
|----------|----------|------|
| 页面1: 回单上传与识别 | 已有 UploadComponent | 需支持多张图片上传 |
| 页面2: 识别进度展示 | **缺失** | 需新增，展示 OCR→LLM→校验流程 |
| 页面3: 单张回单详情(四区域) | 部分实现 | 需重构为四区域布局 |
| 页面4: 识别统计 | 已有 StatisticsComponent | 需增加识别率公式展示 |

## 三、重构方案

### 3.1 目录结构调整

```
frontend-vue/src/
├── App.vue                     # 主容器(4个Tab页)
├── main.js
├── api/
│   └── receipt.js              # API封装(需扩展)
├── views/                      # [新增] 页面组件
│   ├── UploadPage.vue          # 页面1: 上传入口
│   ├── ProgressPage.vue        # 页面2: 进度展示 [新增]
│   ├── DetailPage.vue          # 页面3: 识别详情 [重构]
│   └── StatisticsPage.vue      # 页面4: 统计结果
├── components/                 # 可复用子组件
│   ├── ProgressItem.vue        # 单个回单进度条
│   ├── ImageViewer.vue         # 图片查看器
│   ├── OcrTextDisplay.vue      # OCR文本展示
│   ├── LlmResultDisplay.vue    # LLM结果展示
│   ├── ValidationTable.vue     # 校验结果表格
│   └── ConclusionBadge.vue     # 识别结论标签
└── utils/
    └── polling.js              # 轮询工具
```

### 3.2 页面设计

#### 页面1: 回单上传与识别页 (UploadPage.vue)

**功能改造**:
- [x] 拖拽上传 (已有)
- [ ] 支持多张图片上传 (limit: 1 → 多选)
- [ ] 显示已选文件列表(可删除)
- [ ] 点击"开始识别"后跳转到进度页

**布局**:
```
┌─────────────────────────────────┐
│  [拖拽上传区域]                  │
│  支持 jpg/png，可多选            │
├─────────────────────────────────┤
│  已选文件:                       │
│  • receipt1.jpg  [删除]         │
│  • receipt2.png  [删除]         │
├─────────────────────────────────┤
│  [开始识别]  [清空列表]          │
└─────────────────────────────────┘
```

#### 页面2: 识别进度展示页 (ProgressPage.vue) [新增核心]

**功能**:
- 对每张回单显示识别流程步骤条
- 步骤: 图片上传 → OCR识别 → LLM抽取 → 字段校验
- 支持多张回单并行显示
- 轮询获取处理状态 (1秒/次)

**布局**:
```
┌─────────────────────────────────────────┐
│  识别进度展示                            │
├─────────────────────────────────────────┤
│  回单1: receipt1.jpg                     │
│  [●]──[●]──[○]──[○]  状态: LLM处理中    │
│  上传   OCR  LLM  校验    [查看详情]     │
├─────────────────────────────────────────┤
│  回单2: receipt2.png                     │
│  [●]──[●]──[●]──[●]  状态: 完成 ✓       │
│  上传   OCR  LLM  校验    [查看详情]     │
├─────────────────────────────────────────┤
│  进度: 1/2 完成    [全部完成后查看统计]   │
└─────────────────────────────────────────┘
```

#### 页面3: 单张回单识别详情页 (DetailPage.vue) [核心重构]

**四区域布局** (论文最重要页面):

```
┌───────────────────┬───────────────────┐
│ 区域1: 原始图片    │ 区域2: OCR原始文本 │
│                   │                   │
│  [图片预览]        │  付款人:张三       │
│  [点击放大]        │  收款人:李四       │
│                   │  金额:1000.00     │
│                   │  ... (滚动查看)   │
│                   │  信心度: 95.6%    │
│                   │  耗时: 320ms      │
├───────────────────┼───────────────────┤
│ 区域3: LLM抽取结果 │ 区域4: 校验结果表格│
│                   │                   │
│  {                │ 字段名 |值  |状态  │
│   "payer_name":   │ 付款人 |张三|  ✔  │
│   "payer_account":│ 收款人 |李四|  ✔  │
│   "payee_name":   │ 金额   |1000|  ✔  │
│   "amount": ...   │ 日期   |...|  ✔  │
│  }                │                   │
│  耗时: 1200ms     │                   │
└───────────────────┴───────────────────┘
│  识别结论: [✓ 完全正确]                  │
└─────────────────────────────────────────┘
```

**字段定义** (规范要求):
- payer_name (付款人名称)
- payer_account (付款人账号)
- payee_name (收款人名称)
- payee_account (收款人账号)
- amount (金额)
- date (交易日期)
- remark (摘要)

#### 页面4: 识别统计与实验结果页 (StatisticsPage.vue)

**改造内容**:
- [x] 识别回单总数、成功数、失败数 (已有)
- [ ] 新增"部分正确"统计
- [ ] 明确展示识别率计算公式
- [x] 性能指标: OCR耗时、LLM耗时、总耗时 (已有)

**新增公式展示**:
```
识别率计算方式:
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
识别率 = 完全正确回单数 / 回单总数
      = 42 / 50
      = 84%
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
```

### 3.3 数据流与状态管理

**方案**: 使用 Vue 3 的 `provide/inject` 实现跨组件状态共享

```javascript
// App.vue
const sharedState = reactive({
  receiptIds: [],        // 当前批次的回单ID列表
  currentReceiptId: '',  // 当前查看的回单ID
})
provide('sharedState', sharedState)
```

**页面间导航流程**:
```
UploadPage     →[开始识别]→    ProgressPage
ProgressPage   →[查看详情]→    DetailPage
ProgressPage   →[全部完成]→    StatisticsPage
```

### 3.4 进度模拟实现 (用户选择)

**方案**: 根据平均耗时模拟进度动画，同时轮询真实状态

```javascript
// ProgressPage.vue
const ESTIMATED_TIMES = {
  ocr: 500,      // OCR预估耗时 ms
  llm: 1500,     // LLM预估耗时 ms
  validate: 200  // 校验预估耗时 ms
}

// 模拟进度 + 轮询真实状态
const startProgress = (receiptId) => {
  const progress = reactive({ step: 0, text: '准备中' })
  
  // 模拟进度动画
  setTimeout(() => { progress.step = 1; progress.text = '图片已上传' }, 100)
  setTimeout(() => { progress.step = 2; progress.text = 'OCR识别中...' }, 300)
  setTimeout(() => { progress.step = 3; progress.text = 'LLM抽取中...' }, ESTIMATED_TIMES.ocr + 300)
  setTimeout(() => { progress.step = 4; progress.text = '字段校验中...' }, ESTIMATED_TIMES.ocr + ESTIMATED_TIMES.llm + 300)
  
  // 同时轮询真实状态，完成后更新最终结果
  const timer = setInterval(async () => {
    const { status } = await receiptApi.getReceiptStatus(receiptId)
    if (status === 'SUCCESS') {
      progress.step = 5
      progress.text = '识别完成 ✓'
      clearInterval(timer)
    } else if (status === 'FAILED') {
      progress.step = -1
      progress.text = '识别失败 ✗'
      clearInterval(timer)
    }
  }, 1000)
  
  return progress
}
```

**展示效果**: 用户可以看到 OCR→LLM→校验 的流程动画，体现 AI 工作过程

## 四、实施步骤

### 步骤1: 基础架构调整
- [ ] 创建 `src/views/` 目录
- [ ] 创建 `src/utils/` 目录
- [ ] 修改 App.vue，新增4个Tab页
- [ ] 设置 provide/inject 共享状态

### 步骤2: 迁移现有页面
- [ ] UploadComponent.vue → views/UploadPage.vue (增强多图上传)
- [ ] StatisticsComponent.vue → views/StatisticsPage.vue (增加公式展示)

### 步骤3: 新增进度展示页 (核心)
- [ ] 创建 views/ProgressPage.vue
- [ ] 创建 components/ProgressItem.vue
- [ ] 实现轮询机制 (utils/polling.js)
- [ ] 测试多回单并行状态展示

### 步骤4: 重构详情页 (核心)
- [ ] 创建 views/DetailPage.vue (四区域布局)
- [ ] 创建 components/ImageViewer.vue
- [ ] 创建 components/OcrTextDisplay.vue
- [ ] 创建 components/LlmResultDisplay.vue
- [ ] 创建 components/ValidationTable.vue
- [ ] 创建 components/ConclusionBadge.vue

### 步骤5: API扩展
- [ ] 扩展 api/receipt.js，增加批量上传方法
- [ ] 确认图片获取接口

### 步骤6: 集成测试
- [ ] 测试完整流程: 上传→进度→详情→统计
- [ ] 测试多张回单并行识别
- [ ] 测试异常情况处理

## 五、关键文件清单

### 新增文件
| 文件路径 | 用途 |
|----------|------|
| src/views/UploadPage.vue | 页面1: 上传入口 |
| src/views/ProgressPage.vue | 页面2: 进度展示 |
| src/views/DetailPage.vue | 页面3: 识别详情 |
| src/views/StatisticsPage.vue | 页面4: 统计结果 |
| src/components/ProgressItem.vue | 单个回单进度条 |
| src/components/ImageViewer.vue | 图片查看器 |
| src/components/OcrTextDisplay.vue | OCR文本展示 |
| src/components/LlmResultDisplay.vue | LLM结果展示 |
| src/components/ValidationTable.vue | 校验结果表格 |
| src/components/ConclusionBadge.vue | 识别结论标签 |
| src/utils/polling.js | 轮询工具函数 |

### 修改文件
| 文件路径 | 修改内容 |
|----------|----------|
| src/App.vue | 调整Tab导航，集成4个页面，添加provide |
| src/api/receipt.js | 新增批量上传接口 |

### 删除文件
| 文件路径 | 原因 |
|----------|------|
| src/components/UploadComponent.vue | 迁移到views |
| src/components/ResultComponent.vue | 功能合并到DetailPage |
| src/components/StatisticsComponent.vue | 迁移到views |

## 六、用户确认的设计决策

| 问题 | 用户选择 | 实现方式 |
|------|----------|----------|
| 图片访问 | 静态资源路径 | 使用后端返回的 filePath 构造图片URL |
| 进度展示 | 模拟进度动画 | 根据预估耗时模拟步骤进度 + 轮询真实状态 |
| 识别模式 | 统一异步流程 | 移除"同步识别"按钮，全部走 上传→进度→详情 |

### 图片显示实现
```javascript
// DetailPage.vue
const imageUrl = computed(() => {
  // 使用后端返回的 filePath 构造静态资源URL
  return `/uploads/${receiptData.value?.filePath}`
})
```

### 流程变更
- **移除**: UploadComponent 中的"同步识别"按钮和相关逻辑
- **统一流程**: 上传 → 跳转进度页 → 点击查看详情

## 七、验证方式

1. **启动开发服务器**: `npm run dev`
2. **测试上传页面**: 上传多张图片，验证文件列表显示，点击"开始识别"
3. **测试进度页面**: 验证模拟进度动画效果，观察 OCR→LLM→校验 流程
4. **测试详情页面**: 点击"查看详情"，验证四区域布局和图片显示
5. **测试统计页面**: 验证识别率公式和统计数据展示
6. **端到端测试**: 完整走一遍 上传→进度→详情→统计 流程

## 八、注意事项

1. **前端不修改AI结果** - 所有数据完全来自后端接口
2. **展示过程而非结果** - 重点突出 OCR → LLM → 校验 的完整流程
3. **图片路径** - 使用静态资源路径访问图片 (需确认后端静态资源配置)
4. **字段一致性** - 严格使用规范定义的7个字段名
5. **移除同步识别** - 统一使用异步流程，更好地展示AI工作过程
