<template>
  <div class="page">
    <el-row :gutter="20" v-loading="loading">
      <el-col :span="4" v-for="(item, idx) in cards" :key="idx">
        <el-card class="stat-card" :body-style="{ padding: '20px' }">
          <div class="stat-label">{{ item.label }}</div>
          <div class="stat-value" :style="{ color: item.color }">{{ item.value }}</div>
        </el-card>
      </el-col>
    </el-row>

    <el-card style="margin-top: 20px">
      <template #header>
        <span>系统说明</span>
      </template>
      <p>本系统实现了完整的待办事项状态流转：</p>
      <p>
        <el-tag v-for="s in STATUS_OPTIONS" :key="s.value" :color="s.color" effect="dark" style="color:#fff;margin-right:6px">
          {{ s.label }}
        </el-tag>
      </p>
      <p>支持用户/管理员两级权限控制，集成 AI 智能推荐能力。</p>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { adminApi } from '@/api/admin'
import { STATUS_OPTIONS } from '@/types'

const loading = ref(false)
const stats = ref<Record<string, number>>({})

const cards = computed(() => [
  { label: '总待办数',   value: stats.value.total     || 0, color: '#303133' },
  { label: '用户数',     value: stats.value.userCount || 0, color: '#409EFF' },
  { label: '草稿',       value: stats.value.draft     || 0, color: '#909399' },
  { label: '待分配',     value: stats.value.pending   || 0, color: '#E6A23C' },
  { label: '进行中',     value: stats.value.inProgress || 0, color: '#409EFF' },
  { label: '已完成',     value: stats.value.completed || 0, color: '#67C23A' }
])

async function load() {
  loading.value = true
  try { stats.value = await adminApi.stats() } finally { loading.value = false }
}
onMounted(load)
</script>

<style scoped>
.stat-card { text-align: center; }
.stat-label { color: #909399; font-size: 14px; }
.stat-value { font-size: 32px; font-weight: bold; margin-top: 8px; }
</style>
