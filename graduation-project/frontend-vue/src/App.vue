<template>
  <div class="app">
    <el-container>
      <el-header>
        <h1>银行回单识别系统</h1>
        <span class="subtitle">OCR + 大语言模型识别实验展示</span>
      </el-header>
      
      <el-main>
        <el-tabs v-model="activeTab" @tab-click="handleTabClick">
          <el-tab-pane label="上传识别" name="upload">
            <UploadPage @start-recognize="handleStartRecognize" />
          </el-tab-pane>
          
          <el-tab-pane label="识别进度" name="progress">
            <ProgressPage 
              @view-detail="handleViewDetail" 
              @view-statistics="handleViewStatistics"
            />
          </el-tab-pane>
          
          <el-tab-pane label="识别详情" name="detail">
            <DetailPage @back="handleBackToProgress" />
          </el-tab-pane>
          
          <el-tab-pane label="统计信息" name="statistics">
            <StatisticsPage />
          </el-tab-pane>
        </el-tabs>
      </el-main>
    </el-container>
  </div>
</template>

<script setup>
import { ref, reactive, provide } from 'vue'
import UploadPage from './views/UploadPage.vue'
import ProgressPage from './views/ProgressPage.vue'
import DetailPage from './views/DetailPage.vue'
import StatisticsPage from './views/StatisticsPage.vue'

const activeTab = ref('upload')

// 共享状态 - 跨页面数据传递
const sharedState = reactive({
  receiptIds: [],        // 当前批次的回单ID列表
  receiptList: [],       // 回单信息列表 { id, fileName, status }
  currentReceiptId: '',  // 当前查看的回单ID
})

provide('sharedState', sharedState)

// 上传页面点击"开始识别"后跳转到进度页
const handleStartRecognize = (receiptList) => {
  sharedState.receiptIds = receiptList.map(r => r.receiptId)
  sharedState.receiptList = receiptList
  activeTab.value = 'progress'
}

// 进度页面点击"查看详情"后跳转到详情页
const handleViewDetail = (receiptId) => {
  sharedState.currentReceiptId = receiptId
  activeTab.value = 'detail'
}

// 进度页面点击"查看统计"后跳转到统计页
const handleViewStatistics = () => {
  activeTab.value = 'statistics'
}

// 详情页面点击"返回"后跳转到进度页
const handleBackToProgress = () => {
  activeTab.value = 'progress'
}

// Tab 点击事件
const handleTabClick = (tab) => {
  // 如果没有数据，阻止跳转到进度页或详情页
  if (tab.paneName === 'progress' && sharedState.receiptIds.length === 0) {
    activeTab.value = 'upload'
  }
  if (tab.paneName === 'detail' && !sharedState.currentReceiptId) {
    activeTab.value = 'progress'
  }
}
</script>

<style scoped>
.app {
  min-height: 100vh;
  background-color: #f5f5f5;
}

.el-header {
  background: linear-gradient(135deg, #409eff 0%, #337ecc 100%);
  color: white;
  text-align: center;
  line-height: 30px;
  padding: 15px 0;
  height: auto !important;
}

.el-header h1 {
  margin: 0;
  font-size: 24px;
}

.el-header .subtitle {
  font-size: 14px;
  opacity: 0.9;
  display: block;
  margin-top: 5px;
}

.el-main {
  padding: 20px;
  max-width: 1400px;
  margin: 0 auto;
}

:deep(.el-tabs__header) {
  margin-bottom: 20px;
}

:deep(.el-tabs__item) {
  font-size: 16px;
}
</style>
