<template>
  <div class="table-list">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>{{ tableName }}表数据</span>
          <div class="header-buttons">
            <el-button type="primary" @click="handleAdd">新增</el-button>
            <el-upload
              class="upload-demo"
              action="/api/table/import"
              :on-success="handleImportSuccess"
              :before-upload="beforeUpload"
            >
              <el-button type="success">导入</el-button>
            </el-upload>
            <el-button type="warning" @click="handleExport">导出</el-button>
          </div>
        </div>
      </template>

      <el-table :data="tableData" style="width: 100%">
        <el-table-column
          v-for="column in columns"
          :key="column.name"
          :prop="column.name"
          :label="column.comment || column.name"
        />
        <el-table-column label="操作" width="200">
          <template #default="scope">
            <el-button type="primary" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button type="danger" @click="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :total="total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <el-dialog
      v-model="dialogVisible"
      :title="formTitle"
      width="500px"
    >
      <el-form :model="formData" label-width="100px">
        <el-form-item
          v-for="column in columns"
          :key="column.name"
          :label="column.comment || column.name"
        >
          <el-input v-model="formData[column.name]" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSave">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import axios from 'axios'

interface Column {
  name: string
  type: string
  comment?: string
}

const route = useRoute()
const tableName = ref('')
const columns = ref<Column[]>([])
const tableData = ref([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)
const dialogVisible = ref(false)
const formData = ref<Record<string, any>>({})
const formTitle = ref('')

const loadTableInfo = async () => {
  try {
    const response = await axios.get(`/api/table/${route.params.id}/info`)
    tableName.value = response.data.tableName
    columns.value = response.data.columns
  } catch (error) {
    ElMessage.error('加载表信息失败')
  }
}

const loadData = async () => {
  try {
    const response = await axios.get(`/api/table/${route.params.id}/data`, {
      params: {
        page: currentPage.value - 1,
        size: pageSize.value
      }
    })
    tableData.value = response.data.content
    total.value = response.data.totalElements
  } catch (error) {
    ElMessage.error('加载数据失败')
  }
}

const handleSizeChange = (val: number) => {
  pageSize.value = val
  loadData()
}

const handleCurrentChange = (val: number) => {
  currentPage.value = val
  loadData()
}

const handleAdd = () => {
  formData.value = {}
  formTitle.value = '新增数据'
  dialogVisible.value = true
}

const handleEdit = (row: any) => {
  formData.value = { ...row }
  formTitle.value = '编辑数据'
  dialogVisible.value = true
}

const handleSave = async () => {
  try {
    if (formData.value.id) {
      await axios.put(`/api/table/${route.params.id}/data/${formData.value.id}`, formData.value)
    } else {
      await axios.post(`/api/table/${route.params.id}/data`, formData.value)
    }
    ElMessage.success('保存成功')
    dialogVisible.value = false
    loadData()
  } catch (error) {
    ElMessage.error('保存失败')
  }
}

const handleDelete = async (row: any) => {
  try {
    await axios.delete(`/api/table/${route.params.id}/data/${row.id}`)
    ElMessage.success('删除成功')
    loadData()
  } catch (error) {
    ElMessage.error('删除失败')
  }
}

const handleExport = async () => {
  try {
    const response = await axios.get(`/api/table/${route.params.id}/export`, {
      responseType: 'blob'
    })
    const url = window.URL.createObjectURL(new Blob([response.data]))
    const link = document.createElement('a')
    link.href = url
    link.setAttribute('download', `${tableName.value}.xlsx`)
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
  } catch (error) {
    ElMessage.error('导出失败')
  }
}

const handleImportSuccess = () => {
  ElMessage.success('导入成功')
  loadData()
}

const beforeUpload = (file: File) => {
  const isExcel = file.type === 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' ||
                  file.type === 'application/vnd.ms-excel'
  if (!isExcel) {
    ElMessage.error('只能上传Excel文件!')
    return false
  }
  return true
}

onMounted(() => {
  loadTableInfo()
  loadData()
})
</script>

<style scoped>
.table-list {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-buttons {
  display: flex;
  gap: 10px;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}

:deep(.el-upload) {
  margin-right: 10px;
}
</style> 