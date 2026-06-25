<template>
  <div class="page">
    <el-card>
      <!-- 筛选栏 -->
      <el-form inline :model="query" @submit.prevent="loadData">
        <el-form-item label="状态">
          <el-select v-model="query.status" clearable placeholder="全部" style="width:140px">
            <el-option v-for="s in STATUS_OPTIONS" :key="s.value" :label="s.label" :value="s.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="优先级">
          <el-select v-model="query.priority" clearable placeholder="全部" style="width:120px">
            <el-option v-for="p in PRIORITY_OPTIONS" :key="p.value" :label="p.label" :value="p.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="关键词">
          <el-input v-model="query.keyword" placeholder="搜索标题或描述" clearable style="width:200px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData"><el-icon><Search /></el-icon>查询</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
        <el-form-item style="float:right">
          <el-button type="success" @click="$router.push('/todo/edit')">
            <el-icon><Plus /></el-icon>新建待办
          </el-button>
        </el-form-item>
      </el-form>

      <!-- 列表 -->
      <el-table :data="data.records" v-loading="loading" stripe style="width:100%">
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="title" label="标题" min-width="200" show-overflow-tooltip />
        <el-table-column label="状态" width="110">
          <template #default="{ row }">
            <el-tag :color="statusColor(row.status)" effect="dark" style="color:#fff;border:none">
              {{ row.statusDesc }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="优先级" width="90">
          <template #default="{ row }">
            <el-tag :color="priorityColor(row.priority)" effect="plain">
              {{ row.priorityDesc }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="categoryName" label="分类" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.categoryName" :color="row.categoryColor" effect="plain" style="color:#fff;border:none">
              {{ row.categoryName }}
            </el-tag>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="dueDate" label="截止日期" width="120" />
        <el-table-column prop="createdAt" label="创建时间" width="170" />
        <el-table-column label="操作" width="320" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="$router.push(`/todo/edit/${row.id}`)">编辑</el-button>
            <el-button v-if="row.status === 'DRAFT'"      size="small" type="warning" @click="onAction(row, 'submit')">提交</el-button>
            <el-button v-if="row.status === 'PENDING'"    size="small" type="primary" @click="onAction(row, 'start')">开始</el-button>
            <el-button v-if="row.status === 'IN_PROGRESS'" size="small" type="success" @click="onAction(row, 'complete')">完成</el-button>
            <el-button v-if="row.status === 'COMPLETED'"  size="small" @click="onAction(row, 'archive')">归档</el-button>
            <el-button size="small" type="danger" @click="onDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="query.current"
        v-model:page-size="query.size"
        :total="data.total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next, jumper"
        style="margin-top: 16px; justify-content: flex-end;"
        @current-change="loadData"
        @size-change="loadData"
      />
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { todoApi } from '@/api/todo'
import type { PageResult, Todo } from '@/types'
import { PRIORITY_OPTIONS, STATUS_OPTIONS } from '@/types'

const loading = ref(false)
const query = reactive({
  status: '',
  priority: '',
  keyword: '',
  current: 1,
  size: 10
})
const data = ref<PageResult<Todo>>({ records: [], total: 0, current: 1, size: 10 })

async function loadData() {
  loading.value = true
  try {
    data.value = await todoApi.list(query)
  } finally {
    loading.value = false
  }
}

function resetQuery() {
  Object.assign(query, { status: '', priority: '', keyword: '', current: 1, size: 10 })
  loadData()
}

function statusColor(code: string) {
  return STATUS_OPTIONS.find(s => s.value === code)?.color || '#909399'
}
function priorityColor(code: string) {
  return PRIORITY_OPTIONS.find(p => p.value === code)?.color || '#909399'
}

async function onAction(row: Todo, action: 'submit' | 'start' | 'complete' | 'archive') {
  try {
    if (action === 'submit')   await todoApi.submit(row.id)
    if (action === 'start')    await todoApi.start(row.id)
    if (action === 'complete') await todoApi.complete(row.id)
    if (action === 'archive')  await todoApi.archive(row.id)
    ElMessage.success('操作成功')
    loadData()
  } catch (e: any) {
    ElMessage.error(e.message || '操作失败')
  }
}

async function onDelete(row: Todo) {
  await ElMessageBox.confirm(`确认删除待办【${row.title}】？`, '提示', { type: 'warning' })
  try {
    await todoApi.remove(row.id)
    ElMessage.success('删除成功')
    loadData()
  } catch (e: any) {
    ElMessage.error(e.message || '删除失败')
  }
}

onMounted(loadData)
</script>
