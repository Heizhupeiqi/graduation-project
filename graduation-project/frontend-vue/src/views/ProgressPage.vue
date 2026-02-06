<template>
  <div class="progress-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>识别进度展示</span>
          <div class="header-actions">
            <el-tag type="info">共 {{ receiptList.length }} 张回单</el-tag>
            <el-tag :type="completedCount === receiptList.length ? 'success' : 'warning'">
              已完成 {{ completedCount }} / {{ receiptList.length }}
            </el-tag>
          </div>
        </div>
      </template>
      
      <!-- 空状态 -->
      <el-empty v-if="receiptList.length === 0" description="暂无识别任务，请先上传回单图片" />
      
      <!-- 进度列表 -->
      <div v-else class="progress-list">
        <div 
          v-for="receipt in receiptList" 
          :key="receipt.receiptId" 
          class="progress-item"
        >
          <div class="item-header">
            <span class="file-name">{{ receipt.fileName }}</span>
            <el-tag :type="getStatusType(progressMap[receipt.receiptId]?.finalStatus)">
              {{ progressMap[receipt.receiptId]?.statusText || '准备中' }}
            </el-tag>
          </div>
          
          <!-- 步骤条 -->
          <el-steps 
            :active="progressMap[receipt.receiptId]?.step || 0" 
            :status="getStepStatus(progressMap[receipt.receiptId])"
            size="small"
            class="progress-steps"
          >
            <el-step title="图片上传" />
            <el-step title="OCR识别" />
            <el-step title="LLM抽取" />
            <el-step title="字段校验" />
          </el-steps>
          
          <!-- 操作按钮 -->
          <div class="item-actions">
            <el-button 
              type="primary" 
              size="small" 
              text
              :disabled="!isProcessingComplete(receipt.receiptId)"
              @click="handleViewDetail(receipt.receiptId)"
            >
              <el-icon><view /></el-icon>
              查看详情
            </el-button>
          </div>
        </div>
      </div>
      
      <!-- 底部操作 -->
      <div v-if="receiptList.length > 0" class="footer-actions">
        <el-button @click="handleBackToUpload">
          <el-icon><arrow-left /></el-icon>
          返回上传
        </el-button>
        <el-button 
          type="success" 
          :disabled="completedCount === 0"
          @click="handleViewStatistics"
        >
          <el-icon><data-analysis /></el-icon>
          查看统计结果
        </el-button>
      </div>
    </el-card>
    
    <!-- AI 工作流程说明 -->
    <el-card class="info-card">
      <template #header>
        <span>AI 识别工作流程</span>
      </template>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="OCR 识别">
          PaddleOCR 对图片进行文字提取，输出原始文本
        </el-descriptions-item>
        <el-descriptions-item label="LLM 抽取">
          Qwen-1.8B 对 OCR 文本进行语义理解和字段抽取
        </el-descriptions-item>
        <el-descriptions-item label="字段校验">
          对抽取的字段进行规则校验（账号、金额、日期等）
        </el-descriptions-item>
        <el-descriptions-item label="结果判定">
          根据校验结果判定：完全正确 / 部分正确 / 识别有误
        </el-descriptions-item>
      </el-descriptions>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed, inject, onMounted, onUnmounted, watch } from 'vue'
import { View, ArrowLeft, DataAnalysis } from '@element-plus/icons-vue'
import { receiptApi } from '../api/receipt'

const emit = defineEmits(['view-detail', 'view-statistics'])

// 注入共享状态
const sharedState = inject('sharedState')

// 回单列表
const receiptList = computed(() => sharedState.receiptList || [])

// 进度映射表
const progressMap = reactive({})

// 轮询定时器
let pollingTimers = {}

// 预估耗时 (ms)
const ESTIMATED_TIMES = {
  upload: 100,
  ocr: 800,
  llm: 2000,
  validate: 300
}

// 计算已完成数量
const completedCount = computed(() => {
  return Object.values(progressMap).filter(
    p => p.finalStatus === 'SUCCESS' || p.finalStatus === 'FAILED'
  ).length
})

