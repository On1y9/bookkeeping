<script setup>
import { ref } from 'vue'
import { request } from '../../utils/request.js'

const bills = ref([])
const loading = ref(false)
const showFilter = ref(false)

const filters = ref({ typeIndex: 0, categoryIndex: 0, startDate: '', endDate: '' })
const typeOptions = ['全部', '收入', '支出']
const categoryOptions = ['全部', '餐饮', '交通', '购物', '娱乐', '工资', '其他']

const typeMap = { '收入': 'success', '支出': 'danger' }

const fetchBills = async () => {
  if (loading.value) return
  loading.value = true
  try {
    const params = { page: 1, size: 50 }
    if (filters.value.typeIndex > 0) params.type = typeOptions[filters.value.typeIndex]
    if (filters.value.categoryIndex > 0) params.category = categoryOptions[filters.value.categoryIndex]
    if (filters.value.startDate) params.startDate = filters.value.startDate
    if (filters.value.endDate) params.endDate = filters.value.endDate

    const res = await request({ url: '/api/bills', data: params })
    bills.value = res.list
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  showFilter.value = false
  fetchBills()
}

const handleReset = () => {
  filters.value = { typeIndex: 0, categoryIndex: 0, startDate: '', endDate: '' }
  fetchBills()
}

const handleDelete = async (row) => {
  const res = await new Promise((resolve) => {
    uni.showModal({ title: '提示', content: '确定删除这条账单吗？', success: resolve })
  })
  if (res.confirm) {
    await request({ url: '/api/bills/' + row.id, method: 'DELETE' })
    fetchBills()
  }
}

defineExpose({ fetchBills })
fetchBills()
</script>

<template>
  <view class="container">
    <view class="header">
      <view class="title">账单管理</view>
      <view class="header-btns">
        <view class="filter-btn" @click="showFilter = !showFilter">筛选</view>
        <view class="add-btn" @click="uni.navigateTo({ url: '/pages/bill-form/bill-form' })">+ 新增</view>
      </view>
    </view>

    <!-- 筛选栏 -->
    <view v-if="showFilter" class="filter-bar">
      <view class="filter-row">
        <view class="filter-label">类型</view>
        <picker :value="filters.typeIndex" :range="typeOptions" @change="(e) => filters.typeIndex = e.detail.value">
          <view class="picker-val">{{ typeOptions[filters.typeIndex] }}</view>
        </picker>
      </view>
      <view class="filter-row">
        <view class="filter-label">分类</view>
        <picker :value="filters.categoryIndex" :range="categoryOptions" @change="(e) => filters.categoryIndex = e.detail.value">
          <view class="picker-val">{{ categoryOptions[filters.categoryIndex] }}</view>
        </picker>
      </view>
      <view class="filter-row">
        <view class="filter-label">开始日期</view>
        <picker mode="date" :value="filters.startDate" @change="(e) => filters.startDate = e.detail.value">
          <view class="picker-val">{{ filters.startDate || '不限' }}</view>
        </picker>
      </view>
      <view class="filter-row">
        <view class="filter-label">结束日期</view>
        <picker mode="date" :value="filters.endDate" @change="(e) => filters.endDate = e.detail.value">
          <view class="picker-val">{{ filters.endDate || '不限' }}</view>
        </picker>
      </view>
      <view class="filter-actions">
        <button class="search-btn" @click="handleSearch">搜索</button>
        <button class="reset-btn" @click="handleReset">重置</button>
      </view>
    </view>

    <view v-if="bills.length === 0" class="empty">暂无账单记录</view>

    <view v-for="item in bills" :key="item.id" class="bill-card">
      <view class="card-top">
        <view class="date">{{ item.date }}</view>
        <view class="type-tag" :class="typeMap[item.type]">{{ item.type }}</view>
      </view>
      <view class="card-mid">
        <view class="category">{{ item.category }}</view>
        <view class="amount" :class="item.type === '收入' ? 'income' : 'expense'">
          {{ item.type === '收入' ? '+' : '-' }}{{ item.amount }}
        </view>
      </view>
      <view class="card-note" v-if="item.note">{{ item.note }}</view>
      <view class="card-actions">
        <view class="action-btn" @click="uni.navigateTo({ url: '/pages/bill-form/bill-form?id=' + item.id })">编辑</view>
        <view class="action-btn danger" @click="handleDelete(item)">删除</view>
      </view>
    </view>
  </view>
</template>

<style>
.container { padding: 30rpx; }
.header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 30rpx; }
.title { font-size: 36rpx; font-weight: bold; }
.header-btns { display: flex; gap: 16rpx; }
.filter-btn { background: #fff; color: #409eff; padding: 12rpx 24rpx; border-radius: 8rpx; font-size: 26rpx; border: 1px solid #409eff; }
.add-btn { background: #409eff; color: #fff; padding: 12rpx 24rpx; border-radius: 8rpx; font-size: 26rpx; }
.filter-bar { background: #fff; border-radius: 16rpx; padding: 30rpx; margin-bottom: 20rpx; box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.06); }
.filter-row { display: flex; justify-content: space-between; align-items: center; padding: 16rpx 0; border-bottom: 1px solid #f5f5f5; }
.filter-label { font-size: 28rpx; color: #333; }
.picker-val { font-size: 28rpx; color: #999; }
.filter-actions { display: flex; gap: 20rpx; margin-top: 20rpx; }
.search-btn { flex: 1; background: #409eff; color: #fff; border-radius: 8rpx; height: 72rpx; line-height: 72rpx; font-size: 28rpx; }
.reset-btn { flex: 1; background: #f5f5f5; color: #666; border-radius: 8rpx; height: 72rpx; line-height: 72rpx; font-size: 28rpx; }
.empty { text-align: center; color: #999; margin-top: 200rpx; }
.bill-card { background: #fff; border-radius: 16rpx; padding: 30rpx; margin-bottom: 20rpx; box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.06); }
.card-top { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16rpx; }
.date { font-size: 26rpx; color: #999; }
.type-tag { font-size: 22rpx; padding: 4rpx 16rpx; border-radius: 6rpx; }
.type-tag.success { background: #e1f3e0; color: #67c23a; }
.type-tag.danger { background: #fde2e2; color: #f56c6c; }
.card-mid { display: flex; justify-content: space-between; align-items: center; margin-bottom: 10rpx; }
.category { font-size: 28rpx; color: #333; }
.amount { font-size: 36rpx; font-weight: bold; }
.income { color: #67c23a; }
.expense { color: #f56c6c; }
.card-note { font-size: 24rpx; color: #999; margin-bottom: 20rpx; }
.card-actions { display: flex; gap: 20rpx; border-top: 1px solid #f0f0f0; padding-top: 20rpx; }
.action-btn { font-size: 26rpx; color: #409eff; }
.action-btn.danger { color: #f56c6c; }
</style>
