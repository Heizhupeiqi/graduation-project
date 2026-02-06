<template>
  <div class="detail-page">
    <!-- 加载状态 -->
    <div v-if="loading" class="loading-container">
      <el-icon class="is-loading" :size="40"><loading /></el-icon>
      <span>加载识别结果中...</span>
    </div>
    
    <!-- 错误状态 -->
    <el-alert v-else-if="error" :title="error" type="error" show-icon :closable="false" />
    
    <!-- 详情内容 -->
    <template v-else-if="receiptData">
      
      <!-- ==================== 区域①：回单图片与基础信息 ==================== -->
      <el-card class="info-section">
        <div class="info-header">
          <h2>银行回单识别系统 - 识别结果展示</h2>
          <el-button @click="handleBack" type="primary">
            <el-icon><arrow-left /></el-icon>
            返回进度页
          </el-button>
        </div>
        
        <div class="info-content">
          <div class="image-area">
            <el-image 
              v-if="imageUrl"
              :src="imageUrl"
              fit="contain"
              :preview-src-list="[imageUrl]"
              class="receipt-image"
            >
              <template #error>
                <div class="image-error">
                  <el-icon :size="50"><picture /></el-icon>
                  <span>图片加载失败</span>
                </div>
              </template>
            </el-image>
            <div v-else class="image-error">
              <el-icon :size="50"><picture /></el-icon>
              <span>暂无图片</span>
            </div>
            <div class="image-tip">点击图片可放大查看</div>
          </div>
          
          <div class="basic-info">
            <el-descriptions :column="1" border>
              <el-descriptions-item label="回单ID">
                <el-tag>{{ receiptData.receiptId }}</el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="文件名">
                {{ receiptData.fileName }}
              </el-descriptions-item>
              <el-descriptions-item label="上传时间">
                {{ receiptData.uploadTime }}
              </el-descriptions-item>
              <el-descriptions-item label="处理状态">
                <el-tag :type="statusType">{{ statusText }}</el-tag>
              </el-descriptions-item>
            </el-descriptions>
          </div>
        </div>
      </el-card>
      
      <!-- ==================== 区域②：OCR 识别结果展示区（全文本） ==================== -->
      <el-card class="section-card">
        <template #header>
          <div class="section-header">
            <span class="section-title">
              <el-icon><document /></el-icon>
              OCR 识别全文本
            </span>
            <div class="section-actions">
              <el-tag type="info" size="small">
                耗时: {{ receiptData.ocrResult?.processingTimeMs || 0 }} ms
              </el-tag>
              <el-button 
                :icon="ocrCollapsed ? 'ArrowDown' : 'ArrowUp'" 
                size="small" 
                text
                @click="ocrCollapsed = !ocrCollapsed"
              >
                {{ ocrCollapsed ? '展开' : '折叠' }}
              </el-button>
            </div>
          </div>
        </template>
        
        <el-collapse-transition>
          <div v-show="!ocrCollapsed" class="content-area">
            <el-scrollbar max-height="400px">
              <pre class="ocr-fulltext">{{ receiptData.ocrResult?.ocrText || '暂无 OCR 识别文本' }}</pre>
            </el-scrollbar>
            <div class="content-tip">
              <el-icon><info-filled /></el-icon>
              此区域显示 OCR 引擎识别的原始文本，未经任何处理和解析
            </div>
          </div>
        </el-collapse-transition>
      </el-card>
      
      <!-- ==================== 区域③：LLM 字段提取结果区（结构化） ==================== -->
      <el-card class="section-card">
        <template #header>
          <div class="section-header">
            <span class="section-title">
              <el-icon><collection /></el-icon>
              LLM 提取结果
            </span>
            <div class="section-actions">
              <el-tag type="success" size="small">
                耗时: {{ receiptData.llmResult?.processingTimeMs || 0 }} ms
              </el-tag>
              <el-button 
                :icon="llmCollapsed ? 'ArrowDown' : 'ArrowUp'" 
                size="small" 
                text
                @click="llmCollapsed = !llmCollapsed"
              >
                {{ llmCollapsed ? '展开' : '折叠' }}
              </el-button>
            </div>
          </div>
        </template>
        
        <el-collapse-transition>
          <div v-show="!llmCollapsed" class="content-area">
            <el-table 
              :data="llmTableData" 
              border 
              stripe
              :row-class-name="getLlmRowClass"
            >
              <el-table-column prop="fieldName" label="字段名" width="150" align="center">
                <template #default="{ row }">
                  <strong>{{ row.fieldName }}</strong>
                </template>
              </el-table-column>
              <el-table-column prop="value" label="提取值" min-width="200">
                <template #default="{ row }">
                  <span :class="{ 'error-field': row.hasError }">
                    {{ row.value || '-' }}
                  </span>
                </template>
              </el-table-column>
              <el-table-column prop="sourceText" label="OCR 来源文本" min-width="300" show-overflow-tooltip>
                <template #default="{ row }">
                  <span class="source-text">{{ row.sourceText || '-' }}</span>
                </template>
              </el-table-column>
            </el-table>
            <div class="content-tip">
              <el-icon><info-filled /></el-icon>
              此区域显示 LLM 从 OCR 文本中提取的结构化字段及其来源
            </div>
          </div>
        </el-collapse-transition>
      </el-card>
      
      <!-- ==================== 区域④：字段校验与对比结果区 ==================== -->
      <el-card class="section-card">
        <template #header>
          <div class="section-header">
            <span class="section-title">
              <el-icon><select /></el-icon>
              字段校验结果
            </span>
            <div class="section-actions">
              <el-tag :type="overallValidType" size="large" effect="dark">
                {{ overallValidText }}
              </el-tag>
            </div>
          </div>
        </template>
        
        <div class="content-area">
          <el-table 
            :data="validationTableData" 
            border
            :row-class-name="getValidationRowClass"
          >
            <el-table-column prop="fieldName" label="字段名" width="150" align="center">
              <template #default="{ row }">
                <strong>{{ row.fieldName }}</strong>
              </template>
            </el-table-column>
            <el-table-column prop="valid" label="是否通过" width="120" align="center">
              <template #default="{ row }">
                <el-tag :type="row.valid ? 'success' : 'danger'" size="large">
                  {{ row.valid ? '✓ 通过' : '✗ 失败' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="errorReason" label="错误原因" min-width="300">
              <template #default="{ row }">
                <span v-if="!row.valid" class="error-reason">
                  {{ row.errorReason }}
                </span>
                <span v-else style="color: #67c23a;">
                  <el-icon><circle-check /></el-icon>
                  校验通过
                </span>
              </template>
            </el-table-column>
          </el-table>
          
          <div class="validation-summary">
            <el-divider />
            <div class="summary-content">
              <div class="summary-item">
                <span class="summary-label">总耗时：</span>
                <el-tag type="info">{{ totalProcessingTime }} ms</el-tag>
              </div>
              <div class="summary-item">
                <span class="summary-label">校验通过字段：</span>
                <el-tag type="success">{{ validFieldCount }} / {{ totalFieldCount }}</el-tag>
              </div>
            </div>
          </div>
        </div>
      </el-card>
      
    </template>
    
    <!-- 无数据状态 -->
    <el-empty v-else description="请从进度页面选择要查看的回单" />
  </div>
</template>

<script setup>
import { ref, computed, inject, watch } from 'vue'
import { 
  ArrowLeft, 
  Loading, 
  Picture, 
  Document, 
  Collection, 
  Select, 
  InfoFilled,
  CircleCheck 
} from '@element-plus/icons-vue'
import { receiptApi } from '../api/receipt'

const emit = defineEmits(['back'])

// 注入共享状态
const sharedState = inject('sharedState')

// 数据状态
const receiptData = ref(null)
const loading = ref(false)
const error = ref('')

// 折叠状态
const ocrCollapsed = ref(false)
const llmCollapsed = ref(false)

// 当前回单ID
const currentReceiptId = computed(() => sharedState.currentReceiptId)

// 图片URL (使用后端API路径)
const imageUrl = computed(() => {
  if (receiptData.value?.filePath) {
    // 通过后端API访问上传的图片
    return `/api/uploads/${receiptData.value.filePath}`
  }
  return ''
})

// 处理状态
const statusType = computed(() => {
  const status = receiptData.value?.status
  if (status === 'SUCCESS') return 'success'
  if (status === 'FAILED') return 'danger'
  return 'warning'
})

const statusText = computed(() => {
  const status = receiptData.value?.status
  const statusMap = {
    'PENDING': '处理中',
    'SUCCESS': '成功',
    'FAILED': '失败'
  }
  return statusMap[status] || '未知'
})

// 加载回单详情
const loadReceiptDetail = async (receiptId) => {
  if (!receiptId) return
  
  loading.value = true
  error.value = ''
  
  try {
    const response = await receiptApi.getReceipt(receiptId)
    receiptData.value = response
  } catch (err) {
    error.value = '加载回单详情失败: ' + (err.message || '未知错误')
    console.error('加载回单详情失败:', err)
  } finally {
    loading.value = false
  }
}

// LLM 提取结果表格数据
const llmTableData = computed(() => {
  const llm = receiptData.value?.llmResult || {}
  const validation = receiptData.value?.validationResult || {}
  const errorFields = validation.errorFields || []
  
  // 定义字段映射关系
  const fields = [
    { key: 'payer', name: '付款人', validKey: 'payerValid' },
    { key: 'payee', name: '收款人', validKey: 'payeeValid' },
    { key: 'amount', name: '金额', validKey: 'amountValid' },
    { key: 'transactionDate', name: '日期', validKey: 'dateValid' },
    { key: 'remark', name: '摘要', validKey: null }
  ]
  
  return fields.map(field => {
    // 后端直接返回字符串值，不是嵌套对象
    const value = llm[field.key] || '-'
    const isValid = field.validKey ? validation[field.validKey] : true
    
    return {
      fieldName: field.name,
      value: value,
      sourceText: '-',  // 当前后端不返回 sourceText，待后续优化
      hasError: !isValid
    }
  })
})

// LLM 表格行样式
const getLlmRowClass = ({ row }) => {
  return row.hasError ? 'error-row' : ''
}

// 校验结果表格数据
const validationTableData = computed(() => {
  const validation = receiptData.value?.validationResult || {}
  const errorFields = validation.errorFields || []
  
  const fields = [
    { name: '付款人', valid: validation.payerValid, field: 'payer' },
    { name: '收款人', valid: validation.payeeValid, field: 'payee' },
    { name: '金额', valid: validation.amountValid, field: 'amount' },
    { name: '日期', valid: validation.dateValid, field: 'date' }
  ]
  
  return fields.map(field => ({
    fieldName: field.name,
    valid: field.valid !== false,
    errorReason: !field.valid && errorFields.includes(field.field) 
      ? `${field.name}字段校验失败` 
      : ''
  }))
})

// 校验表格行样式
const getValidationRowClass = ({ row }) => {
  return !row.valid ? 'validation-error-row' : ''
}

// 整体校验状态
const overallValidType = computed(() => {
  const validation = receiptData.value?.validationResult
  return validation?.overallValid ? 'success' : 'danger'
})

const overallValidText = computed(() => {
  const validation = receiptData.value?.validationResult
  return validation?.overallValid ? '识别结果完全正确' : '存在识别错误字段'
})

// 统计信息
const validFieldCount = computed(() => {
  return validationTableData.value.filter(item => item.valid).length
})

const totalFieldCount = computed(() => {
  return validationTableData.value.length
})

const totalProcessingTime = computed(() => {
  const ocr = receiptData.value?.ocrResult?.processingTimeMs || 0
  const llm = receiptData.value?.llmResult?.processingTimeMs || 0
  return ocr + llm
})

// 返回进度页
const handleBack = () => {
  emit('back')
}

// 监听回单ID变化
watch(currentReceiptId, (newId) => {
  if (newId) {
    loadReceiptDetail(newId)
  }
}, { immediate: true })
</script>

<style scoped>
.detail-page {
  max-width: 1400px;
  margin: 0 auto;
  padding: 20px;
}

.loading-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 0;
  color: #909399;
}

.loading-container span {
  margin-top: 15px;
}

/* ==================== 区域①：回单图片与基础信息 ==================== */
.info-section {
  margin-bottom: 20px;
}

.info-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.info-header h2 {
  margin: 0;
  font-size: 22px;
  color: #303133;
}

.info-content {
  display: grid;
  grid-template-columns: 500px 1fr;
  gap: 30px;
}

.image-area {
  display: flex;
  flex-direction: column;
}

.receipt-image {
  width: 100%;
  height: 350px;
  border: 2px solid #e4e7ed;
  border-radius: 8px;
  overflow: hidden;
}

.image-error {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 350px;
  background: #fafafa;
  border: 2px dashed #dcdfe6;
  border-radius: 8px;
  color: #909399;
}

.image-error span {
  margin-top: 10px;
  font-size: 14px;
}

.image-tip {
  margin-top: 10px;
  text-align: center;
  color: #909399;
  font-size: 12px;
}

.basic-info {
  display: flex;
  flex-direction: column;
  justify-content: center;
}

/* ==================== 通用区域卡片样式 ==================== */
.section-card {
  margin-bottom: 20px;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.section-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 16px;
  font-weight: bold;
  color: #409eff;
}

.section-actions {
  display: flex;
  align-items: center;
  gap: 10px;
}

.content-area {
  padding: 10px 0;
}

.content-tip {
  display: flex;
  align-items: center;
  gap: 5px;
  margin-top: 10px;
  padding: 8px 12px;
  background: #f0f9ff;
  border-left: 3px solid #409eff;
  color: #606266;
  font-size: 13px;
  border-radius: 4px;
}

/* ==================== 区域②：OCR 全文本 ==================== */
.ocr-fulltext {
  font-family: 'Consolas', 'Monaco', 'Courier New', monospace;
  font-size: 13px;
  line-height: 1.8;
  white-space: pre-wrap;
  word-break: break-all;
  margin: 0;
  padding: 15px;
  background: #fafafa;
  border: 1px solid #e4e7ed;
  border-radius: 4px;
  color: #606266;
}

/* ==================== 区域③：LLM 提取结果表格 ==================== */
.error-field {
  color: #f56c6c;
  font-weight: bold;
}

.source-text {
  color: #909399;
  font-size: 13px;
}

/* 错误行高亮 */
:deep(.error-row) {
  background-color: #fef0f0 !important;
}

:deep(.error-row:hover > td) {
  background-color: #fde2e2 !important;
}

/* ==================== 区域④：字段校验结果 ==================== */
.error-reason {
  color: #f56c6c;
  font-weight: 500;
}

:deep(.validation-error-row) {
  background-color: #fef0f0 !important;
}

:deep(.validation-error-row:hover > td) {
  background-color: #fde2e2 !important;
}

.validation-summary {
  margin-top: 15px;
}

.summary-content {
  display: flex;
  gap: 30px;
  align-items: center;
}

.summary-item {
  display: flex;
  align-items: center;
  gap: 8px;
}

.summary-label {
  font-weight: 500;
  color: #606266;
}

/* ==================== 响应式设计 ==================== */
@media (max-width: 1200px) {
  .info-content {
    grid-template-columns: 1fr;
  }
}
</style>
