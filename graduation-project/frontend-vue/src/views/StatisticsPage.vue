<template>
  <div class="statistics-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>识别统计与实验结果</span>
          <el-date-picker
            v-model="selectedDate"
            type="date"
            placeholder="选择日期"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
            @change="handleDateChange"
          />
        </div>
      </template>
      
      <!-- 加载状态 -->
      <div v-if="loading" class="loading-container">
        <el-icon class="is-loading" :size="32"><loading /></el-icon>
        <span>加载统计数据中...</span>
      </div>
      
      <!-- 统计数据展示 -->
      <div v-else-if="statistics" class="statistics-content">
        <!-- 识别数量统计 -->
        <el-row :gutter="20" class="stats-row">
          <el-col :span="6">
            <el-statistic title="识别回单总数" :value="statistics.totalReceipts">
              <template #suffix>张</template>
            </el-statistic>
          </el-col>
          <el-col :span="6">
            <el-statistic title="完全正确数量" :value="statistics.successfulReceipts">
              <template #suffix>
                <span class="success-text">张</span>
              </template>
            </el-statistic>
          </el-col>
          <el-col :span="6">
            <el-statistic title="部分正确数量" :value="statistics.partialReceipts || 0">
              <template #suffix>
                <span class="warning-text">张</span>
              </template>
            </el-statistic>
          </el-col>
          <el-col :span="6">
            <el-statistic title="识别有误数量" :value="statistics.failedReceipts">
              <template #suffix>
                <span class="error-text">张</span>
              </template>
            </el-statistic>
          </el-col>
        </el-row>
        
        <el-divider>识别率计算</el-divider>
        
        <!-- 识别率公式展示 -->
        <el-card class="formula-card" shadow="never">
          <div class="formula-title">
            <el-icon><document /></el-icon>
            识别率计算方式（论文定义）
          </div>
          <div class="formula-content">
            <div class="formula-line">
              <span class="formula-label">识别率</span>
              <span class="formula-symbol">=</span>
              <span class="formula-fraction">
                <span class="fraction-top">完全正确回单数</span>
                <span class="fraction-line"></span>
                <span class="fraction-bottom">回单总数</span>
              </span>
            </div>
            <div class="formula-line">
              <span class="formula-label"></span>
              <span class="formula-symbol">=</span>
              <span class="formula-fraction">
                <span class="fraction-top">{{ statistics.successfulReceipts }}</span>
                <span class="fraction-line"></span>
                <span class="fraction-bottom">{{ statistics.totalReceipts }}</span>
              </span>
            </div>
            <div class="formula-line">
              <span class="formula-label"></span>
              <span class="formula-symbol">=</span>
              <span class="formula-result">{{ statistics.successRate }}%</span>
            </div>
          </div>
        </el-card>
        
        <el-divider>性能指标</el-divider>
        
        <!-- 平均处理耗时 -->
        <el-row :gutter="20">
          <el-col :span="8">
            <el-card shadow="hover" class="time-card">
              <div class="time-content">
                <div class="time-label">OCR 平均耗时</div>
                <div class="time-value">{{ statistics.avgOcrTimeMs || 0 }} <span class="time-unit">ms</span></div>
                <div class="time-desc">PaddleOCR 文字提取</div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="8">
            <el-card shadow="hover" class="time-card">
              <div class="time-content">
                <div class="time-label">LLM 平均耗时</div>
                <div class="time-value">{{ statistics.avgLlmTimeMs || 0 }} <span class="time-unit">ms</span></div>
                <div class="time-desc">Qwen-1.8B 字段抽取</div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="8">
            <el-card shadow="hover" class="time-card">
              <div class="time-content">
                <div class="time-label">总平均耗时</div>
                <div class="time-value">{{ statistics.avgTotalTimeMs || 0 }} <span class="time-unit">ms</span></div>
                <div class="time-desc">单张回单识别总时长</div>
              </div>
            </el-card>
          </el-col>
        </el-row>
        
        <el-divider>识别率可视化</el-divider>
        
        <!-- 成功率可视化 -->
        <div class="visualization-section">
          <el-progress
            type="circle"
            :percentage="parseFloat(statistics.successRate) || 0"
            :color="getProgressColor(statistics.successRate)"
            :width="200"
            :stroke-width="15"
          >
            <template #default="{ percentage }">
              <div class="progress-inner">
                <span class="percentage-value">{{ percentage }}%</span>
                <span class="percentage-label">识别率</span>
              </div>
            </template>
          </el-progress>
          
          <div class="rate-legend">
            <div class="legend-item">
              <span class="legend-color" style="background: #67c23a;"></span>
              <span>≥90% 优秀</span>
            </div>
            <div class="legend-item">
              <span class="legend-color" style="background: #e6a23c;"></span>
              <span>≥70% 良好</span>
            </div>
            <div class="legend-item">
              <span class="legend-color" style="background: #f56c6c;"></span>
              <span>≥50% 一般</span>
            </div>
            <div class="legend-item">
              <span class="legend-color" style="background: #909399;"></span>
              <span>&lt;50% 较差</span>
            </div>
          </div>
        </div>
      </div>
      
      <!-- 无数据状态 -->
      <el-empty v-else description="暂无统计数据" />
    </el-card>
    
    <!-- 实验说明 -->
    <el-card class="info-card">
      <template #header>
        <span>实验说明</span>
      </template>
      <el-descriptions :column="1" border>
        <el-descriptions-item label="OCR 技术">
          PaddleOCR - 百度飞桨开源 OCR 工具包
        </el-descriptions-item>
        <el-descriptions-item label="大语言模型">
          Qwen-1.8B - 阿里通义千问 1.8B 参数模型（本地部署，仅推理）
        </el-descriptions-item>
        <el-descriptions-item label="识别率定义">
          采用"完全正确"标准，所有字段校验通过才计入成功
        </el-descriptions-item>
        <el-descriptions-item label="研究目标">
          验证 OCR + LLM 推理在银行回单识别场景的工程可行性
        </el-descriptions-item>
      </el-descriptions>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Loading, Document } from '@element-plus/icons-vue'
