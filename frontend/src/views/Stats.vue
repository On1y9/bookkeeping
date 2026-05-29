<script setup>
import { ref, onMounted, computed } from 'vue'
import * as echarts from 'echarts'
import axios from 'axios'

const pieChartRef = ref(null)
const barChartRef = ref(null)
let pieChart = null
let barChart = null

const now = new Date()
const selectedMonth = ref(now.toISOString().slice(0, 7))

const monthStart = computed(() => selectedMonth.value + '-01')
const monthEnd = computed(() => {
  const [y, m] = selectedMonth.value.split('-').map(Number)
  const lastDay = new Date(y, m, 0).getDate()
  return selectedMonth.value + '-' + String(lastDay).padStart(2, '0')
})

const loadCharts = async () => {
  const res = await axios.get('/api/stats', {
    params: { startDate: monthStart.value, endDate: monthEnd.value }
  })
  const data = res.data

  if (pieChart) {
    pieChart.setOption({
      series: [{
        data: data.categoryData.map(item => ({ name: item.category, value: item.total }))
      }]
    })
  }

  if (barChart) {
    barChart.setOption({
      series: [{
        data: [
          { value: data.totalIncome || 0, itemStyle: { color: '#67c23a' } },
          { value: data.totalExpense || 0, itemStyle: { color: '#f56c6c' } }
        ]
      }]
    })
  }
}

onMounted(() => {
  if (pieChartRef.value) {
    pieChart = echarts.init(pieChartRef.value)
    pieChart.setOption({
      title: { text: '支出分类占比', left: 'center' },
      tooltip: { trigger: 'item' },
      series: [{ type: 'pie', radius: '60%', data: [] }]
    })
  }

  if (barChartRef.value) {
    barChart = echarts.init(barChartRef.value)
    barChart.setOption({
      title: { text: '收支对比', left: 'center' },
      tooltip: { trigger: 'axis' },
      xAxis: { type: 'category', data: ['收入', '支出'] },
      yAxis: { type: 'value' },
      series: [{ type: 'bar', data: [] }]
    })
  }

  loadCharts()
})
</script>

<template>
  <div>
    <div class="page-top">
      <h2>统计报表</h2>
      <el-date-picker
        v-model="selectedMonth"
        type="month"
        value-format="YYYY-MM"
        placeholder="选择月份"
        @change="loadCharts"
      />
    </div>
    <div class="charts-container">
      <div class="chart-box">
        <div ref="pieChartRef" style="width: 100%; height: 400px;"></div>
      </div>
      <div class="chart-box">
        <div ref="barChartRef" style="width: 100%; height: 400px;"></div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.page-top { display: flex; justify-content: space-between; align-items: center; }
.charts-container { display: flex; gap: 20px; margin-top: 20px; }
.chart-box { flex: 1; background: #fff; padding: 20px; border-radius: 8px; box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1); }
</style>
