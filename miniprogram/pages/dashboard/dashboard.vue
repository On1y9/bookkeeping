<script setup>
import { ref, computed, onMounted } from 'vue'
import { request } from '../../utils/request.js'

const summary = ref({ totalIncome: 0, totalExpense: 0 })
const budget = ref(0)
const showBudgetDialog = ref(false)
const budgetInput = ref(0)

const currentMonth = new Date().toISOString().slice(0, 7)
const lastDay = String(new Date(new Date().getFullYear(), new Date().getMonth() + 1, 0).getDate()).padStart(2, '0')
const monthStart = currentMonth + '-01'
const monthEnd = currentMonth + '-' + lastDay

const balance = computed(() => summary.value.totalIncome - summary.value.totalExpense)

const budgetPercent = computed(() => {
  if (!budget.value) return 0
  return Math.min(Math.round((summary.value.totalExpense / budget.value) * 100), 100)
})

const budgetColor = computed(() => {
  if (budgetPercent.value >= 100) return '#f56c6c'
  if (budgetPercent.value >= 80) return '#e6a23c'
  return '#67c23a'
})

const loadData = async () => {
  const [statsRes, budgetRes] = await Promise.all([
    request({ url: '/api/stats', data: { startDate: monthStart, endDate: monthEnd } }),
    request({ url: '/api/budget', data: { month: currentMonth } })
  ])
  summary.value = statsRes
  budget.value = budgetRes.amount || 0
}

const openBudgetDialog = () => {
  budgetInput.value = budget.value
  showBudgetDialog.value = true
}

const saveBudget = async () => {
  await request({
    url: '/api/budget',
    method: 'PUT',
    data: { month: currentMonth, amount: budgetInput.value }
  })
  budget.value = budgetInput.value
  showBudgetDialog.value = false
}

onMounted(() => { loadData() })
</script>

<template>
  <view class="container">
    <view class="month-label">{{ currentMonth }} 月度概览</view>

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

    <view class="card balance-card">
      <view class="card-label">本月结余</view>
      <view class="card-value" :class="balance >= 0 ? 'income' : 'expense'">
        {{ balance >= 0 ? '+' : '' }}{{ balance.toFixed(2) }}
      </view>
    </view>

    <!-- 预算 -->
    <view class="budget-section">
      <view class="budget-header">
        <view class="section-title">预算使用</view>
        <view class="set-btn" @click="openBudgetDialog">设置预算</view>
      </view>
      <view class="budget-info">
        <text>已支出 <text class="expense">-{{ summary.totalExpense || 0 }}</text></text>
        <text>预算 <text>{{ budget || 0 }}</text></text>
        <text :style="{ color: budgetColor }">{{ budgetPercent }}%</text>
      </view>
      <view class="progress-bar">
        <view class="progress-fill" :style="{ width: budgetPercent + '%', backgroundColor: budgetColor }"></view>
      </view>
      <view v-if="budgetPercent >= 100" class="warning">本月支出已超出预算！</view>
    </view>

    <!-- 预算弹窗 -->
    <view v-if="showBudgetDialog" class="modal-mask" @click="showBudgetDialog = false">
      <view class="modal-box" @click.stop>
        <view class="modal-title">设置月度预算</view>
        <view class="modal-body">
          <view class="modal-label">月份：{{ currentMonth }}</view>
          <view class="modal-label">预算金额</view>
          <input class="modal-input" v-model="budgetInput" type="digit" placeholder="请输入预算金额" />
        </view>
        <view class="modal-footer">
          <button class="modal-btn cancel" @click="showBudgetDialog = false">取消</button>
          <button class="modal-btn confirm" @click="saveBudget">保存</button>
        </view>
      </view>
    </view>
  </view>
</template>

<style>
.container { padding: 30rpx; }
.month-label { font-size: 28rpx; color: #999; margin-bottom: 30rpx; }
.cards-row { display: flex; gap: 20rpx; margin-bottom: 20rpx; }
.card { background: #fff; border-radius: 16rpx; padding: 40rpx 30rpx; box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.06); }
.income-card { flex: 1; border-left: 8rpx solid #67c23a; }
.expense-card { flex: 1; border-left: 8rpx solid #f56c6c; }
.balance-card { border-left: 8rpx solid #409eff; margin-bottom: 20rpx; }
.card-label { font-size: 24rpx; color: #999; margin-bottom: 20rpx; }
.card-value { font-size: 48rpx; font-weight: bold; }
.income { color: #67c23a; }
.expense { color: #f56c6c; }

.budget-section { background: #fff; border-radius: 16rpx; padding: 30rpx; box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.06); }
.budget-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20rpx; }
.section-title { font-size: 30rpx; font-weight: bold; }
.set-btn { font-size: 26rpx; color: #409eff; }
.budget-info { display: flex; gap: 30rpx; font-size: 26rpx; color: #666; margin-bottom: 16rpx; }
.progress-bar { height: 24rpx; background: #f0f0f0; border-radius: 12rpx; overflow: hidden; }
.progress-fill { height: 100%; border-radius: 12rpx; transition: width 0.3s; }
.warning { color: #f56c6c; font-size: 26rpx; margin-top: 12rpx; }

.modal-mask { position: fixed; top: 0; left: 0; right: 0; bottom: 0; background: rgba(0,0,0,0.5); display: flex; align-items: center; justify-content: center; z-index: 999; }
.modal-box { width: 600rpx; background: #fff; border-radius: 16rpx; overflow: hidden; }
.modal-title { font-size: 32rpx; font-weight: bold; padding: 30rpx; text-align: center; }
.modal-body { padding: 0 30rpx 30rpx; }
.modal-label { font-size: 26rpx; color: #666; margin-bottom: 16rpx; }
.modal-input { border: 1px solid #ddd; border-radius: 8rpx; height: 80rpx; padding: 0 20rpx; font-size: 30rpx; }
.modal-footer { display: flex; border-top: 1px solid #f0f0f0; }
.modal-btn { flex: 1; height: 88rpx; line-height: 88rpx; font-size: 30rpx; border-radius: 0; background: none; border: none; }
.modal-btn.cancel { color: #999; border-right: 1px solid #f0f0f0; }
.modal-btn.confirm { color: #409eff; }
</style>
