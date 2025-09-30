<template>
  <div class="kafka-config">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>Kafka配置</span>
          <el-button type="primary" @click="handleAdd">新增配置</el-button>
        </div>
      </template>
      
      <el-table :data="configList" style="width: 100%">
        <el-table-column prop="name" label="配置名称" />
        <el-table-column prop="bootstrapServers" label="Bootstrap Servers" />
        <el-table-column prop="securityProtocol" label="安全协议" />
        <el-table-column label="操作" width="500">
          <template #default="scope">
            <el-button type="primary" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button type="success" @click="handleConnect(scope.row)">连接</el-button>
            <el-button type="warning" @click="handleShowTopics(scope.row)">查看Topic</el-button>
            <el-button type="danger" @click="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog
      v-model="dialogVisible"
      :title="formData.id ? '编辑配置' : '新增配置'"
      width="500px"
    >
      <el-form :model="formData" label-width="140px">
        <el-form-item label="配置名称">
          <el-input v-model="formData.name" />
        </el-form-item>
        <el-form-item label="Bootstrap Servers">
          <el-input v-model="formData.bootstrapServers" placeholder="localhost:9092" />
        </el-form-item>
        <el-form-item label="安全协议">
          <el-select v-model="formData.securityProtocol" placeholder="选择安全协议" clearable>
            <el-option label="PLAINTEXT" value="PLAINTEXT" />
            <el-option label="SSL" value="SSL" />
            <el-option label="SASL_PLAINTEXT" value="SASL_PLAINTEXT" />
            <el-option label="SASL_SSL" value="SASL_SSL" />
          </el-select>
        </el-form-item>
        <el-form-item label="SASL机制" v-if="formData.securityProtocol && formData.securityProtocol.startsWith('SASL')">
          <el-select v-model="formData.saslMechanism" placeholder="选择SASL机制" clearable>
            <el-option label="PLAIN" value="PLAIN" />
            <el-option label="SCRAM-SHA-256" value="SCRAM-SHA-256" />
            <el-option label="SCRAM-SHA-512" value="SCRAM-SHA-512" />
          </el-select>
        </el-form-item>
        <el-form-item label="SASL JAAS配置" v-if="formData.securityProtocol && formData.securityProtocol.startsWith('SASL')">
          <el-input 
            v-model="formData.saslJaasConfig" 
            type="textarea" 
            rows="3"
            placeholder='org.apache.kafka.common.security.plain.PlainLoginModule required username="user" password="password";'
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSave">确定</el-button>
        </span>
      </template>
    </el-dialog>

    <el-dialog
      v-model="topicsDialogVisible"
      title="Kafka Topic列表"
      width="600px"
    >
      <div v-if="topicsList.length > 0">
        <el-table :data="topicsList" style="width: 100%">
          <el-table-column prop="topicName" label="Topic名称" />
          <el-table-column label="操作" width="200">
            <template #default="scope">
              <el-button type="primary" size="small" @click="handleViewMessages(scope.row)">
                查看消息
              </el-button>
              <el-button type="success" size="small" @click="handleSendMessage(scope.row)">
                发送消息
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
      <div v-else>
        <el-empty description="暂无Topic" />
      </div>
    </el-dialog>

    <el-dialog
      v-model="messagesDialogVisible"
      :title="`Topic: ${currentTopic} - 消息列表`"
      width="800px"
    >
      <div class="message-actions">
        <el-button type="primary" @click="refreshMessages">刷新消息</el-button>
        <el-input-number v-model="messageCount" :min="1" :max="100" label="消息数量"></el-input-number>
      </div>
      
      <div v-if="messagesList.length > 0">
        <el-table :data="messagesList" style="width: 100%">
          <el-table-column prop="partition" label="分区" width="80" />
          <el-table-column prop="offset" label="偏移量" width="100" />
          <el-table-column prop="key" label="Key" width="150" />
          <el-table-column prop="timestamp" label="时间戳" width="180">
            <template #default="scope">
              {{ new Date(scope.row.timestamp).toLocaleString() }}
            </template>
          </el-table-column>
          <el-table-column prop="value" label="消息内容">
            <template #default="scope">
              <div class="message-content">{{ scope.row.value }}</div>
            </template>
          </el-table-column>
        </el-table>
      </div>
      <div v-else>
        <el-empty description="暂无消息" />
      </div>
    </el-dialog>

    <el-dialog
      v-model="sendMessageDialogVisible"
      :title="`向Topic: ${currentTopic} 发送消息`"
      width="600px"
    >
      <el-form :model="messageForm">
        <el-form-item label="Key" label-width="80px">
          <el-input v-model="messageForm.key" placeholder="可选" />
        </el-form-item>
        <el-form-item label="消息内容" label-width="80px">
          <el-input 
            v-model="messageForm.value" 
            type="textarea" 
            rows="5"
            placeholder="请输入消息内容"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="sendMessageDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="confirmSendMessage">发送</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, reactive } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import api from '../../api/index'

