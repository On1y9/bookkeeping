<script setup>
import { ref } from 'vue'
import { request } from '../../utils/request.js'

const role = uni.getStorageSync('role') || 'user'
const roleText = role === 'admin' ? '管理员' : '普通用户'

const handleLogout = () => {
  uni.showModal({
    title: '提示',
    content: '确定退出登录吗？',
    success: (res) => {
      if (res.confirm) {
        uni.removeStorageSync('token')
        uni.removeStorageSync('role')
        uni.reLaunch({ url: '/pages/login/login' })
      }
    }
  })
}
</script>

<template>
  <view class="container">
    <view class="user-card">
      <view class="avatar">👤</view>
      <view class="user-info">
        <view class="username">当前用户</view>
        <view class="role">{{ roleText }}</view>
      </view>
    </view>

    <view class="menu-list">
      <view v-if="role === 'admin'" class="menu-item" @click="uni.navigateTo({ url: '/pages/admin-users/admin-users' })">
        <view class="menu-text">用户管理</view>
        <view class="menu-arrow">›</view>
      </view>
      <view class="menu-item" @click="uni.navigateTo({ url: '/pages/change-pwd/change-pwd' })">
        <view class="menu-text">修改密码</view>
        <view class="menu-arrow">›</view>
      </view>
    </view>

    <button class="logout-btn" @click="handleLogout">退出登录</button>
  </view>
</template>

<style>
.container { padding: 30rpx; }
.user-card {
  background: #fff; border-radius: 16rpx; padding: 40rpx;
  display: flex; align-items: center; gap: 30rpx;
  margin-bottom: 30rpx; box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.06);
}
.avatar { font-size: 80rpx; }
.username { font-size: 32rpx; font-weight: bold; }
.role { font-size: 24rpx; color: #999; margin-top: 8rpx; }
.menu-list { background: #fff; border-radius: 16rpx; overflow: hidden; box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.06); }
.menu-item {
  display: flex; justify-content: space-between; align-items: center;
  padding: 30rpx; border-bottom: 1px solid #f5f5f5;
}
.menu-text { font-size: 30rpx; }
.menu-arrow { font-size: 36rpx; color: #ccc; }
.logout-btn {
  margin-top: 60rpx; background: #f56c6c; color: #fff;
  border-radius: 12rpx; height: 88rpx; line-height: 88rpx; font-size: 32rpx;
}
</style>
