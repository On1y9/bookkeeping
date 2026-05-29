<script setup>
import { ref, onMounted, computed, watch } from 'vue'
import axios from 'axios'
import { AlarmClock } from '@element-plus/icons-vue'

const summary = ref({ totalIncome: 0, totalExpense: 0 })
const budget = ref(0)
const upcomingReminders = ref([])
const budgetDialogVisible = ref(false)
const budgetAmount = ref(0)

const now = new Date()
const selectedMonth = ref(now.toISOString().slice(0, 7))

const monthStart = computed(() => selectedMonth.value + '-01')
const monthEnd = computed(() => {
  const [y, m] = selectedMonth.value.split('-').map(Number)
  const lastDay = new Date(y, m, 0).getDate()
  return selectedMonth.value + '-' + String(lastDay).padStart(2, '0')
})

const balance = computed(() => summary.value.totalIncome - summary.value.totalExpense)

const budgetPercent = computed(() => {
  if (budget.value === 0) return 0
  return Math.round((summary.value.totalExpense / budget.value) * 100)
})

const budgetStatus = computed(() => {
  const pct = budgetPercent.value
  if (pct >= 100) return 'exception'
  if (pct >= 80) return 'warning'
  return 'success'
})

const loadData = async () => {
  const [statsRes, budgetRes, reminderRes] = await Promise.all([
    axios.get('/api/stats', { params: { startDate: monthStart.value, endDate: monthEnd.value } }),
    axios.get('/api/budget', { params: { month: selectedMonth.value } }),
    axios.get('/api/reminders/upcoming')
  ])
  summary.value = statsRes.data
  budget.value = budgetRes.data.amount || 0
  upcomingReminders.value = reminderRes.data
}

watch(selectedMonth, () => { loadData() })

const openBudgetDialog = () => {
  budgetAmount.value = budget.value
  budgetDialogVisible.value = true
}

const saveBudget = async () => {
  await axios.put('/api/budget', { month: selectedMonth.value, amount: budgetAmount.value })
  budget.value = budgetAmount.value
  budgetDialogVisible.value = false
}

onMounted(() => { loadData() })
</script>

<template>
  <div>
    <div class="page-top">
      <h2>仪表盘</h2>
      <el-date-picker
        v-model="selectedMonth"
        type="month"
        value-format="YYYY-MM"
        placeholder="选择月份"
      />
    </div>
    <div class="cards-row">
      <div class="card income-card">
        <div class="card-label">收入</div>
        <div class="card-value income">+{{ summary.totalIncome || 0 }}</div>
      </div>
      <div class="card expense-card">
        <div class="card-label">支出</div>
        <div class="card-value expense">-{{ summary.totalExpense || 0 }}</div>
      </div>
      <div class="card balance-card">
        <div class="card-label">结余</div>
        <div class="card-value" :class="balance >= 0 ? 'income' : 'expense'">
          {{ balance >= 0 ? '+' : '' }}{{ balance.toFixed(2) }}
        </div>
      </div>
    </div>

    <div class="budget-section">
      <div class="budget-header">
        <h3>预算使用情况 ({{ selectedMonth }})</h3>
        <el-button type="primary" size="small" @click="openBudgetDialog">设置预算</el-button>
      </div>
      <div class="budget-body">
        <div class="budget-info">
          <span>已支出：<b class="expense">-{{ summary.totalExpense || 0 }}</b></span>
          <span>预算：<b>{{ budget || 0 }}</b></span>
          <span :class="budgetPercent >= 100 ? 'expense' : 'income'">
            使用率：{{ budgetPercent }}%
          </span>
        </div>
        <el-progress :percentage="Math.min(budgetPercent, 100)" :status="budgetStatus" :stroke-width="20" />
        <p v-if="budgetPercent >= 100" class="warning-text">本月支出已超出预算！</p>
      </div>
    </div>

    <el-dialog v-model="budgetDialogVisible" title="设置月度预算" width="400px">
      <el-form label-width="80px">
        <el-form-item label="月份">
          <el-input :model-value="selectedMonth" disabled />
        </el-form-item>
        <el-form-item label="预算金额">
          <el-input-number v-model="budgetAmount" :min="0" :precision="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="budgetDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveBudget">保存</el-button>
      </template>
    </el-dialog>

    <div v-if="upcomingReminders.length > 0" class="reminder-section">
      <h3>即将到期的提醒</h3>
      <div v-for="item in upcomingReminders" :key="item.id" class="reminder-item">
        <el-icon style="color: #e6a23c;"><AlarmClock /></el-icon>
        <span class="reminder-title">{{ item.title }}</span>
        <span class="reminder-date">{{ item.remindDate }}</span>
      </div>
    </div>
  </div>
</template>

<style scoped>
.page-top { display: flex; justify-content: space-between; align-items: center; }
.cards-row { display: flex; gap: 20px; margin-top: 20px; }
.card { flex: 1; background: #fff; padding: 30px; border-radius: 8px; box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1); text-align: center; }
.card-label { font-size: 14px; color: #999; margin-bottom: 15px; }
.card-value { font-size: 32px; font-weight: bold; }
.income { color: #67c23a; }
.expense { color: #f56c6c; }
.income-card { border-top: 4px solid #67c23a; }
.expense-card { border-top: 4px solid #f56c6c; }
.balance-card { border-top: 4px solid #409eff; }
.budget-section { margin-top: 20px; background: #fff; padding: 20px; border-radius: 8px; box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1); }
.budget-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 15px; }
.budget-header h3 { margin: 0; }
.budget-info { display: flex; gap: 30px; margin-bottom: 15px; }
.warning-text { color: #f56c6c; margin-top: 10px; }
.reminder-section { margin-top: 20px; background: #fff; padding: 20px; border-radius: 8px; box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1); }
.reminder-item { display: flex; align-items: center; gap: 10px; padding: 10px 0; border-bottom: 1px solid #eee; }
.reminder-title { flex: 1; }
.reminder-date { color: #999; font-size: 13px; }
</style>
