<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import axios from 'axios'
import { DataBoard, List, DataAnalysis, AlarmClock, Lock, SwitchButton, Moon, UserFilled } from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()

const isAdmin = computed(() => localStorage.getItem('role') === 'admin')
const isDark = ref(false)

onMounted(() => {
  isDark.value = localStorage.getItem('darkMode') === 'true'
  if (isDark.value) {
    document.documentElement.classList.add('dark')
  }
})

const toggleDark = () => {
  isDark.value = !isDark.value
  localStorage.setItem('darkMode', isDark.value)
  if (isDark.value) {
    document.documentElement.classList.add('dark')
  } else {
    document.documentElement.classList.remove('dark')
  }
}

const menuBgColor = computed(() => isDark.value ? '#1a1a2e' : '#304156')

const activeMenu = computed(() => route.path.split('/').pop() || 'dashboard')

const handleMenuSelect = (index) => {
  router.push('/home/' + index)
}

const handleLogout = () => {
  localStorage.removeItem('token')
  localStorage.removeItem('role')
  router.push('/login')
}

const pwdDialogVisible = ref(false)
const pwdForm = ref({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const handleChangePassword = async () => {
  if (pwdForm.value.newPassword !== pwdForm.value.confirmPassword) {
    alert('两次输入的新密码不一致')
    return
  }
  const res = await axios.put('/api/user/password', {
    oldPassword: pwdForm.value.oldPassword,
    newPassword: pwdForm.value.newPassword
  })
  if (res.data.success) {
    alert('密码修改成功，请重新登录')
    localStorage.removeItem('token')
    router.push('/login')
  } else {
    alert(res.data.message)
  }
}
</script>

<template>
  <el-container class="layout-container">
    <!-- 左侧菜单 -->
    <el-aside width="200px" class="sidebar">
      <div class="logo">记账系统</div>
      <el-menu
        :default-active="activeMenu"
        :background-color="menuBgColor"
        text-color="#bfcbd9"
        active-text-color="#409eff"
        @select="handleMenuSelect"
      >
        <el-menu-item index="dashboard">
          <el-icon><DataBoard /></el-icon>
          <span>仪表盘</span>
        </el-menu-item>
        <el-menu-item index="bills">
          <el-icon><List /></el-icon>
          <span>账单管理</span>
        </el-menu-item>
        <el-menu-item index="reminders">
          <el-icon><AlarmClock /></el-icon>
          <span>备忘录</span>
        </el-menu-item>
        <el-menu-item v-if="isAdmin" index="admin">
          <el-icon><UserFilled /></el-icon>
          <span>用户管理</span>
        </el-menu-item>
        <el-menu-item index="stats">
          <el-icon><DataAnalysis /></el-icon>
          <span>统计报表</span>
        </el-menu-item>
      </el-menu>
      <div class="bottom-actions">
        <div class="action-item" @click="toggleDark">
          <el-icon><Moon /></el-icon>
          <span>{{ isDark ? '浅色模式' : '深色模式' }}</span>
        </div>
        <div class="pwd-area" @click="pwdDialogVisible = true">
          <el-icon><Lock /></el-icon>
          <span>修改密码</span>
        </div>
        <div class="logout-area" @click="handleLogout">
          <el-icon><SwitchButton /></el-icon>
          <span>退出登录</span>
        </div>
      </div>
    </el-aside>

    <!-- 右侧内容 -->
    <el-main class="main-content">
      <router-view />
    </el-main>
  </el-container>

  <!-- 修改密码弹窗 -->
  <el-dialog v-model="pwdDialogVisible" title="修改密码" width="400px">
    <el-form :model="pwdForm" label-width="80px">
      <el-form-item label="旧密码">
        <el-input v-model="pwdForm.oldPassword" type="password" placeholder="请输入旧密码" />
      </el-form-item>
      <el-form-item label="新密码">
        <el-input v-model="pwdForm.newPassword" type="password" placeholder="请输入新密码" />
      </el-form-item>
      <el-form-item label="确认密码">
        <el-input v-model="pwdForm.confirmPassword" type="password" placeholder="再次输入新密码" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="pwdDialogVisible = false">取消</el-button>
      <el-button type="primary" @click="handleChangePassword">确定</el-button>
    </template>
  </el-dialog>
</template>

<style scoped>
.layout-container {
  height: 100vh;
}
.sidebar {
  background-color: #304156;
  display: flex;
  flex-direction: column;
  height: 100vh;
}
.logo {
  height: 60px;
  line-height: 60px;
  text-align: center;
  color: #fff;
  font-size: 18px;
  font-weight: bold;
}
.bottom-actions {
  position: absolute;
  bottom: 0;
  width: 200px;
}
.action-item, .pwd-area, .logout-area {
  height: 50px;
  line-height: 50px;
  text-align: center;
  color: #bfcbd9;
  cursor: pointer;
  border-top: 1px solid rgba(255, 255, 255, 0.1);
}
.action-item:hover, .pwd-area:hover, .logout-area:hover {
  color: #fff;
}
.main-content {
  padding: 20px;
  background-color: #f0f2f5;
}
</style>
