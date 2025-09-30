<template>
  <div class="schedule-log">
    <el-card>
      <template #header>
        <div class="card-header">
          <h3>调度日志</h3>
          <div class="header-actions">
            <el-button type="primary" @click="refreshData">刷新</el-button>
            <el-button @click="showStats">统计信息</el-button>
            <el-button type="danger" @click="showCleanupDialog">清理日志</el-button>
          </div>
        </div>
      </template>

      <!-- 搜索和筛选 -->
      <div class="search-section">
        <el-row :gutter="20">
          <el-col :span="6">
            <el-select v-model="searchForm.status" placeholder="选择状态" clearable>
              <el-option label="全部" value="" />
              <el-option label="成功" value="SUCCESS" />
              <el-option label="失败" value="FAILED" />
            </el-select>
          </el-col>
          <el-col :span="6">
            <el-input v-model="searchForm.taskName" placeholder="任务名称" clearable />
          </el-col>
          <el-col :span="6">
            <el-input v-model="searchForm.topic" placeholder="Kafka Topic" clearable />
          </el-col>
          <el-col :span="6">
            <el-button type="primary" @click="searchLogs">搜索</el-button>
            <el-button @click="resetSearch">重置</el-button>
          </el-col>
        </el-row>
      </div>

      <!-- 日志列表 -->
      <el-table :data="logList" v-loading="loading" style="width: 100%">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="taskName" label="任务名称" width="150" />
        <el-table-column prop="dbConfigName" label="数据库配置" width="120" />
        <el-table-column prop="kafkaConfigName" label="Kafka配置" width="120" />
        <el-table-column prop="kafkaTopic" label="Topic" width="150" />
        <el-table-column prop="pushTime" label="推送时间" width="180">
          <template #default="scope">
            {{ formatDateTime(scope.row.pushTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="messageCount" label="消息数量" width="100" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.status === 'SUCCESS' ? 'success' : 'danger'">
              {{ scope.row.status === 'SUCCESS' ? '成功' : '失败' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="250">
          <template #default="scope">
            <el-button size="small" @click="viewMessage(scope.row)">查看消息</el-button>
            <el-button size="small" type="primary" @click="viewMessageList(scope.row)">查看每一条</el-button>
            <el-button size="small" type="danger" @click="deleteLog(scope.row)" v-if="scope.row.status === 'FAILED'">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination">
        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.size"
          :page-sizes="[10, 20, 50, 100]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <!-- 消息详情对话框 -->
    <el-dialog v-model="messageDialogVisible" title="消息详情" width="800px">
      <div class="message-detail">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="任务名称">{{ currentLog.taskName }}</el-descriptions-item>
          <el-descriptions-item label="推送时间">{{ formatDateTime(currentLog.pushTime) }}</el-descriptions-item>
          <el-descriptions-item label="数据库配置">{{ currentLog.dbConfigName }}</el-descriptions-item>
          <el-descriptions-item label="Kafka配置">{{ currentLog.kafkaConfigName }}</el-descriptions-item>
          <el-descriptions-item label="Topic">{{ currentLog.kafkaTopic }}</el-descriptions-item>
          <el-descriptions-item label="消息数量">{{ currentLog.messageCount }}</el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="currentLog.status === 'SUCCESS' ? 'success' : 'danger'">
              {{ currentLog.status === 'SUCCESS' ? '成功' : '失败' }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="错误信息" v-if="currentLog.errorMessage">
            {{ currentLog.errorMessage }}
          </el-descriptions-item>
        </el-descriptions>
        
        <div class="message-sample" v-if="currentLog.messageSample">
          <h4>消息样本：</h4>
          <el-input
            v-model="currentLog.messageSample"
            type="textarea"
            :rows="10"
            readonly
            placeholder="无消息样本"
          />
        </div>
      </div>
    </el-dialog>

    <!-- 消息列表对话框 -->
    <el-dialog v-model="messageListDialogVisible" title="消息列表" width="1000px">
      <div class="message-list-detail">
        <div class="list-header">
          <el-descriptions :column="3" border>
            <el-descriptions-item label="任务名称">{{ currentLog.taskName }}</el-descriptions-item>
            <el-descriptions-item label="推送时间">{{ formatDateTime(currentLog.pushTime) }}</el-descriptions-item>
            <el-descriptions-item label="消息总数">{{ messageList.length }}</el-descriptions-item>
            <el-descriptions-item label="Topic">{{ currentLog.kafkaTopic }}</el-descriptions-item>
            <el-descriptions-item label="状态">
              <el-tag :type="currentLog.status === 'SUCCESS' ? 'success' : 'danger'">
                {{ currentLog.status === 'SUCCESS' ? '成功' : '失败' }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="错误信息" v-if="currentLog.errorMessage">
              {{ currentLog.errorMessage }}
            </el-descriptions-item>
          </el-descriptions>
        </div>

        <div class="message-list-content" v-loading="messageListLoading">
          <div class="list-actions">
            <el-button @click="copyAllMessages" :disabled="messageList.length === 0">复制全部</el-button>
            <el-button @click="exportMessages" :disabled="messageList.length === 0">导出JSON</el-button>
            <el-input
              v-model="messageSearchText"
              placeholder="搜索消息内容"
              style="width: 200px; margin-left: 10px;"
              clearable
            >
              <template #prefix>
                <el-icon><Search /></el-icon>
              </template>
            </el-input>
          </div>

          <div class="message-items">
            <div 
              v-for="(message, index) in filteredMessageList" 
              :key="index" 
              class="message-item"
            >
              <div class="message-header">
                <span class="message-index">消息 #{{ message.messageIndex }}</span>
                <div class="message-actions">
                  <el-button size="small" @click="copyMessage(message.messageContent)">复制</el-button>
                  <el-button size="small" @click="formatMessage(index)">格式化</el-button>
                </div>
              </div>
              <div class="message-content">
                <el-input
                  v-model="message.messageContent"
                  type="textarea"
                  :rows="getMessageRows(message.messageContent)"
                  readonly
                  class="message-textarea"
                />
              </div>
            </div>
          </div>

          <div v-if="filteredMessageList.length === 0 && messageList.length > 0" class="no-results">
            <el-empty description="没有找到匹配的消息" />
          </div>
        </div>
      </div>
    </el-dialog>

    <!-- 统计信息对话框 -->
    <el-dialog v-model="statsDialogVisible" title="统计信息" width="600px">
      <div class="stats-content" v-if="stats">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-card class="stats-card">
              <div class="stats-item">
                <div class="stats-value">{{ stats.totalRecords }}</div>
                <div class="stats-label">总记录数</div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="12">
            <el-card class="stats-card">
              <div class="stats-item">
                <div class="stats-value success">{{ stats.successCount }}</div>
                <div class="stats-label">成功次数</div>
              </div>
            </el-card>
          </el-col>
        </el-row>
        <el-row :gutter="20" style="margin-top: 20px;">
          <el-col :span="12">
            <el-card class="stats-card">
              <div class="stats-item">
                <div class="stats-value danger">{{ stats.failureCount }}</div>
                <div class="stats-label">失败次数</div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="12">
            <el-card class="stats-card">
              <div class="stats-item">
                <div class="stats-value">{{ calculateSuccessRate() }}%</div>
                <div class="stats-label">成功率</div>
              </div>
            </el-card>
          </el-col>
        </el-row>
        <div class="stats-time" v-if="stats.latestPushTime">
          <p><strong>最新推送时间：</strong>{{ formatDateTime(stats.latestPushTime) }}</p>
          <p><strong>最早推送时间：</strong>{{ formatDateTime(stats.earliestPushTime) }}</p>
        </div>
      </div>
    </el-dialog>

    <!-- 清理日志对话框 -->
    <el-dialog v-model="cleanupDialogVisible" title="清理日志" width="500px">
      <el-form :model="cleanupForm" label-width="120px">
        <el-form-item label="清理方式">
          <el-radio-group v-model="cleanupForm.type">
            <el-radio label="count">按记录数量</el-radio>
            <el-radio label="time">按时间</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="最大记录数" v-if="cleanupForm.type === 'count'">
          <el-input-number v-model="cleanupForm.maxRecords" :min="1000" :max="50000" />
        </el-form-item>
        <el-form-item label="删除时间之前" v-if="cleanupForm.type === 'time'">
          <el-date-picker
            v-model="cleanupForm.beforeTime"
            type="datetime"
            placeholder="选择时间"
            format="YYYY-MM-DD HH:mm:ss"
            value-format="YYYY-MM-DDTHH:mm:ss"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="cleanupDialogVisible = false">取消</el-button>
          <el-button type="danger" @click="confirmCleanup">确认清理</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, reactive, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search } from '@element-plus/icons-vue'
import api from '../../api/index'

interface KafkaPushLog {
  id: number
  taskId: number
  taskName: string
  dbConfigId: number
  dbConfigName: string
  kafkaConfigId: number
  kafkaConfigName: string
  kafkaTopic: string
  pushTime: string
  messageCount: number
  messageSample: string
  status: string
  errorMessage: string
  createTime: string
}

interface Stats {
  totalRecords: number
  successCount: number
  failureCount: number
  latestPushTime: string
  earliestPushTime: string
}

interface KafkaPushMessage {
  id: number
  logId: number
  messageIndex: number
  messageContent: string
  createTime: string
}

const logList = ref<KafkaPushLog[]>([])
const loading = ref(false)
const messageDialogVisible = ref(false)
const messageListDialogVisible = ref(false)
const statsDialogVisible = ref(false)
const cleanupDialogVisible = ref(false)
const currentLog = ref<KafkaPushLog>({} as KafkaPushLog)
const stats = ref<Stats | null>(null)
const messageList = ref<KafkaPushMessage[]>([])
const messageListLoading = ref(false)
const messageSearchText = ref('')

const searchForm = reactive({
  status: '',
  taskName: '',
  topic: ''
})

const pagination = reactive({
  page: 1,
  size: 20,
  total: 0
})

const cleanupForm = reactive({
  type: 'count',
  maxRecords: 10000,
  beforeTime: ''
})

// 计算属性：过滤后的消息列表
const filteredMessageList = computed(() => {
  if (!messageSearchText.value) {
    return messageList.value
  }
  return messageList.value.filter(message => 
    message.messageContent.toLowerCase().includes(messageSearchText.value.toLowerCase())
  )
})

const loadLogs = async () => {
  try {
    loading.value = true
    const response = await api.get('/api/kafka-logs', {
      params: {
        page: pagination.page - 1,
        size: pagination.size,
        ...searchForm
      }
    })
    
    if (response.content) {
      logList.value = response.content
      pagination.total = response.totalElements
    } else {
      logList.value = response
    }
  } catch (error) {
    ElMessage.error('加载日志失败')
    console.error('加载日志失败:', error)
  } finally {
    loading.value = false
  }
}

const searchLogs = () => {
  pagination.page = 1
  loadLogs()
}

const resetSearch = () => {
  searchForm.status = ''
  searchForm.taskName = ''
  searchForm.topic = ''
  pagination.page = 1
  loadLogs()
}

const refreshData = () => {
  loadLogs()
}

const handleSizeChange = (size: number) => {
  pagination.size = size
  pagination.page = 1
  loadLogs()
}

const handleCurrentChange = (page: number) => {
  pagination.page = page
  loadLogs()
}

const viewMessage = (log: KafkaPushLog) => {
  currentLog.value = log
  messageDialogVisible.value = true
}

const viewMessageList = async (log: KafkaPushLog) => {
  currentLog.value = log
  messageListDialogVisible.value = true
  await loadMessageList(log.id)
}

const loadMessageList = async (logId: number) => {
  try {
    messageListLoading.value = true
    const response = await api.get(`/api/kafka-logs/${logId}/messages`)
    messageList.value = response
  } catch (error) {
    ElMessage.error('加载消息列表失败')
    console.error('加载消息列表失败:', error)
  } finally {
    messageListLoading.value = false
  }
}

const deleteLog = async (log: KafkaPushLog) => {
  try {
    await ElMessageBox.confirm('确定要删除这条日志记录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await api.delete(`/api/kafka-logs/${log.id}`)
    ElMessage.success('删除成功')
    loadLogs()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

const showStats = async () => {
  try {
    const response = await api.get('/api/kafka-logs/stats')
    stats.value = response
    statsDialogVisible.value = true
  } catch (error) {
    ElMessage.error('获取统计信息失败')
  }
}

const calculateSuccessRate = () => {
  if (!stats.value || stats.value.totalRecords === 0) return 0
  return ((stats.value.successCount / stats.value.totalRecords) * 100).toFixed(2)
}

const showCleanupDialog = () => {
  cleanupDialogVisible.value = true
}

const confirmCleanup = async () => {
  try {
    if (cleanupForm.type === 'count') {
      await api.post('/api/kafka-logs/cleanup', null, {
        params: { maxRecords: cleanupForm.maxRecords }
      })
      ElMessage.success('按记录数量清理完成')
    } else {
      await api.delete('/api/kafka-logs/before', {
        params: { beforeTime: cleanupForm.beforeTime }
      })
      ElMessage.success('按时间清理完成')
    }
    
    cleanupDialogVisible.value = false
    loadLogs()
  } catch (error) {
    ElMessage.error('清理失败')
  }
}

const formatDateTime = (dateTime: string) => {
  if (!dateTime) return ''
  return new Date(dateTime).toLocaleString('zh-CN')
}

const copyMessage = async (content: string) => {
  try {
    await navigator.clipboard.writeText(content)
    ElMessage.success('消息已复制到剪贴板')
  } catch (error) {
    ElMessage.error('复制失败')
  }
}

const copyAllMessages = async () => {
  try {
    const allContent = messageList.value.map(msg => `消息 #${msg.messageIndex}:\n${msg.messageContent}`).join('\n\n')
    await navigator.clipboard.writeText(allContent)
    ElMessage.success('所有消息已复制到剪贴板')
  } catch (error) {
    ElMessage.error('复制失败')
  }
}

const exportMessages = () => {
  try {
    const exportData = {
      logInfo: {
        taskName: currentLog.value.taskName,
        pushTime: currentLog.value.pushTime,
        kafkaTopic: currentLog.value.kafkaTopic,
        messageCount: messageList.value.length
      },
      messages: messageList.value.map(msg => ({
        index: msg.messageIndex,
        content: msg.messageContent,
        createTime: msg.createTime
      }))
    }
    
    const blob = new Blob([JSON.stringify(exportData, null, 2)], { type: 'application/json' })
    const url = URL.createObjectURL(blob)
    const a = document.createElement('a')
    a.href = url
    a.download = `kafka-messages-${currentLog.value.taskName}-${new Date().getTime()}.json`
    document.body.appendChild(a)
    a.click()
    document.body.removeChild(a)
    URL.revokeObjectURL(url)
    
    ElMessage.success('消息已导出')
  } catch (error) {
    ElMessage.error('导出失败')
  }
}

const formatMessage = (index: number) => {
  try {
    const message = filteredMessageList.value[index]
    const parsed = JSON.parse(message.messageContent)
    message.messageContent = JSON.stringify(parsed, null, 2)
    ElMessage.success('消息已格式化')
  } catch (error) {
    ElMessage.warning('消息不是有效的JSON格式')
  }
}

const getMessageRows = (content: string) => {
  if (!content) return 3
  const lines = content.split('\n').length
  return Math.min(Math.max(lines, 3), 10)
}

onMounted(() => {
  loadLogs()
})
</script>

<style scoped>
.schedule-log {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-actions {
  display: flex;
  gap: 10px;
}

.search-section {
  margin-bottom: 20px;
  padding: 20px;
  background-color: #f5f7fa;
  border-radius: 4px;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: center;
}

.message-detail {
  max-height: 600px;
  overflow-y: auto;
}

.message-sample {
  margin-top: 20px;
}

.message-sample h4 {
  margin-bottom: 10px;
  color: #606266;
}

.stats-content {
  text-align: center;
}

.stats-card {
  text-align: center;
}

.stats-item {
  padding: 20px;
}

.stats-value {
  font-size: 32px;
  font-weight: bold;
  color: #409eff;
  margin-bottom: 10px;
}

.stats-value.success {
  color: #67c23a;
}

.stats-value.danger {
  color: #f56c6c;
}

.stats-label {
  font-size: 14px;
  color: #909399;
}

.stats-time {
  margin-top: 30px;
  text-align: left;
  padding: 20px;
  background-color: #f5f7fa;
  border-radius: 4px;
}

.stats-time p {
  margin: 10px 0;
  color: #606266;
}

/* 消息列表样式 */
.message-list-detail {
  max-height: 80vh;
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

.list-header {
  margin-bottom: 20px;
}

.message-list-content {
  flex: 1;
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

.list-actions {
  display: flex;
  align-items: center;
  margin-bottom: 15px;
  padding: 10px;
  background-color: #f5f7fa;
  border-radius: 4px;
}

.message-items {
  flex: 1;
  overflow-y: auto;
  max-height: 60vh;
}

.message-item {
  margin-bottom: 15px;
  border: 1px solid #e4e7ed;
  border-radius: 6px;
  overflow: hidden;
}

.message-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 15px;
  background-color: #f8f9fa;
  border-bottom: 1px solid #e4e7ed;
}

.message-index {
  font-weight: 600;
  color: #409eff;
}

.message-actions {
  display: flex;
  gap: 8px;
}

.message-content {
  padding: 15px;
}

.message-textarea {
  font-family: 'Courier New', monospace;
  font-size: 13px;
}

.no-results {
  text-align: center;
  padding: 40px;
  color: #909399;
}
</style>
