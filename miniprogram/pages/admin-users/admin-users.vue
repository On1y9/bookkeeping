<script setup>
import { ref, onMounted } from 'vue'
import { request } from '../../utils/request.js'

const users = ref([])

const fetchUsers = async () => {
  const res = await request({ url: '/api/admin/users' })
  if (res.success) users.value = res.list
}

const handleDelete = (row) => {
  uni.showModal({
    title: '确认删除',
    content: '确定删除用户「' + row.username + '」吗？',
    success: async (res) => {
      if (res.confirm) {
        await request({ url: '/api/admin/users/' + row.id, method: 'DELETE' })
        fetchUsers()
      }
    }
  })
}

const handleToggleRole = (row) => {
  const newRole = row.role === 'admin' ? '普通用户' : '管理员'
  uni.showModal({
    title: '切换角色',
    content: '确定将「' + row.username + '」设为' + newRole + '吗？',
    success: async (res) => {
      if (res.confirm) {
        await request({ url: '/api/admin/users/' + row.id + '/role', method: 'PUT' })
        fetchUsers()
      }
    }
  })
}

onMounted(() => { fetchUsers() })
</script>

<template>
  <view class="container">
    <view class="title">用户管理</view>
    <view class="tip">管理员专用页面</view>

    <view v-for="user in users" :key="user.id" class="user-card">
      <view class="user-info">
        <view class="user-name">{{ user.username }}</view>
        <view class="user-role" :class="user.role === 'admin' ? 'admin' : 'normal'">
          {{ user.role === 'admin' ? '管理员' : '普通用户' }}
        </view>
      </view>
      <view class="user-actions">
        <view class="action-btn" @click="handleToggleRole(user)">切换角色</view>
        <view class="action-btn danger" @click="handleDelete(user)">删除</view>
      </view>
    </view>
  </view>
</template>

<style>
.container { padding: 30rpx; }
.title { font-size: 36rpx; font-weight: bold; }
.tip { font-size: 24rpx; color: #999; margin: 10rpx 0 30rpx; }
.user-card {
  background: #fff; border-radius: 16rpx; padding: 30rpx;
  display: flex; justify-content: space-between; align-items: center;
  margin-bottom: 16rpx; box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.06);
}
.user-info { display: flex; align-items: center; gap: 16rpx; }
.user-name { font-size: 30rpx; }
.user-role { font-size: 22rpx; padding: 6rpx 16rpx; border-radius: 6rpx; }
.user-role.admin { background: #fde2e2; color: #f56c6c; }
.user-role.normal { background: #e1f3e0; color: #67c23a; }
.user-actions { display: flex; gap: 16rpx; }
.action-btn { font-size: 26rpx; color: #409eff; }
.action-btn.danger { color: #f56c6c; }
</style>
