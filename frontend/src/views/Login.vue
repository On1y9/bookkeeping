<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import axios from 'axios'

const router = useRouter()
const isLogin = ref(true)
const formRef = ref(null)

const form = reactive({
  username: '',
  password: '',
  confirmPassword: ''
})

const resetForm = () => {
  form.username = ''
  form.password = ''
  form.confirmPassword = ''
  formRef.value?.clearValidate()
}

onMounted(() => {
  resetForm()
})

// 确认密码校验函数
const validateConfirmPassword = (rule, value, callback) => {
  if (value === '') {
    callback(new Error('请再次输入密码'))
  } else if (value !== form.password) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

// 登录模式和注册模式用不同的校验规则
const loginRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const registerRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
  confirmPassword: [{ validator: validateConfirmPassword, trigger: 'blur' }]
}

const rules = computed(() => isLogin.value ? loginRules : registerRules)

const handleSubmit = () => {
  formRef.value.validate(async (valid) => {
    if (!valid) return

    const url = isLogin.value ? '/api/login' : '/api/register'
    const data = { username: form.username, password: form.password }
    const res = await axios.post(url, data)

    if (res.data.success) {
      if (isLogin.value) {
        localStorage.setItem('token', res.data.token)
        localStorage.setItem('role', res.data.role || 'user')
        router.push('/home')
      } else {
        alert('注册成功，请登录')
        isLogin.value = true
        form.password = ''
        form.confirmPassword = ''
      }
    } else {
      alert(res.data.message)
    }
  })
}

// 切换登录/注册时清空表单
const toggleMode = () => {
  isLogin.value = !isLogin.value
  form.username = ''
  form.password = ''
  form.confirmPassword = ''
  formRef.value?.clearValidate()
}
</script>

<template>
  <div class="login-container">
    <h2>{{ isLogin ? '欢迎使用个人财务管理系统' : '注册新用户' }}</h2>
    <el-form ref="formRef" :model="form" :rules="rules" label-width="80px" autocomplete="off">
      <el-form-item label="用户名" prop="username">
        <el-input v-model="form.username" placeholder="请输入用户名" autocomplete="off" />
      </el-form-item>
      <el-form-item label="密码" prop="password">
        <el-input v-model="form.password" type="password" placeholder="请输入密码" autocomplete="new-password" />
      </el-form-item>
      <el-form-item v-if="!isLogin" label="确认密码" prop="confirmPassword">
        <el-input v-model="form.confirmPassword" type="password" placeholder="请再次输入密码" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" class="login-btn" @click="handleSubmit">
          {{ isLogin ? '登录' : '注册' }}
        </el-button>
      </el-form-item>
      <el-form-item>
        <el-link type="primary" @click="toggleMode">
          {{ isLogin ? '没有账号？去注册' : '已有账号？去登录' }}
        </el-link>
      </el-form-item>
    </el-form>
  </div>
</template>

<style scoped>
.login-container {
  width: 400px;
  margin: 100px auto;
  padding: 30px;
  border: 1px solid #ddd;
  border-radius: 8px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
}
h2 {
  text-align: center;
  margin-bottom: 30px;
}
.login-btn {
  width: 100%;
}
</style>
