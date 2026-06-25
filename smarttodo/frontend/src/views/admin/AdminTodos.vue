<template>
  <div class="page">
    <el-card>
      <h2 style="margin-top:0">全部待办 · 管理员视图</h2>
      <el-form inline :model="query" @submit.prevent="loadData">
        <el-form-item label="状态">
          <el-select v-model="query.status" clearable placeholder="全部" style="width:140px">
            <el-option v-for="s in STATUS_OPTIONS" :key="s.value" :label="s.label" :value="s.value" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData">查询</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="data.records" v-loading="loading" stripe>
        <el-table-column prop="id" label="编号" width="60" />
        <el-table-column prop="title" label="待办标题" min-width="200" show-overflow-tooltip />
        <el-table-column prop="username" label="创建者" width="120" />
        <el-table-column label="状态" width="110">
          <template #default="{ row }">
            <el-tag effect="dark" :color="statusColor(row.status)" style="color:#fff;border:none">
              {{ row.statusDesc }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="priorityDesc" label="优先级" width="90" />
        <el-table-column prop="categoryName" label="所属分类" width="100" />
        <el-table-column prop="dueDate" label="截止日期" width="120" />
        <el-table-column prop="createdAt" label="创建时间" width="170" />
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
import { ref, reactive, onMounted, onBeforeUnmount } from 'vue'
import { adminApi } from '@/api/admin'
import type { PageResult, Todo } from '@/types'
import { STATUS_OPTIONS } from '@/types'

const loading = ref(false)
const query = reactive({ status: '', current: 1, size: 10 })
const data = ref<PageResult<Todo>>({ records: [], total: 0, current: 1, size: 10 })

function statusColor(code: string) {
  return STATUS_OPTIONS.find(s => s.value === code)?.color || '#909399'
}

async function loadData() {
  loading.value = true
  try { data.value = await adminApi.allTodos(query) } finally { loading.value = false }
}

// 设置浏览器标签页标题，离开时还原
const PAGE_TITLE = '全部待办 - SmartTodo'
const ORIGIN_TITLE = document.title
document.title = PAGE_TITLE
onBeforeUnmount(() => { document.title = ORIGIN_TITLE })

onMounted(loadData)
</script>
