<template>
  <div class="auth-page">
    <el-card class="auth-card">
      <h2 class="title">📝 SmartTodo 智能待办</h2>
      <p class="subtitle">欢迎登录</p>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="0">
        <el-form-item prop="username">
          <el-input v-model="form.username" placeholder="用户名" prefix-icon="User" size="large" />
        </el-form-item>
        <el-form-item prop="password">
          <el-input v-model="form.password" type="password" placeholder="密码" prefix-icon="Lock" size="large"
            show-password @keyup.enter="onLogin" />
        </el-form-item>
        <el-button type="primary" size="large" style="width:100%" :loading="loading" @click="onLogin">登录</el-button>
        <div class="tip">
          还没有账号？<router-link to="/register">立即注册</router-link>
        </div>
        <div class="tip" style="margin-top:8px;color:#999;font-size:12px">
          默认账号：admin / 123456（管理员）、demo / 123456（普通用户）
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
const form = reactive({ username: '', password: '' })

const rules: FormRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

async function onLogin() {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    loading.value = true
    try {
      const vo = await authApi.login(form)
      userStore.setAuth(vo.token, {
        id: vo.userId, username: vo.username, role: vo.role as any
      })
      ElMessage.success(`欢迎回来，${vo.username}`)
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
