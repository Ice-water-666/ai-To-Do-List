<template>
  <div class="page">
    <el-card>
      <h2 style="margin-top:0">
        {{ isEdit ? '编辑待办' : '新建待办' }}
        <el-tag v-if="form.status" :color="statusColor(form.status)" effect="dark" style="color:#fff;margin-left:8px">
          {{ statusLabel(form.status) }}
        </el-tag>
      </h2>

      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px" style="max-width:800px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入待办标题" maxlength="200" show-word-limit />
        </el-form-item>
        <el-form-item label="详细描述" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="4" placeholder="详细描述..." maxlength="2000" show-word-limit />
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="form.categoryId" placeholder="请选择分类" clearable style="width:240px">
            <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="优先级">
          <el-radio-group v-model="form.priority">
            <el-radio-button v-for="p in PRIORITY_OPTIONS" :key="p.value" :value="p.value">
              {{ p.label }}
            </el-radio-button>
          </el-radio-group>
          <el-button link type="primary" @click="onAiSuggest" :loading="aiLoading" style="margin-left:12px">
            <el-icon><MagicStick /></el-icon>AI 智能推荐
          </el-button>
        </el-form-item>
        <el-form-item label="截止日期">
          <el-date-picker v-model="form.dueDate" type="date" value-format="YYYY-MM-DD" placeholder="选择截止日期" style="width:200px" />
        </el-form-item>

        <el-form-item label="AI 标签" v-if="form.aiTag">
          <el-tag>{{ form.aiTag }}</el-tag>
        </el-form-item>
        <el-form-item label="AI 摘要" v-if="form.aiSummary">
          <span style="color:#666">{{ form.aiSummary }}</span>
        </el-form-item>

        <el-form-item>
          <el-button type="primary" @click="onSave" :loading="saving">保存为草稿</el-button>
          <el-button v-if="isEdit && form.status === 'DRAFT'" type="warning" @click="onSubmit" :loading="saving">提交</el-button>
          <el-button v-if="isEdit && form.status === 'PENDING'" type="primary" @click="onStart" :loading="saving">开始处理</el-button>
          <el-button v-if="isEdit && form.status === 'IN_PROGRESS'" type="success" @click="onComplete" :loading="saving">标记完成</el-button>
          <el-button v-if="isEdit && form.status === 'COMPLETED'" @click="onArchive" :loading="saving">归档</el-button>
          <el-button @click="$router.back()">返回</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { todoApi, categoryApi } from '@/api/todo'
import type { Category, Todo } from '@/types'
import { PRIORITY_OPTIONS, STATUS_OPTIONS } from '@/types'

const route = useRoute()
const router = useRouter()
const formRef = ref<FormInstance>()
const saving = ref(false)
const aiLoading = ref(false)
const categories = ref<Category[]>([])

const isEdit = computed(() => !!route.params.id)

const form = reactive<Partial<Todo>>({
  id: undefined,
  title: '',
  description: '',
  categoryId: undefined,
  priority: 'MEDIUM',
  status: 'DRAFT',
  dueDate: undefined,
  aiTag: '',
  aiSummary: ''
})

const rules: FormRules = {
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }]
}

async function loadCategories() {
  categories.value = await categoryApi.list()
}

async function loadTodo() {
  if (!isEdit.value) return
  const t = await todoApi.detail(Number(route.params.id))
  Object.assign(form, t)
}

function statusColor(code?: string) {
  return STATUS_OPTIONS.find(s => s.value === code)?.color || '#909399'
}
function statusLabel(code?: string) {
  return STATUS_OPTIONS.find(s => s.value === code)?.label || code
}

async function onSave() {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    saving.value = true
    try {
      const payload = {
        title: form.title,
        description: form.description,
        categoryId: form.categoryId,
        priority: form.priority,
        dueDate: form.dueDate
      }
      if (isEdit.value) {
        await todoApi.update(Number(route.params.id), payload)
        ElMessage.success('更新成功')
      } else {
        const t = await todoApi.create(payload)
        ElMessage.success('创建成功')
        router.replace(`/todo/edit/${t.id}`)
      }
      await loadTodo()
    } finally {
      saving.value = false
    }
  })
}

async function onSubmit()   { await todoApi.submit(Number(route.params.id));   ElMessage.success('已提交');   await loadTodo() }
async function onStart()    { await todoApi.start(Number(route.params.id));    ElMessage.success('已开始');   await loadTodo() }
async function onComplete() { await todoApi.complete(Number(route.params.id)); ElMessage.success('已完成');   await loadTodo() }
async function onArchive()  { await todoApi.archive(Number(route.params.id));  ElMessage.success('已归档');   router.push('/todo/list') }

async function onAiSuggest() {
  if (!form.title) { ElMessage.warning('请先输入标题'); return }
  aiLoading.value = true
  try {
    const r = await todoApi.aiSuggest(form.title, form.description || '')
    form.aiTag = r.tag
    form.aiSummary = r.summary
    form.priority = r.priority
    ElMessage.success('AI 推荐完成')
  } finally {
    aiLoading.value = false
  }
}

onMounted(async () => {
  await loadCategories()
  await loadTodo()
})
</script>
