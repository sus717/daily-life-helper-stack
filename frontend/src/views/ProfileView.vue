<template>
  <div class="profile-container">
    <div class="profile-header">
      <div class="avatar-wrapper">
        <div class="avatar">
          <el-icon class="avatar-icon"><UserFilled /></el-icon>
        </div>
        <div class="user-basic">
          <h2>{{ userForm.nickname || userForm.username }}</h2>
          <p class="username-text">用户名：{{ userForm.username }}</p>
        </div>
      </div>
    </div>
    
    <div class="profile-content">
      <el-tabs v-model="activeTab" class="profile-tabs">
        <el-tab-pane label="基本信息" name="basic">
          <el-form :model="userForm" label-width="100px" class="profile-form">
            <el-form-item label="用户名">
              <el-input :model-value="userForm.username" disabled />
            </el-form-item>
            <el-form-item label="昵称" required>
              <el-input 
                v-model="userForm.nickname" 
                placeholder="请输入昵称"
              />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="saveProfile">保存修改</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>
        
        <el-tab-pane label="修改密码" name="password">
          <el-form :model="passwordForm" label-width="100px" class="profile-form">
            <el-form-item label="旧密码" required>
              <el-input
                v-model="passwordForm.oldPassword"
                type="password"
                placeholder="请输入旧密码"
              />
            </el-form-item>
            <el-form-item label="新密码" required>
              <el-input
                v-model="passwordForm.newPassword"
                type="password"
                placeholder="请输入新密码"
              />
            </el-form-item>
            <el-form-item label="确认密码" required>
              <el-input
                v-model="passwordForm.confirmPassword"
                type="password"
                placeholder="请再次输入新密码"
              />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="changePassword">修改密码</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>

        <el-tab-pane label="账号安全" name="security">
          <div class="security-section">
            <div class="security-warning">
              <el-icon class="warning-icon"><WarningFilled /></el-icon>
              <div class="warning-text">
                <h3>注销账号</h3>
                <p>注销后，您的账号将被彻底删除，且所有相关数据（待办、账单、收藏、健康记录等）将永久丢失，无法恢复。</p>
              </div>
            </div>
            <el-button type="danger" @click="showDeleteDialog = true">注销账号</el-button>
          </div>
        </el-tab-pane>
      </el-tabs>
    </div>

    <el-dialog v-model="showDeleteDialog" title="注销账号确认" width="450px" center>
      <div class="delete-dialog-content">
        <el-alert
          title="危险操作"
          type="error"
          :closable="false"
          show-icon
        >
          <span>此操作将永久删除您的账号和所有数据，不可恢复！</span>
        </el-alert>
        <p class="delete-tip">请输入您的登录密码以确认注销账号：</p>
        <el-input
          v-model="deletePassword"
          type="password"
          placeholder="请输入登录密码"
          show-password
        />
      </div>
      <template #footer>
        <el-button @click="showDeleteDialog = false">取消</el-button>
        <el-button type="danger" :loading="deleteLoading" @click="confirmDeleteAccount">
          确认注销
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, inject } from 'vue'
import { useRouter } from 'vue-router'
import { UserFilled, WarningFilled } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { userApi } from '../api/api'

const router = useRouter()
const updateUser = inject('updateUser')

const activeTab = ref('basic')
const userForm = ref({
  id: null,
  username: '',
  nickname: ''
})

