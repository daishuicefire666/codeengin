<template>
  <div class="dashboard-container">
    <h1>欢迎使用代码引擎平台</h1>
    <div class="dashboard-content">
      <el-row :gutter="20">
        <el-col :span="8">
          <el-card class="dashboard-card">
            <template #header>
              <div class="card-header">
                <h3>数据库连接</h3>
              </div>
            </template>
            <div class="card-content">
              <el-statistic :value="dbCount" title="连接数"></el-statistic>
              <div class="card-action">
                <el-button type="primary" @click="$router.push('/data-platform/database')">管理</el-button>
              </div>
            </div>
          </el-card>
        </el-col>
        
        <el-col :span="8">
          <el-card class="dashboard-card">
            <template #header>
              <div class="card-header">
                <h3>Kafka 连接</h3>
              </div>
            </template>
            <div class="card-content">
              <el-statistic :value="kafkaCount" title="连接数"></el-statistic>
              <div class="card-action">
                <el-button type="primary" @click="$router.push('/data-platform/kafka')">管理</el-button>
              </div>
            </div>
          </el-card>
        </el-col>
        
        <el-col :span="8">
          <el-card class="dashboard-card">
            <template #header>
              <div class="card-header">
                <h3>定时任务</h3>
              </div>
            </template>
            <div class="card-content">
              <el-statistic :value="taskCount" title="任务数"></el-statistic>
              <div class="card-action">
                <el-button type="primary" @click="$router.push('/data-platform/tasks')">管理</el-button>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import api from '../api'

const dbCount = ref(0)
const kafkaCount = ref(0)
const taskCount = ref(0)

onMounted(async () => {
  try {
    // 获取数据库连接数
    const dbResponse = await api.get('/api/database/config')
    dbCount.value = dbResponse.length || 0
    
    // 获取Kafka连接数
    const kafkaResponse = await api.get('/api/kafka/config')
    kafkaCount.value = kafkaResponse.length || 0
    
    // 获取定时任务数
    const taskResponse = await api.get('/api/tasks')
    taskCount.value = taskResponse.length || 0
  } catch (error) {
    console.error('获取仪表盘数据失败:', error)
  }
})
</script>

<style scoped>
.dashboard-container {
  padding: 20px;
}

.dashboard-content {
  margin-top: 20px;
}

.dashboard-card {
  height: 200px;
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-content {
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  height: 100px;
}

.card-action {
  margin-top: 20px;
  text-align: right;
}
</style> 