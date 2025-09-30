<template>
  <div class="database-config">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>数据库配置</span>
          <el-button type="primary" @click="handleAdd">新增配置</el-button>
        </div>
      </template>
      
      <el-table :data="configList" style="width: 100%">
        <el-table-column prop="name" label="配置名称" />
        <el-table-column prop="host" label="主机地址" />
        <el-table-column prop="port" label="端口" />
        <el-table-column prop="dbName" label="数据库" />
        <el-table-column prop="username" label="用户名" />
        <el-table-column label="操作" width="500">
          <template #default="scope">
            <el-button type="primary" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button type="success" @click="handleConnect(scope.row)">连接</el-button>
            <el-button type="warning" @click="handleShowTables(scope.row)">查看表</el-button>
            <el-button type="info" @click="handleCopy(scope.row)">复制</el-button>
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
      <el-form :model="formData" label-width="100px">
        <el-form-item label="配置名称">
          <el-input v-model="formData.name" />
        </el-form-item>
        <el-form-item label="主机地址">
          <el-input v-model="formData.host" />
        </el-form-item>
        <el-form-item label="端口">
          <el-input v-model="formData.port" type="number" />
        </el-form-item>
        <el-form-item label="数据库">
          <el-input v-model="formData.dbName" />
        </el-form-item>
        <el-form-item label="用户名">
          <el-input v-model="formData.username" />
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="formData.password" type="password" />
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
      v-model="tablesDialogVisible"
      title="数据库表列表"
      width="600px"
    >
      <div v-if="tablesList.length > 0">
        <el-table :data="tablesList" style="width: 100%">
          <el-table-column prop="tableName" label="表名" />
        </el-table>
      </div>
      <div v-else>
        <el-empty description="暂无数据表" />
      </div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import api from '../../api/index'

interface DatabaseConfig {
  id?: number
  name: string
  host: string
  port: number
  dbName: string
  username: string
  password: string
}

interface TableInfo {
  tableName: string
  configId: number
  configName: string
}

const configList = ref<DatabaseConfig[]>([])
const dialogVisible = ref(false)
const tablesDialogVisible = ref(false)
const tablesList = ref<TableInfo[]>([])
const currentConfig = ref<DatabaseConfig | null>(null)

const formData = ref<DatabaseConfig>({
  name: '',
  host: '',
  port: 3306,
  dbName: '',
  username: '',
  password: ''
})

const loadData = async () => {
  try {
    const response = await api.get('/api/database/config')
    configList.value = response
  } catch (error) {
    ElMessage.error('加载数据失败')
  }
}

const handleAdd = () => {
  formData.value = {
    name: '',
    host: '',
    port: 3306,
    dbName: '',
    username: '',
    password: ''
  }
  dialogVisible.value = true
}

const handleEdit = (row: DatabaseConfig) => {
  formData.value = { ...row }
  dialogVisible.value = true
}

const handleSave = async () => {
  try {
    if (formData.value.id) {
      await api.put(`/api/database/config/${formData.value.id}`, formData.value)
    } else {
      await api.post('/api/database/config', formData.value)
    }
    ElMessage.success('保存成功')
    dialogVisible.value = false
    loadData()
  } catch (error) {
    ElMessage.error('保存失败')
    console.error('保存失败:', error)
  }
}

const handleDelete = async (row: DatabaseConfig) => {
  try {
    await ElMessageBox.confirm('确定要删除该配置吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await api.delete(`/api/database/config/${row.id}`)
    ElMessage.success('删除成功')
    loadData()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

const handleConnect = async (row: DatabaseConfig) => {
  try {
    const response = await api.get(`/api/database/connect/${row.id}`)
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

const handleCopy = async (row: DatabaseConfig) => {
  try {
    await api.post(`/api/database/config/copy/${row.id}`)
    ElMessage.success('复制成功')
    loadData() // 重新加载数据以显示新复制的配置
  } catch (error) {
    ElMessage.error('复制失败')
    console.error('复制失败:', error)
  }
}

const handleShowTables = async (row: DatabaseConfig) => {
  try {
    currentConfig.value = row
    const response = await api.get(`/api/database/tables/${row.id}`)
    tablesList.value = response.map((tableName: string) => ({
      tableName,
      configId: row.id as number,
      configName: row.name
    }))
    tablesDialogVisible.value = true
  } catch (error) {
    ElMessage.error('获取表列表失败')
    console.error('获取表列表失败:', error)
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.database-config {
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
</style> 