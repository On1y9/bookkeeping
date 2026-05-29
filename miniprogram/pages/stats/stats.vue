<script setup>
import { ref, onMounted } from 'vue'
import { request } from '../../utils/request.js'

const currentMonth = new Date().toISOString().slice(0, 7)
const summary = ref({ totalIncome: 0, totalExpense: 0 })
const categoryList = ref([])

const lastDay = String(new Date(new Date().getFullYear(), new Date().getMonth() + 1, 0).getDate()).padStart(2, '0')

const getPercent = (val) => {
  if (categoryList.value.length === 0) return 0
  const max = Math.max(...categoryList.value.map(d => d.total))
  return max > 0 ? (val / max) * 100 : 0
}

onMounted(async () => {
  const data = await request({
    url: '/api/stats',
    data: { startDate: currentMonth + '-01', endDate: currentMonth + '-' + lastDay }
  })
  summary.value = data
  categoryList.value = data.categoryData || []
})
</script>

<template>
  <view class="container">
    <view class="title">统计报表</view>
    <view class="month-label">{{ currentMonth }}</view>

    <view class="cards-row">
      <view class="card income-card">
        <view class="card-label">收入</view>
        <view class="card-value income">+{{ summary.totalIncome || 0 }}</view>
      </view>
      <view class="card expense-card">
        <view class="card-label">支出</view>
        <view class="card-value expense">-{{ summary.totalExpense || 0 }}</view>
      </view>
    </view>

    <view class="section">
      <view class="section-title">支出分类占比</view>
      <view v-if="categoryList.length === 0" class="empty">暂无数据</view>
      <view v-for="item in categoryList" :key="item.category" class="category-row">
        <view class="cat-name">{{ item.category }}</view>
        <view class="cat-bar-bg">
          <view class="cat-bar-fill" :style="{ width: getPercent(item.total) + '%' }"></view>
        </view>
        <view class="cat-value">{{ item.total }}</view>
      </view>
    </view>
  </view>
</template>

<style>
.container { padding: 30rpx; }
.title { font-size: 36rpx; font-weight: bold; }
.month-label { font-size: 24rpx; color: #999; margin: 10rpx 0 30rpx; }
.cards-row { display: flex; gap: 20rpx; margin-bottom: 30rpx; }
.card { flex: 1; background: #fff; padding: 30rpx; border-radius: 16rpx; text-align: center; box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.06); }
.income-card { border-left: 8rpx solid #67c23a; }
.expense-card { border-left: 8rpx solid #f56c6c; }
.card-label { font-size: 24rpx; color: #999; margin-bottom: 12rpx; }
.card-value { font-size: 40rpx; font-weight: bold; }
.income { color: #67c23a; }
.expense { color: #f56c6c; }
.section { background: #fff; border-radius: 16rpx; padding: 30rpx; box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.06); }
.section-title { font-size: 30rpx; font-weight: bold; margin-bottom: 20rpx; }
.empty { color: #999; text-align: center; padding: 40rpx; }
.category-row { display: flex; align-items: center; gap: 16rpx; margin-bottom: 20rpx; }
.cat-name { font-size: 26rpx; width: 80rpx; color: #666; }
.cat-bar-bg { flex: 1; height: 24rpx; background: #f0f0f0; border-radius: 12rpx; overflow: hidden; }
.cat-bar-fill { height: 100%; background: #409eff; border-radius: 12rpx; min-width: 4rpx; }
.cat-value { font-size: 26rpx; color: #333; width: 100rpx; text-align: right; }
</style>