// 初始化进度监控
const initProgressTracking = (receiptId, fileName) => {
  // 初始化进度状态
  progressMap[receiptId] = reactive({
    step: 0,
    statusText: '准备中',
    finalStatus: 'PENDING'
  })
  
  // 模拟进度动画
  const timers = []
  
  // 步骤1: 图片已上传
  timers.push(setTimeout(() => {
    if (progressMap[receiptId].finalStatus === 'PENDING') {
      progressMap[receiptId].step = 1
      progressMap[receiptId].statusText = '图片已上传'
    }
  }, ESTIMATED_TIMES.upload))
  
  // 步骤2: OCR 识别中
  timers.push(setTimeout(() => {
    if (progressMap[receiptId].finalStatus === 'PENDING') {
      progressMap[receiptId].step = 2
      progressMap[receiptId].statusText = 'OCR 识别中...'
    }
  }, ESTIMATED_TIMES.upload + 200))
  
  // 步骤3: LLM 抽取中
  timers.push(setTimeout(() => {
    if (progressMap[receiptId].finalStatus === 'PENDING') {
      progressMap[receiptId].step = 3
      progressMap[receiptId].statusText = 'LLM 字段抽取中...'
    }
  }, ESTIMATED_TIMES.upload + ESTIMATED_TIMES.ocr + 200))
  
  // 步骤4: 字段校验中
  timers.push(setTimeout(() => {
    if (progressMap[receiptId].finalStatus === 'PENDING') {
      progressMap[receiptId].step = 4
      progressMap[receiptId].statusText = '字段校验中...'
    }
  }, ESTIMATED_TIMES.upload + ESTIMATED_TIMES.ocr + ESTIMATED_TIMES.llm + 200))
  
  // 轮询真实状态
  const startPolling = async () => {
    let pollInterval = 2000  // 初始2秒
    const maxInterval = 10000  // 最大10秒
    let pollCount = 0
    
    // 立即执行一次轮询（处理页面刷新或数据库已有结果的情况）
    const checkStatus = async () => {
      try {
        pollCount++
        const response = await receiptApi.getReceiptStatus(receiptId)
        const status = response.status || response
        
        if (status === 'SUCCESS') {
          progressMap[receiptId].step = 4
          progressMap[receiptId].statusText = '识别完成 ✓'
          progressMap[receiptId].finalStatus = 'SUCCESS'
          return true  // 完成
        } else if (status === 'FAILED') {
          progressMap[receiptId].statusText = '识别失败 ✗'
          progressMap[receiptId].finalStatus = 'FAILED'
          return true  // 完成
        } else {
          // 仍在处理中，逐渐增加轮询间隔
          if (pollCount > 5) {
            pollInterval = Math.min(pollInterval + 1000, maxInterval)
          }
          return false  // 未完成
        }
      } catch (error) {
        console.error(`轮询状态失败 [${receiptId}]:`, error)
        return false
      }
    }
    
    // 立即检查一次
    const isComplete = await checkStatus()
    if (isComplete) {
      timers.forEach(t => clearTimeout(t))
      return
    }
    
    // 持续轮询
    const pollTimer = setInterval(async () => {
      const isComplete = await checkStatus()
      if (isComplete) {
        clearInterval(pollTimer)
        timers.forEach(t => clearTimeout(t))
      }
    }, pollInterval)
    
    pollingTimers[receiptId] = { pollTimer, timers }
  }
  
  startPolling()
}

// 获取状态类型
const getStatusType = (status) => {
  switch (status) {
    case 'SUCCESS': return 'success'
    case 'FAILED': return 'danger'
    default: return 'warning'
  }
}

// 获取步骤条状态
const getStepStatus = (progress) => {
  if (!progress) return 'process'
  if (progress.finalStatus === 'FAILED') return 'error'
  if (progress.finalStatus === 'SUCCESS') return 'success'
  return 'process'
}

// 判断处理是否完成（无论成功或失败）
const isProcessingComplete = (receiptId) => {
  const progress = progressMap[receiptId]
  // 如果finalStatus是SUCCESS或FAILED，说明处理完成
  if (progress && (progress.finalStatus === 'SUCCESS' || progress.finalStatus === 'FAILED')) {
    return true
  }
  // 如果步骤达到4且状态不是PENDING，也认为可以查看
  if (progress && progress.step >= 4 && progress.finalStatus !== 'PENDING') {
    return true
  }
  return false
}

// 查看详情
const handleViewDetail = (receiptId) => {
  emit('view-detail', receiptId)
}

// 查看统计
const handleViewStatistics = () => {
  emit('view-statistics')
}

// 返回上传页面
const handleBackToUpload = () => {
  // 清理状态
  sharedState.receiptIds = []
  sharedState.receiptList = []
  Object.keys(progressMap).forEach(key => delete progressMap[key])
}

// 监听回单列表变化，启动进度跟踪
watch(() => receiptList.value, (newList) => {
  newList.forEach(receipt => {
    if (!progressMap[receipt.receiptId]) {
      initProgressTracking(receipt.receiptId, receipt.fileName)
    }
  })
}, { immediate: true, deep: true })

// 组件卸载时清理定时器
onUnmounted(() => {
  Object.values(pollingTimers).forEach(({ pollTimer, timers }) => {
    clearInterval(pollTimer)
    timers.forEach(t => clearTimeout(t))
  })
})
</script>

<style scoped>
.progress-page {
  max-width: 1000px;
  margin: 0 auto;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-header > span {
  font-size: 18px;
  font-weight: bold;
}

.header-actions {
  display: flex;
  gap: 10px;
}

.progress-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.progress-item {
  padding: 20px;
  background: #fafafa;
  border-radius: 8px;
  border: 1px solid #ebeef5;
}

.item-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
}

.file-name {
  font-weight: 500;
  font-size: 15px;
  color: #303133;
}

.progress-steps {
  margin: 20px 0;
}

.item-actions {
  display: flex;
  justify-content: flex-end;
  padding-top: 10px;
  border-top: 1px solid #ebeef5;
}

.footer-actions {
  display: flex;
  justify-content: space-between;
  margin-top: 30px;
  padding-top: 20px;
  border-top: 1px solid #ebeef5;
}

.info-card {
  margin-top: 20px;
}
</style>
