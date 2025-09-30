<template>
  <div class="scheduled-task">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>定时任务</span>
          <el-button type="primary" @click="handleAdd">新增任务</el-button>
        </div>
      </template>
      
      <el-table :data="taskList" style="width: 100%">
        <el-table-column prop="name" label="任务名称" />
        <el-table-column prop="cronExpression" label="Cron表达式" />
        <el-table-column label="状态" width="80">
          <template #default="scope">
            <el-tag :type="scope.row.enabled ? 'success' : 'info'">
              {{ scope.row.enabled ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="上次执行" width="180">
          <template #default="scope">
            {{ scope.row.lastExecution ? new Date(scope.row.lastExecution).toLocaleString() : '未执行' }}
          </template>
        </el-table-column>
        <el-table-column label="下次执行" width="180">
          <template #default="scope">
            {{ scope.row.nextExecution ? new Date(scope.row.nextExecution).toLocaleString() : '未调度' }}
          </template>
        </el-table-column>
        <el-table-column label="增量采集" width="200">
          <template #default="scope">
            <div v-if="scope.row.enableIncremental">
              <div class="incremental-info">
                <el-tag type="success" size="small">增量模式</el-tag>
              </div>
              <div class="incremental-details">
                <div class="field-info">
                  <span class="field-label">字段:</span>
                  <span class="field-value">{{ scope.row.incrementalField }}</span>
                </div>
                <div class="max-value-info" v-if="scope.row.lastIncrementalValue">
                  <span class="max-label">最大值:</span>
                  <span class="max-value">{{ scope.row.lastIncrementalValue }}</span>
                </div>
              </div>
            </div>
            <div v-else>
              <el-tag type="info" size="small">全量模式</el-tag>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="300">
          <template #default="scope">
            <el-button type="primary" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button 
              :type="scope.row.enabled ? 'warning' : 'success'" 
              @click="handleToggleStatus(scope.row)"
            >
              {{ scope.row.enabled ? '禁用' : '启用' }}
            </el-button>
            <el-button type="info" @click="handleExecuteNow(scope.row)">立即执行</el-button>
            <el-button type="danger" @click="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog
      v-model="dialogVisible"
      :title="formData.id ? '编辑任务' : '新增任务'"
      width="700px"
    >
      <el-form :model="formData" label-width="120px">
        <el-form-item label="任务名称">
          <el-input v-model="formData.name" />
        </el-form-item>
        
        <el-form-item label="数据库配置">
          <el-select v-model="formData.dbConfigId" placeholder="选择数据库配置" @change="handleDbConfigChange">
            <el-option 
              v-for="item in dbConfigList" 
              :key="item.id" 
              :label="item.name" 
              :value="item.id" 
            />
          </el-select>
        </el-form-item>
        
        <el-form-item label="SQL查询">
          <el-input 
            v-model="formData.sqlQuery" 
            type="textarea" 
            rows="5"
            placeholder="SELECT * FROM table_name WHERE condition"
          />
        </el-form-item>
        
        <el-form-item>
          <el-button type="primary" @click="previewSqlResult" :disabled="!formData.dbConfigId || !formData.sqlQuery">预览结果</el-button>
        </el-form-item>
        
        <el-form-item label="Kafka配置">
          <el-select v-model="formData.kafkaConfigId" placeholder="选择Kafka配置" @change="handleKafkaConfigChange">
            <el-option 
              v-for="item in kafkaConfigList" 
              :key="item.id" 
              :label="item.name" 
              :value="item.id" 
            />
          </el-select>
        </el-form-item>
        
        <el-form-item label="Kafka Topic">
          <el-select v-model="formData.kafkaTopic" placeholder="选择Topic">
            <el-option 
              v-for="topic in topicsList" 
              :key="topic" 
              :label="topic" 
              :value="topic" 
            />
          </el-select>
        </el-form-item>
        
        <el-form-item label="Cron表达式">
          <el-input v-model="formData.cronExpression" placeholder="0 0/5 * * * ?" />
          <div class="cron-helper">
            <p>常用Cron表达式:</p>
            <el-button size="small" @click="() => formData.cronExpression = '0 0 * * * ?'">每小时</el-button>
            <el-button size="small" @click="() => formData.cronExpression = '0 0 0 * * ?'">每天零点</el-button>
            <el-button size="small" @click="() => formData.cronExpression = '0 0 0 ? * MON'">每周一零点</el-button>
            <el-button size="small" @click="() => formData.cronExpression = '0 0 0 1 * ?'">每月1号零点</el-button>
          </div>
        </el-form-item>
        
        <el-form-item label="JSON格式转换">
          <el-switch v-model="formData.enableJsonTransform" />
          <span class="form-help-text">启用后将使用自定义JSON格式发送数据到Kafka</span>
        </el-form-item>
        
        <el-form-item v-if="formData.enableJsonTransform" label="JSON模板">
          <el-input 
            v-model="formData.jsonTransformTemplate" 
            type="textarea" 
            rows="8"
            placeholder="请输入JSON转换模板，支持 ${字段名} 变量替换和 ${timestamp()} 等函数调用"
          />
          <div class="template-helper">
            <el-button size="small" @click="loadTemplateExample">加载示例模板</el-button>
            <el-button size="small" @click="validateTemplate">验证模板</el-button>
            <el-button size="small" @click="previewTransform">预览转换</el-button>
          </div>
        </el-form-item>
        
        <el-form-item label="增量采集">
          <el-switch v-model="formData.enableIncremental" />
          <span class="form-help-text">启用后只采集新增或更新的数据，避免重复采集</span>
        </el-form-item>
        
        <el-form-item v-if="formData.enableIncremental" label="增量字段">
          <el-input 
            v-model="formData.incrementalField" 
            placeholder="请输入用于增量采集的字段名，如：id, create_time, update_time"
          />
          <div class="form-help-text">用于判断数据是否为新数据的字段</div>
        </el-form-item>
        
        <el-form-item v-if="formData.enableIncremental" label="增量类型">
          <el-select v-model="formData.incrementalType" placeholder="选择增量类型">
            <el-option label="时间戳字段" value="TIMESTAMP" />
            <el-option label="自增ID字段" value="AUTO_INCREMENT" />
            <el-option label="自定义字段" value="CUSTOM" />
          </el-select>
          <div class="form-help-text">
            <div>• 时间戳字段：适用于 create_time, update_time 等时间字段</div>
            <div>• 自增ID字段：适用于 id 等自增主键字段</div>
            <div>• 自定义字段：适用于其他可比较的字段</div>
          </div>
        </el-form-item>
        
        <el-form-item v-if="formData.enableIncremental && formData.lastIncrementalValue" label="上次采集值">
          <el-input 
            v-model="formData.lastIncrementalValue" 
            readonly
            placeholder="系统自动维护，显示上次采集的最大值"
          />
          <div class="form-help-text">系统自动记录上次采集的最大值，用于下次增量查询</div>
        </el-form-item>
        
        <el-form-item label="是否启用">
          <el-switch v-model="formData.enabled" />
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
      v-model="previewDialogVisible"
      title="SQL查询结果预览"
      width="800px"
    >
      <div v-if="previewData.length > 0">
        <el-table :data="previewData" style="width: 100%" height="400px">
          <el-table-column 
            v-for="(value, key) in previewData[0]" 
            :key="key" 
            :prop="key" 
            :label="key" 
          />
        </el-table>
      </div>
      <div v-else>
        <el-empty description="暂无数据" />
      </div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, reactive } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import api from '../../api/index'

interface ScheduledTask {
  id?: number
  name: string
  dbConfigId: number
  kafkaConfigId: number
  kafkaTopic: string
  sqlQuery: string
  cronExpression: string
  enabled: boolean
  lastExecution?: string
  nextExecution?: string
  enableJsonTransform: boolean
  jsonTransformTemplate: string
  enableIncremental: boolean
  incrementalField: string
  incrementalType: string
  lastIncrementalValue: string
}

interface DatabaseConfig {
  id: number
  name: string
}

interface KafkaConfig {
  id: number
  name: string
}

const taskList = ref<ScheduledTask[]>([])
const dbConfigList = ref<DatabaseConfig[]>([])
const kafkaConfigList = ref<KafkaConfig[]>([])
const topicsList = ref<string[]>([])
const dialogVisible = ref(false)
const previewDialogVisible = ref(false)
const previewData = ref<any[]>([])

const formData = ref<ScheduledTask>({
  name: '',
  dbConfigId: 0,
  kafkaConfigId: 0,
  kafkaTopic: '',
  sqlQuery: '',
  cronExpression: '0 0 * * * ?',
  enabled: false,
  enableJsonTransform: false,
  jsonTransformTemplate: '',
  enableIncremental: false,
  incrementalField: '',
  incrementalType: 'TIMESTAMP',
  lastIncrementalValue: ''
})

const loadTasks = async () => {
  try {
    const response = await api.get('/api/tasks')
    taskList.value = response
  } catch (error) {
    ElMessage.error('加载任务列表失败')
  }
}

const loadDbConfigs = async () => {
  try {
    const response = await api.get('/api/database/config')
    dbConfigList.value = response
  } catch (error) {
    ElMessage.error('加载数据库配置失败')
  }
}

const loadKafkaConfigs = async () => {
  try {
    const response = await api.get('/api/kafka/config')
    kafkaConfigList.value = response
  } catch (error) {
    ElMessage.error('加载Kafka配置失败')
  }
}

const handleDbConfigChange = (value: number) => {
  formData.value.sqlQuery = ''
}

const handleKafkaConfigChange = async (value: number) => {
  try {
    const response = await api.get(`/api/kafka/topics/${value}`)
    topicsList.value = response
    // 只有在新增任务时才清空topic，编辑时保持原值
    if (!formData.value.id) {
      formData.value.kafkaTopic = ''
    }
  } catch (error) {
    ElMessage.error('获取Topic列表失败')
    topicsList.value = []
  }
}

const handleAdd = () => {
  formData.value = {
    name: '',
    dbConfigId: 0,
    kafkaConfigId: 0,
    kafkaTopic: '',
    sqlQuery: '',
    cronExpression: '0 0 * * * ?',
    enabled: false,
    enableJsonTransform: false,
    jsonTransformTemplate: '',
    enableIncremental: false,
    incrementalField: '',
    incrementalType: 'TIMESTAMP',
    lastIncrementalValue: ''
  }
  dialogVisible.value = true
}

const handleEdit = async (row: ScheduledTask) => {
  formData.value = { ...row }
  
  // 加载Kafka Topics并保持原有的topic值
  if (row.kafkaConfigId) {
    try {
      const response = await api.get(`/api/kafka/topics/${row.kafkaConfigId}`)
      topicsList.value = response
      
      // 检查原有的topic是否还在新的topics列表中
      if (row.kafkaTopic && !response.includes(row.kafkaTopic)) {
        ElMessage.warning(`原Topic "${row.kafkaTopic}" 在当前Kafka配置中不存在，请重新选择`)
      }
    } catch (error) {
      ElMessage.error('获取Topic列表失败')
      topicsList.value = []
    }
  }
  
  dialogVisible.value = true
}

const handleSave = async () => {
  try {
    if (!formData.value.name) {
      ElMessage.warning('请输入任务名称')
      return
    }
    
    if (!formData.value.dbConfigId) {
      ElMessage.warning('请选择数据库配置')
      return
    }
    
    if (!formData.value.sqlQuery) {
      ElMessage.warning('请输入SQL查询语句')
      return
    }
    
    if (!formData.value.kafkaConfigId) {
      ElMessage.warning('请选择Kafka配置')
      return
    }
    
    if (!formData.value.kafkaTopic) {
      ElMessage.warning('请选择Kafka Topic')
      return
    }
    
    if (!formData.value.cronExpression) {
      ElMessage.warning('请输入Cron表达式')
      return
    }
    
    // 确保boolean字段不为null
    const taskData = {
      ...formData.value,
      enableJsonTransform: formData.value.enableJsonTransform || false,
      jsonTransformTemplate: formData.value.jsonTransformTemplate || '',
      enableIncremental: formData.value.enableIncremental || false,
      incrementalField: formData.value.incrementalField || '',
      incrementalType: formData.value.incrementalType || 'TIMESTAMP',
      lastIncrementalValue: formData.value.lastIncrementalValue || ''
    }
    
    if (formData.value.id) {
      await api.put(`/api/tasks/${formData.value.id}`, taskData)
    } else {
      await api.post('/api/tasks', taskData)
    }
    
    ElMessage.success('保存成功')
    dialogVisible.value = false
    loadTasks()
  } catch (error) {
    ElMessage.error('保存失败')
    console.error('保存失败:', error)
  }
}

// JSON模板相关函数
const loadTemplateExample = () => {
  formData.value.jsonTransformTemplate = `{
  "id": "\${id}",
  "name": "\${name}",
  "timestamp": "\${timestamp()}",
  "data": {
    "value": "\${value}",
    "status": "\${status}"
  },
  "metadata": {
    "source": "database",
    "processed_at": "\${dateFormat()}",
    "created_time": "\${timestamp()}"
  }
}`
}

const validateTemplate = () => {
  if (!formData.value.jsonTransformTemplate) {
    ElMessage.warning('请先输入JSON模板')
    return
  }
  
  try {
    JSON.parse(formData.value.jsonTransformTemplate)
    ElMessage.success('JSON模板格式正确')
  } catch (error) {
    ElMessage.error('JSON模板格式错误，请检查语法')
  }
}

const previewTransform = async () => {
  if (!formData.value.jsonTransformTemplate) {
    ElMessage.warning('请先输入JSON模板')
    return
  }
  
  if (!formData.value.dbConfigId || !formData.value.sqlQuery) {
    ElMessage.warning('请先配置数据库和SQL查询')
    return
  }
  
  try {
    // 获取SQL查询结果
    const response = await api.post('/api/tasks/preview', null, {
      params: {
        dbConfigId: formData.value.dbConfigId,
        sqlQuery: formData.value.sqlQuery
      }
    })
    
    if (response.length === 0) {
      ElMessage.warning('SQL查询结果为空，无法预览转换')
      return
    }
    
    // 使用第一条数据进行转换预览
    const sampleData = response[0]
    const transformedData = transformData(sampleData, formData.value.jsonTransformTemplate)
    
    // 显示预览结果
    ElMessageBox.alert(JSON.stringify(transformedData, null, 2), '转换预览结果', {
      confirmButtonText: '确定',
      type: 'info'
    })
  } catch (error) {
    ElMessage.error('预览转换失败')
    console.error('预览转换失败:', error)
  }
}

// 简单的数据转换函数（前端预览用）
const transformData = (data: any, template: string) => {
  try {
    const templateObj = JSON.parse(template)
    const result: any = {}
    
    const processTemplate = (obj: any, target: any) => {
      for (const key in obj) {
        if (typeof obj[key] === 'string' && obj[key].includes('${')) {
          // 处理变量替换和函数调用
          let value = obj[key]
          
          // 处理函数调用
          value = processFunctions(value)
          
          // 处理变量替换
          for (const dataKey in data) {
            const placeholder = `\${${dataKey}}`
            if (value.includes(placeholder)) {
              value = value.replace(new RegExp(`\\$\\{${dataKey}\\}`, 'g'), data[dataKey] || '')
            }
          }
          target[key] = value
        } else if (typeof obj[key] === 'object' && obj[key] !== null) {
          target[key] = {}
          processTemplate(obj[key], target[key])
        } else {
          target[key] = obj[key]
        }
      }
    }
    
    processTemplate(templateObj, result)
    return result
  } catch (error) {
    console.error('数据转换失败:', error)
    return data
  }
}

// 处理函数调用（前端预览用）
const processFunctions = (template: string) => {
  let result = template
  
  // 处理时间戳函数 ${timestamp()}
  result = result.replace(/\$\{timestamp\(\)\}/g, Date.now().toString())
  
  // 处理当前时间函数 ${now()}
  result = result.replace(/\$\{now\(\)\}/g, Date.now().toString())
  
  // 处理当前日期函数 ${date()}
  result = result.replace(/\$\{date\(\)\}/g, new Date().toISOString())
  
  // 处理当前日期格式化函数 ${dateFormat()}
  result = result.replace(/\$\{dateFormat\(\)\}/g, new Date().toLocaleString('zh-CN'))
  
  return result
}

const handleDelete = async (row: ScheduledTask) => {
  try {
    await ElMessageBox.confirm('确定要删除该任务吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await api.delete(`/api/tasks/${row.id}`)
    ElMessage.success('删除成功')
    loadTasks()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

const handleToggleStatus = async (row: ScheduledTask) => {
  try {
    await api.post(`/api/tasks/${row.id}/toggle?enabled=${!row.enabled}`)
    ElMessage.success(`${row.enabled ? '禁用' : '启用'}成功`)
    loadTasks()
  } catch (error) {
    ElMessage.error(`${row.enabled ? '禁用' : '启用'}失败`)
  }
}

const handleExecuteNow = async (row: ScheduledTask) => {
  try {
    await ElMessageBox.confirm('确定要立即执行该任务吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info'
    })
    
    await api.post(`/api/tasks/${row.id}/execute`)
    ElMessage.success('任务已提交执行')
    
    // 延迟刷新列表，以便看到最新的执行时间
    setTimeout(() => {
      loadTasks()
    }, 1000)
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('执行失败')
    }
  }
}

const previewSqlResult = async () => {
  try {
    if (!formData.value.dbConfigId || !formData.value.sqlQuery) {
      ElMessage.warning('请选择数据库配置并输入SQL查询语句')
      return
    }
    
    const response = await api.post('/api/tasks/preview', null, {
      params: {
        dbConfigId: formData.value.dbConfigId,
        sqlQuery: formData.value.sqlQuery
      }
    })
    
    previewData.value = response
    previewDialogVisible.value = true
  } catch (error) {
    ElMessage.error('预览SQL结果失败')
  }
}

onMounted(() => {
  loadTasks()
  loadDbConfigs()
  loadKafkaConfigs()
})
</script>

<style scoped>
.scheduled-task {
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

.cron-helper {
  margin-top: 10px;
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 12px;
}

.cron-helper p {
  margin: 0;
}

.form-help-text {
  margin-left: 8px;
  font-size: 12px;
  color: #666;
}

.template-helper {
  margin-top: 8px;
}

.template-helper .el-button {
  margin-right: 8px;
}

/* 增量采集信息样式 */
.incremental-info {
  margin-bottom: 8px;
}

.incremental-details {
  font-size: 12px;
  color: #666;
}

.field-info, .max-value-info {
  display: flex;
  align-items: center;
  margin-bottom: 4px;
}

.field-label, .max-label {
  font-weight: 500;
  margin-right: 4px;
  min-width: 40px;
}

.field-value, .max-value {
  color: #409eff;
  font-weight: 500;
  background: #f0f9ff;
  padding: 2px 6px;
  border-radius: 4px;
  font-family: 'Courier New', monospace;
  font-size: 11px;
}

.max-value {
  color: #67c23a;
  background: #f0f9ff;
  max-width: 120px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
</style> 