interface KafkaConfig {
  id?: number
  name: string
  bootstrapServers: string
  securityProtocol?: string
  saslMechanism?: string
  saslJaasConfig?: string
}

interface TopicInfo {
  topicName: string
  configId: number
  configName: string
}

const configList = ref<KafkaConfig[]>([])
const dialogVisible = ref(false)
const topicsDialogVisible = ref(false)
const messagesDialogVisible = ref(false)
const sendMessageDialogVisible = ref(false)
const topicsList = ref<TopicInfo[]>([])
const messagesList = ref<any[]>([])
const currentConfig = ref<KafkaConfig | null>(null)
const currentTopic = ref('')
const messageCount = ref(10)

const formData = ref<KafkaConfig>({
  name: '',
  bootstrapServers: '',
  securityProtocol: '',
  saslMechanism: '',
  saslJaasConfig: ''
})

const messageForm = reactive({
  key: '',
  value: ''
})

const loadData = async () => {
  try {
    const response = await api.get('/api/kafka/config')
    configList.value = response
  } catch (error) {
    ElMessage.error('加载数据失败')
  }
}

const handleAdd = () => {
  formData.value = {
    name: '',
    bootstrapServers: '',
    securityProtocol: '',
    saslMechanism: '',
    saslJaasConfig: ''
  }
  dialogVisible.value = true
}

const handleEdit = (row: KafkaConfig) => {
  formData.value = { ...row }
  dialogVisible.value = true
}

const handleSave = async () => {
  try {
    if (formData.value.id) {
      await api.put(`/api/kafka/config/${formData.value.id}`, formData.value)
    } else {
      await api.post('/api/kafka/config', formData.value)
    }
    ElMessage.success('保存成功')
    dialogVisible.value = false
    loadData()
  } catch (error) {
    ElMessage.error('保存失败')
    console.error('保存失败:', error)
  }
}

const handleDelete = async (row: KafkaConfig) => {
  try {
    await ElMessageBox.confirm('确定要删除该配置吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await api.delete(`/api/kafka/config/${row.id}`)
    ElMessage.success('删除成功')
    loadData()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

const handleConnect = async (row: KafkaConfig) => {
  try {
    const response = await api.get(`/api/kafka/connect/${row.id}`)
    if (response === true) {
      ElMessage.success('连接成功')
    } else {
      ElMessage.error('连接失败')
    }
  } catch (error) {
    ElMessage.error('连接失败')
    console.error('连接失败:', error)
  }
}

const handleShowTopics = async (row: KafkaConfig) => {
  try {
    currentConfig.value = row
    const response = await api.get(`/api/kafka/topics/${row.id}`)
    topicsList.value = response.map((topicName: string) => ({
      topicName,
      configId: row.id as number,
      configName: row.name
    }))
    topicsDialogVisible.value = true
  } catch (error) {
    ElMessage.error('获取Topic列表失败')
    console.error('获取Topic列表失败:', error)
  }
}

const handleViewMessages = async (topic: TopicInfo) => {
  currentTopic.value = topic.topicName
  topicsDialogVisible.value = false
  messagesDialogVisible.value = true
  await refreshMessages()
}

const refreshMessages = async () => {
  try {
    if (!currentConfig.value || !currentTopic.value) return
    
    const response = await api.get(`/api/kafka/messages/${currentConfig.value.id}/${currentTopic.value}`, {
      params: { count: messageCount.value }
    })
    messagesList.value = response
  } catch (error) {
    ElMessage.error('获取消息失败')
    console.error('获取消息失败:', error)
  }
}

const handleSendMessage = (topic: TopicInfo) => {
  currentTopic.value = topic.topicName
  messageForm.key = ''
  messageForm.value = ''
  topicsDialogVisible.value = false
  sendMessageDialogVisible.value = true
}

const confirmSendMessage = async () => {
  try {
    if (!currentConfig.value || !currentTopic.value) return
    
    await api.post(
      `/api/kafka/messages/${currentConfig.value.id}/${currentTopic.value}?key=${messageForm.key || ''}`, 
      messageForm.value
    )
    ElMessage.success('发送成功')
    sendMessageDialogVisible.value = false
  } catch (error) {
    ElMessage.error('发送失败')
    console.error('发送失败:', error)
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.kafka-config {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}

.message-actions {
  display: flex;
  justify-content: space-between;
  margin-bottom: 15px;
}

.message-content {
  white-space: pre-wrap;
  word-break: break-all;
  max-height: 100px;
  overflow-y: auto;
}
</style> 