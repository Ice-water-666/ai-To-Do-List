<template>
  <div class="auth-page">
    <el-card class="auth-card">
      <h2 class="title">📝 创建账号</h2>
      <p class="subtitle">注册 SmartTodo 智能待办</p>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="0">
        <el-form-item prop="username">
          <el-input v-model="form.username" placeholder="用户名（3-50字符）" prefix-icon="User" size="large" />
        </el-form-item>
        <el-form-item prop="password">
          <el-input v-model="form.password" type="password" placeholder="密码（6-50字符）" prefix-icon="Lock" size="large" show-password />
        </el-form-item>
        <el-form-item prop="email">
          <el-input v-model="form.email" placeholder="邮箱（选填）" prefix-icon="Message" size="large" />
        </el-form-item>
        <el-button type="primary" size="large" style="width:100%" :loading="loading" @click="onSubmit">注册</el-button>
        <div class="tip">
          已有账号？<router-link to="/login">立即登录</router-link>
        </div>
      </el-form>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { authApi } from '@/api/auth'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()
const formRef = ref<FormInstance>()
const loading = ref(false)
const form = reactive({ username: '', password: '', email: '' })

const rules: FormRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 50, message: '长度需在 3~50 之间', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 50, message: '长度需在 6~50 之间', trigger: 'blur' }
  ]
}

async function onSubmit() {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    loading.value = true
    try {
      const vo = await authApi.register(form)
      userStore.setAuth(vo.token, {
        id: vo.userId, username: vo.username, role: vo.role as any
      })
      ElMessage.success('注册成功，已自动登录')
      router.push('/todo/list')
    } finally {
      loading.value = false
    }
  })
}
</script>

<style scoped>
.auth-page { min-height: 100vh; display: flex; align-items: center; justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); }
.auth-card { width: 420px; padding: 24px; border-radius: 12px; }
.title { text-align: center; margin: 0 0 8px; }
.subtitle { text-align: center; color: #999; margin: 0 0 24px; }
.tip { text-align: center; margin-top: 16px; font-size: 14px; color: #666; }
.tip a { color: #409EFF; }
</style>