import { receiptApi } from '../api/receipt'

const loading = ref(false)
const statistics = ref(null)
const selectedDate = ref(new Date().toISOString().split('T')[0])

// 加载统计数据
const loadStatistics = async (date) => {
  loading.value = true
  statistics.value = null

  try {
    const response = await receiptApi.getStatisticsByDate(date)
    statistics.value = response
  } catch (error) {
    ElMessage.error('加载统计数据失败: ' + (error.message || '未知错误'))
  } finally {
    loading.value = false
  }
}

// 日期变更处理
const handleDateChange = (date) => {
  if (date) {
    loadStatistics(date)
  }
}

// 获取进度条颜色
const getProgressColor = (percentage) => {
  const rate = parseFloat(percentage) || 0
  if (rate >= 90) return '#67c23a'
  if (rate >= 70) return '#e6a23c'
  if (rate >= 50) return '#f56c6c'
  return '#909399'
}

onMounted(() => {
  loadStatistics(selectedDate.value)
})
</script>

<style scoped>
.statistics-page {
  max-width: 1100px;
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

.statistics-content {
  padding: 10px 0;
}

.stats-row {
  text-align: center;
}

.success-text {
  color: #67c23a;
}

.warning-text {
  color: #e6a23c;
}

.error-text {
  color: #f56c6c;
}

/* 公式卡片 */
.formula-card {
  background: #f5f7fa;
  border: 1px dashed #dcdfe6;
}

.formula-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 16px;
  font-weight: bold;
  color: #409eff;
  margin-bottom: 20px;
}

.formula-content {
  display: flex;
  flex-direction: column;
  gap: 15px;
  padding-left: 30px;
}

.formula-line {
  display: flex;
  align-items: center;
  gap: 15px;
  font-size: 18px;
}

.formula-label {
  width: 60px;
  font-weight: bold;
}

.formula-symbol {
  width: 20px;
  text-align: center;
}

.formula-fraction {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.fraction-top,
.fraction-bottom {
  padding: 5px 15px;
}

.fraction-line {
  width: 100%;
  height: 2px;
  background: #303133;
}

.formula-result {
  font-size: 24px;
  font-weight: bold;
  color: #409eff;
}

/* 耗时卡片 */
.time-card {
  text-align: center;
}

.time-content {
  padding: 20px 0;
}

.time-label {
  font-size: 14px;
  color: #909399;
  margin-bottom: 10px;
}

.time-value {
  font-size: 32px;
  font-weight: bold;
  color: #303133;
}

.time-unit {
  font-size: 14px;
  color: #909399;
  margin-left: 5px;
}

.time-desc {
  font-size: 12px;
  color: #c0c4cc;
  margin-top: 8px;
}

/* 可视化区域 */
.visualization-section {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 60px;
  padding: 20px 0;
}

.progress-inner {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.percentage-value {
  font-size: 36px;
  font-weight: bold;
  color: #303133;
}

.percentage-label {
  font-size: 14px;
  color: #909399;
  margin-top: 5px;
}

.rate-legend {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 14px;
  color: #606266;
}

.legend-color {
  width: 16px;
  height: 16px;
  border-radius: 4px;
}

.info-card {
  margin-top: 20px;
}
</style>
