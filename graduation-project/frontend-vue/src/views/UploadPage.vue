<template>
  <div class="upload-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>回单上传与识别</span>
          <span class="header-tip">支持上传多张银行回单图片进行批量识别</span>
        </div>
      </template>
      
      <!-- 上传区域 -->
      <el-upload
        ref="uploadRef"
        v-model:file-list="fileList"
        :auto-upload="false"
        :on-change="handleFileChange"
        :on-remove="handleFileRemove"
        :before-upload="beforeUpload"
        accept=".jpg,.jpeg,.png"
        multiple
        drag
        list-type="picture"
      >
        <el-icon class="el-icon--upload"><upload-filled /></el-icon>
        <div class="el-upload__text">
          将银行回单图片拖到此处，或<em>点击选择</em>
        </div>
        <template #tip>
          <div class="el-upload__tip">
            支持 JPG、PNG 格式，可同时选择多张图片
          </div>
        </template>
      </el-upload>
      
      <!-- 已选文件列表统计 -->
      <div v-if="fileList.length > 0" class="file-summary">
        <el-tag type="info">已选择 {{ fileList.length }} 张图片</el-tag>
      </div>
      
      <!-- 操作按钮 -->
      <div class="action-buttons">
        <el-button 
          type="primary" 
          size="large"
          :loading="uploading"
          :disabled="fileList.length === 0"
          @click="handleStartRecognize"
        >
          <el-icon><video-play /></el-icon>
          开始识别
        </el-button>
        <el-button 
          size="large"
          :disabled="fileList.length === 0"
          @click="handleClearFiles"
        >
          <el-icon><delete /></el-icon>
          清空列表
        </el-button>
      </div>
      
      <!-- 性能提示 -->
      <el-alert 
        v-if="fileList.length > 0" 
        type="info" 
        :closable="false"
        class="performance-tip"
      >
        <template #title>
          ⏱️ 处理时间说明
        </template>
        当前使用CPU模式，每张图片预计需要30-60秒。使用GPU加速可提升至5秒/张。
        上传后请耐心等待，系统将自动更新进度。
      </el-alert>
    </el-card>
    
    <!-- 使用说明 -->
    <el-card class="info-card">
      <template #header>
        <span>识别流程说明</span>
      </template>
      <el-steps :active="0" align-center>
        <el-step title="上传图片" description="选择银行回单图片" />
        <el-step title="OCR识别" description="PaddleOCR 文字提取（约3秒）" />
        <el-step title="LLM抽取" description="Qwen-1.8B 字段抽取（CPU模式较慢）" />
        <el-step title="字段校验" description="规则校验与结果判定" />
      </el-steps>
    </el-card>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { UploadFilled, VideoPlay, Delete } from '@element-plus/icons-vue'
import { receiptApi } from '../api/receipt'

const emit = defineEmits(['start-recognize'])

const uploadRef = ref(null)
const fileList = ref([])
const uploading = ref(false)

// 文件变更处理
const handleFileChange = (uploadFile, uploadFiles) => {
  // 验证文件类型
  const allowedTypes = ['image/jpeg', 'image/png', 'image/jpg']
  if (!allowedTypes.includes(uploadFile.raw.type)) {
    ElMessage.warning('只支持 JPG、PNG 格式的图片')
    // 移除不合格的文件
    const index = uploadFiles.findIndex(f => f.uid === uploadFile.uid)
    if (index > -1) {
      uploadFiles.splice(index, 1)
    }
    return
  }
  
  // 验证文件大小 (10MB)
  if (uploadFile.raw.size > 10 * 1024 * 1024) {
    ElMessage.warning('图片大小不能超过 10MB')
    const index = uploadFiles.findIndex(f => f.uid === uploadFile.uid)
    if (index > -1) {
      uploadFiles.splice(index, 1)
    }
    return
  }
}

// 文件移除处理
const handleFileRemove = (uploadFile, uploadFiles) => {
  // 文件列表会自动更新
}

// 上传前校验
const beforeUpload = (file) => {
  const allowedTypes = ['image/jpeg', 'image/png', 'image/jpg']
  const isAllowedType = allowedTypes.includes(file.type)
  const isLt10M = file.size / 1024 / 1024 < 10

  if (!isAllowedType) {
    ElMessage.error('只支持 JPG、PNG 格式的图片!')
  }
  if (!isLt10M) {
    ElMessage.error('图片大小不能超过 10MB!')
  }
  return isAllowedType && isLt10M
}

// 开始识别
const handleStartRecognize = async () => {
  if (fileList.value.length === 0) {
    ElMessage.warning('请先选择要识别的图片')
    return
  }

  uploading.value = true
  const uploadResults = []

  try {
    // 批量上传所有文件
    for (const file of fileList.value) {
      try {
        const response = await receiptApi.uploadReceipt(file.raw, false)
        uploadResults.push({
          receiptId: response.receiptId,
          fileName: file.name,
          status: response.status || 'PENDING',
          uploadTime: response.uploadTime
        })
      } catch (error) {
        ElMessage.error(`文件 ${file.name} 上传失败: ${error.message || '未知错误'}`)
      }
    }

    if (uploadResults.length > 0) {
      ElMessage.success(`成功上传 ${uploadResults.length} 张图片，开始识别...`)
      // 触发事件，跳转到进度页面
      emit('start-recognize', uploadResults)
      // 清空文件列表
      fileList.value = []
    } else {
      ElMessage.error('所有文件上传失败，请重试')
    }
  } catch (error) {
    ElMessage.error('上传过程出错: ' + (error.message || '未知错误'))
  } finally {
    uploading.value = false
  }
}

// 清空文件列表
const handleClearFiles = () => {
  fileList.value = []
  ElMessage.info('已清空文件列表')
}
</script>

<style scoped>
.upload-page {
  max-width: 900px;
  margin: 0 auto;
}

.card-header {
  display: flex;
  flex-direction: column;
  gap: 5px;
}

.card-header span:first-child {
  font-size: 18px;
  font-weight: bold;
}

.header-tip {
  font-size: 13px;
  color: #909399;
}

.file-summary {
  margin: 20px 0;
  text-align: center;
}

.action-buttons {
  display: flex;
  justify-content: center;
  gap: 20px;
  margin-top: 30px;
  padding-top: 20px;
  border-top: 1px solid #ebeef5;
}

.info-card {
  margin-top: 20px;
}

.performance-tip {
  margin-top: 15px;
}

:deep(.el-upload-dragger) {
  padding: 40px 20px;
}

:deep(.el-upload-list--picture .el-upload-list__item) {
  padding: 10px;
}
</style>
