<script setup>
import { ref } from 'vue'
import { request } from '../../utils/request.js'

const oldPwd = ref('')
const newPwd = ref('')
const confirmPwd = ref('')

const handleSubmit = async () => {
  if (!oldPwd.value) { uni.showToast({ title: '请输入旧密码', icon: 'none' }); return }
  if (!newPwd.value) { uni.showToast({ title: '请输入新密码', icon: 'none' }); return }
  if (newPwd.value !== confirmPwd.value) { uni.showToast({ title: '两次密码不一致', icon: 'none' }); return }

  const res = await request({
    url: '/api/user/password',
    method: 'PUT',
    data: { oldPassword: oldPwd.value, newPassword: newPwd.value }
  })

  uni.showToast({ title: res.message, icon: res.success ? 'success' : 'none' })
  if (res.success) {
    setTimeout(() => { uni.navigateBack() }, 1000)
  }
}
</script>

<template>
  <view class="container">
    <view class="form-item">
      <view class="label">旧密码</view>
      <input class="input" v-model="oldPwd" password placeholder="请输入旧密码" />
    </view>
    <view class="form-item">
      <view class="label">新密码</view>
      <input class="input" v-model="newPwd" password placeholder="请输入新密码" />
    </view>
    <view class="form-item">
      <view class="label">确认密码</view>
      <input class="input" v-model="confirmPwd" password placeholder="再次输入新密码" />
    </view>
    <button class="submit-btn" @click="handleSubmit">确认修改</button>
  </view>
</template>

<style>
.container { padding: 30rpx; }
.form-item {
  background: #fff; border-radius: 16rpx; padding: 30rpx;
  margin-bottom: 20rpx; box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.06);
}
.label { font-size: 26rpx; color: #999; margin-bottom: 16rpx; }
.input { border: 1px solid #eee; border-radius: 8rpx; height: 80rpx; padding: 0 20rpx; font-size: 30rpx; }
.submit-btn { background: #409eff; color: #fff; border-radius: 12rpx; height: 88rpx; line-height: 88rpx; font-size: 32rpx; margin-top: 40rpx; }
</style>