const passwordForm = ref({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const showDeleteDialog = ref(false)
const deletePassword = ref('')
const deleteLoading = ref(false)

onMounted(() => {
  const userStr = localStorage.getItem('user')
  if (userStr) {
    const user = JSON.parse(userStr)
    userForm.value = {
      id: user.id,
      username: user.username,
      nickname: user.nickname || ''
    }
  } else {
    router.push('/login')
  }
})

const saveProfile = async () => {
  if (!userForm.value.nickname) {
    ElMessage.warning('请输入昵称')
    return
  }
  try {
    await userApi.update({
      id: userForm.value.id,
      nickname: userForm.value.nickname
    })
    const userStr = localStorage.getItem('user')
    if (userStr) {
      const user = JSON.parse(userStr)
      user.nickname = userForm.value.nickname
      localStorage.setItem('user', JSON.stringify(user))
      if (updateUser) {
        updateUser(user)
      }
    }
    ElMessage.success('修改成功')
  } catch (error) {
    ElMessage.error('修改失败')
  }
}

const changePassword = async () => {
  if (!passwordForm.value.oldPassword) {
    ElMessage.warning('请输入旧密码')
    return
  }
  if (!passwordForm.value.newPassword) {
    ElMessage.warning('请输入新密码')
    return
  }
  if (passwordForm.value.newPassword !== passwordForm.value.confirmPassword) {
    ElMessage.warning('两次输入的密码不一致')
    return
  }
  try {
    await userApi.changePassword({
      id: userForm.value.id,
      oldPassword: passwordForm.value.oldPassword,
      newPassword: passwordForm.value.newPassword
    })
    ElMessage.success('密码修改成功，请重新登录')
    localStorage.removeItem('user')
    router.push('/login')
  } catch (error) {
    ElMessage.error('密码修改失败，旧密码不正确')
  }
}

const confirmDeleteAccount = async () => {
  if (!deletePassword.value) {
    ElMessage.warning('请输入登录密码')
    return
  }
  try {
    await ElMessageBox.confirm(
      '您确定要永久删除账号吗？此操作不可恢复，所有数据将被清除！',
      '最终确认',
      {
        confirmButtonText: '我已知晓，确认注销',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
  } catch {
    return
  }

  deleteLoading.value = true
  try {
    await userApi.deleteAccount({
      id: userForm.value.id,
      password: deletePassword.value
    })
    ElMessage.success('账号已注销')
    localStorage.clear()
    if (updateUser) {
      updateUser(null)
    }
    setTimeout(() => {
      window.location.href = './#/login'
    }, 1500)
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '注销失败，密码不正确')
  } finally {
    deleteLoading.value = false
  }
}
</script>

<style scoped>
.profile-container {
  max-width: 600px;
  margin: 0 auto;
  padding: 20px;
}

.profile-header {
  background: linear-gradient(135deg, #B8A0C4 0%, #6BC46B 100%);
  border-radius: 16px;
  padding: 30px;
  margin-bottom: 20px;
}

.avatar-wrapper {
  display: flex;
  align-items: center;
  gap: 20px;
}

.avatar {
  width: 80px;
  height: 80px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.3);
  display: flex;
  align-items: center;
  justify-content: center;
}

.avatar-icon {
  font-size: 40px;
  color: #fff;
}

.user-basic h2 {
  color: #fff;
  margin: 0 0 8px 0;
  font-size: 24px;
}

.username-text {
  color: rgba(255, 255, 255, 0.8);
  margin: 0;
  font-size: 14px;
}

.profile-content {
  background: #fff;
  border-radius: 16px;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
}

.profile-tabs {
  border: none;
}

.profile-form {
  padding-top: 20px;
}

.security-section {
  padding-top: 20px;
}

.security-warning {
  display: flex;
  gap: 15px;
  padding: 20px;
  background: #fef0f0;
  border-radius: 12px;
  margin-bottom: 20px;
  border: 1px solid #fde2e2;
}

.warning-icon {
  font-size: 28px;
  color: #f56c6c;
  flex-shrink: 0;
}

.warning-text h3 {
  margin: 0 0 8px 0;
  color: #f56c6c;
  font-size: 16px;
}

.warning-text p {
  margin: 0;
  color: #909399;
  font-size: 13px;
  line-height: 1.6;
}

.delete-dialog-content {
  padding: 10px 0;
}

.delete-tip {
  margin: 15px 0 10px 0;
  color: #606266;
  font-size: 14px;
}
</style>
