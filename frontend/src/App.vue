<template>
  <div id="app">
    <el-header class="header">
      <div class="header-content">
        <h1 class="logo">
          <el-icon class="logo-icon"><HomeFilled /></el-icon>
          日常便民生活管家
        </h1>
        <el-menu
          mode="horizontal"
          :default-active="activeMenu"
          router
          class="nav-menu"
        >
          <el-menu-item index="/">
            <el-icon><HomeFilled /></el-icon>
            <span>首页</span>
          </el-menu-item>
          <el-menu-item index="/todo">
            <el-icon><List /></el-icon>
            <span>待办日程</span>
          </el-menu-item>
          <el-menu-item index="/health">
            <el-icon><FirstAidKit /></el-icon>
            <span>健康管理</span>
          </el-menu-item>
          <el-menu-item index="/bill">
            <el-icon><Wallet /></el-icon>
            <span>收支记账</span>
          </el-menu-item>
          <el-menu-item index="/expiring">
            <el-icon><Clock /></el-icon>
            <span>临期管理</span>
          </el-menu-item>
          <el-menu-item index="/collect">
            <el-icon><Star /></el-icon>
            <span>生活收藏</span>
          </el-menu-item>
          <el-menu-item index="/category">
            <el-icon><Setting /></el-icon>
            <span>分类管理</span>
          </el-menu-item>
        </el-menu>
        
        <div class="user-info" v-if="currentUser">
          <el-dropdown>
            <span class="dropdown-trigger">
              <el-icon class="user-icon"><UserFilled /></el-icon>
              <span>{{ currentUser.nickname || currentUser.username }}</span>
              <el-icon class="arrow-icon"><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="$router.push('/profile')">
                  <el-icon><Setting /></el-icon>
                  个人中心
                </el-dropdown-item>
                <el-dropdown-item @click="handleLogout">
                  <el-icon><SwitchButton /></el-icon>
                  退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
        <div class="login-btn" v-else>
          <el-button type="text" @click="$router.push('/login')">登录</el-button>
          <el-button type="primary" @click="$router.push('/register')">注册</el-button>
        </div>
      </div>
    </el-header>

    <el-main class="main-content">
      <router-view />
    </el-main>
  </div>
</template>

<script setup>
import { computed, ref, onMounted, provide } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { HomeFilled, Wallet, List, Clock, Star, Setting, UserFilled, ArrowDown, SwitchButton, FirstAidKit } from '@element-plus/icons-vue'
import { userApi } from './api/api'

const route = useRoute()
const router = useRouter()
const currentUser = ref(null)

const updateUser = (user) => {
  currentUser.value = user
}

provide('updateUser', updateUser)

const activeMenu = computed(() => route.path)

onMounted(() => {
  const userStr = localStorage.getItem('user')
  const token = localStorage.getItem('token')
  if (userStr) {
    currentUser.value = JSON.parse(userStr)
  } else if (token) {
    currentUser.value = { username: '用户', nickname: '用户' }
  }
})

const handleLogout = async () => {
  try {
    await userApi.logout()
  } catch (error) {
    console.error('注销失败:', error)
  } finally {
    localStorage.removeItem('token')
    localStorage.removeItem('user')
    localStorage.clear()
    currentUser.value = null
    window.location.href = './#/login'
  }
}
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

body {
  font-family: 'PingFang SC', 'Microsoft YaHei', 'Helvetica Neue', Helvetica, Arial, sans-serif;
  background: linear-gradient(180deg, #FFF9F0 0%, #FFF7ED 50%, #FFF9F0 100%);
  min-height: 100vh;
  color: #4A4039;
}

#app {
  min-height: 100vh;
}

.header {
  background: linear-gradient(135deg, #F3E8F2 0%, #F8F0F6 100%);
  padding: 0;
  box-shadow: 0 4px 15px rgba(180, 160, 200, 0.1);
  position: sticky;
  top: 0;
  z-index: 100;
  border-radius: 0 0 24px 24px;
}

.header-content {
  max-width: 1400px;
  margin: 0 auto;
  display: flex;
  align-items: center;
  height: 65px;
  padding: 0 30px;
}

.logo {
  color: #5D4E37;
  font-size: 22px;
  font-weight: 600;
  margin-right: 50px;
  display: flex;
  align-items: center;
  gap: 10px;
  letter-spacing: 1px;
}

.logo-icon {
  font-size: 26px;
  color: #B8A0C4;
}

.nav-menu {
  border-bottom: none;
  background: transparent;
  flex: 1;
  overflow: visible;
}

.nav-menu .el-menu-item {
  color: #6B6058;
  font-size: 14px;
  font-weight: 500;
  padding: 0 20px;
  margin: 0 3px;
  border-radius: 22px;
  background: transparent;
  transition: all 0.25s ease;
  min-width: auto;
}

.nav-menu .el-menu-item:hover {
  background: rgba(212, 181, 160, 0.2);
  color: #5D4E37;
}

.nav-menu .el-menu-item.is-active {
  background: rgba(184, 160, 196, 0.15);
  color: #6B5A7C;
  border: 1px solid rgba(184, 160, 196, 0.3);
}

.nav-menu .el-menu-item .el-icon {
  margin-right: 8px;
  font-size: 16px;
}

.user-info {
  margin-left: auto;
}

.dropdown-trigger {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #7A6B5A;
  font-size: 14px;
  cursor: pointer;
  padding: 8px 15px;
  border-radius: 20px;
  transition: all 0.3s;
}

.dropdown-trigger:hover {
  background: #E8D5C4;
  color: #5D4E37;
}

.user-icon {
  font-size: 18px;
}

.arrow-icon {
  font-size: 12px;
}

.login-btn {
  margin-left: auto;
  display: flex;
  gap: 10px;
}

.login-btn .el-button {
  color: #7A6B5A;
}

.login-btn .el-button--primary {
  background: linear-gradient(135deg, #D4B5A0 0%, #C49A7C 100%);
  border-color: #C49A7C;
  border-radius: 20px;
}

.login-btn .el-button--primary:hover {
  background: linear-gradient(135deg, #C49A7C 0%, #B48A6C 100%);
}

.main-content {
  max-width: 1400px;
  margin: 30px auto;
  padding: 0 30px;
}

@media (max-width: 768px) {
  .header-content {
    padding: 0 15px;
    height: 55px;
  }
  
  .logo {
    font-size: 16px;
    margin-right: 20px;
  }
  
  .nav-menu .el-menu-item {
    font-size: 13px;
    padding: 0 15px;
  }
  
  .user-info, .login-btn {
    display: none;
  }
}
</style>
