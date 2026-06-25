<template>
  <el-container class="layout">
    <el-aside :width="collapsed ? '64px' : '220px'" class="aside">
      <div class="logo">
        <span v-if="!collapsed">📝 SmartTodo</span>
        <span v-else>📝</span>
      </div>
      <el-menu
        :default-active="activeMenu"
        :collapse="collapsed"
        :router="true"
        background-color="#001529"
        text-color="#fff"
        active-text-color="#409EFF"
      >
        <el-menu-item index="/todo/list">
          <el-icon><List /></el-icon>
          <template #title>我的待办</template>
        </el-menu-item>
        <el-menu-item index="/todo/edit">
          <el-icon><Edit /></el-icon>
          <template #title>新建待办</template>
        </el-menu-item>

        <template v-if="isAdmin">
          <el-menu-item-group title="管理后台">
            <el-menu-item index="/admin/dashboard">
              <el-icon><DataLine /></el-icon>
              <template #title>数据看板</template>
            </el-menu-item>
            <el-menu-item index="/admin/todos">
              <el-icon><Tickets /></el-icon>
              <template #title>全部待办</template>
            </el-menu-item>
            <el-menu-item index="/admin/users">
              <el-icon><User /></el-icon>
              <template #title>用户管理</template>
            </el-menu-item>
          </el-menu-item-group>
        </template>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header class="header">
        <el-button text @click="collapsed = !collapsed">
          <el-icon><Expand v-if="collapsed" /><Fold v-else /></el-icon>
        </el-button>
        <div class="header-right">
          <el-dropdown @command="onCommand">
            <span class="user">
              <el-icon><UserFilled /></el-icon>
              {{ user?.username }}
              <el-tag v-if="isAdmin" type="danger" size="small" effect="dark" style="margin-left:6px">管理员</el-tag>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <el-main>
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'

const collapsed = ref(false)
const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const user = computed(() => userStore.user)
const isAdmin = computed(() => user.value?.role === 'ADMIN')
const activeMenu = computed(() => route.path)

function onCommand(cmd: string) {
  if (cmd === 'logout') {
    userStore.clear()
    router.push('/login')
  }
}
</script>

<style scoped>
.layout { height: 100vh; }
.aside { background: #001529; transition: width 0.2s; }
.logo { height: 60px; color: #fff; line-height: 60px; text-align: center; font-size: 18px; font-weight: bold; }
.header { background: #fff; display: flex; align-items: center; justify-content: space-between;
  box-shadow: 0 1px 4px rgba(0,21,41,.08); }
.header-right { display: flex; align-items: center; }
.user { display: flex; align-items: center; gap: 4px; cursor: pointer; color: #303133; }
.el-menu { border-right: none; }
</style>
