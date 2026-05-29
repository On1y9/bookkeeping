<script setup>
import { ref } from 'vue'
import { request } from '../../utils/request.js'

const isLogin = ref(true)
const username = ref('')
const password = ref('')
const confirmPwd = ref('')

const handleSubmit = async () => {
  if (!username.value || !password.value) {
    uni.showToast({ title: '请输入用户名和密码', icon: 'none' })
    return
  }

  if (!isLogin.value && password.value !== confirmPwd.value) {
    uni.showToast({ title: '两次密码不一致', icon: 'none' })
    return
  }

  const url = isLogin.value ? '/api/login' : '/api/register'
  const data = { username: username.value, password: password.value }
  const res = await request({ url, method: 'POST', data })

  if (res.success) {
    if (isLogin.value) {
      uni.setStorageSync('token', res.token)
      uni.setStorageSync('role', res.role || 'user')
      uni.showToast({ title: '登录成功', icon: 'success' })
      setTimeout(() => { uni.switchTab({ url: '/pages/dashboard/dashboard' }) }, 500)
    } else {
      uni.showToast({ title: '注册成功，请登录', icon: 'success' })
      isLogin.value = true
      password.value = ''
      confirmPwd.value = ''
    }
  } else {
    uni.showToast({ title: res.message, icon: 'none' })
  }
}

const toggleMode = () => {
  isLogin.value = !isLogin.value
  username.value = ''
  password.value = ''
  confirmPwd.value = ''
}
</script>

<template>
  <view class="container">
    <view class="title">{{ isLogin ? '欢迎使用个人财务管理系统' : '注册新用户' }}</view>
    <view class="form">
      <input class="input" v-model="username" placeholder="请输入用户名" />
      <input class="input" v-model="password" placeholder="请输入密码" password />
      <input v-if="!isLogin" class="input" v-model="confirmPwd" placeholder="请再次输入密码" password />
      <button class="btn" @click="handleSubmit">{{ isLogin ? '登录' : '注册' }}</button>
    </view>
    <view class="link" @click="toggleMode">
      <text>{{ isLogin ? '没有账号？去注册' : '已有账号？去登录' }}</text>
    </view>
  </view>
</template>

<style>
.container { padding: 60rpx 40rpx; }
.title { text-align: center; font-size: 48rpx; font-weight: bold; margin: 80rpx 0 60rpx; }
.form { padding: 0 20rpx; }
.input {
  border: 1px solid #ddd; border-radius: 8rpx; height: 88rpx;
  padding: 0 20rpx; margin-bottom: 30rpx; font-size: 28rpx;
}
.btn { background-color: #409eff; color: #fff; border-radius: 8rpx; height: 88rpx; line-height: 88rpx; font-size: 32rpx; margin-top: 20rpx; }
.link { text-align: center; margin-top: 40rpx; font-size: 26rpx; color: #409eff; }
</style>
