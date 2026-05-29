<script setup>
import { ref, onMounted } from 'vue'
import { request } from '../../utils/request.js'

const editId = ref(null)
const isEdit = ref(false)

const form = ref({
  type: '支出',
  category: '',
  amount: '',
  date: '',
  note: ''
})

const typeOptions = ['收入', '支出']
const categoryOptions = ['餐饮', '交通', '购物', '娱乐', '工资', '其他']

onMounted(() => {
  const pages = getCurrentPages()
  const current = pages[pages.length - 1]
  if (current.options && current.options.id) {
    editId.value = current.options.id
    isEdit.value = true
    uni.setNavigationBarTitle({ title: '编辑账单' })
    loadBill(current.options.id)
  }
})

const loadBill = async (id) => {
  // 从列表缓存中找数据（简化方案）
  // 实际项目中应该调 GET /api/bills/:id
  const res = await request({ url: '/api/bills', data: { size: 100 } })
  const bill = res.list.find(item => item.id === Number(id))
  if (bill) {
    form.value = {
      type: bill.type,
      category: bill.category,
      amount: String(bill.amount),
      date: bill.date,
      note: bill.note
    }
  }
}

const handleTypeChange = (e) => {
  form.value.type = typeOptions[e.detail.value]
}

const handleCategoryChange = (e) => {
  form.value.category = categoryOptions[e.detail.value]
}

const handleDateChange = (e) => {
  form.value.date = e.detail.value
}

const handleSubmit = async () => {
  if (!form.value.category) { uni.showToast({ title: '请选择分类', icon: 'none' }); return }
  if (!form.value.amount) { uni.showToast({ title: '请输入金额', icon: 'none' }); return }
  if (!form.value.date) { uni.showToast({ title: '请选择日期', icon: 'none' }); return }

  const data = {
    type: form.value.type,
    category: form.value.category,
    amount: parseFloat(form.value.amount),
    date: form.value.date,
    note: form.value.note
  }

  if (isEdit.value) {
    await request({ url: '/api/bills', method: 'PUT', data: { ...data, id: Number(editId.value) } })
  } else {
    await request({ url: '/api/bills', method: 'POST', data })
  }

  // 直接拿到列表页实例，调用其刷新方法
  const pages = getCurrentPages()
  const billsPage = pages[pages.length - 2]
  if (billsPage && billsPage.$vm && billsPage.$vm.fetchBills) {
    await billsPage.$vm.fetchBills()
  }

  uni.navigateBack()
}
</script>

<template>
  <view class="container">
    <view class="form-item">
      <view class="label">类型</view>
      <picker :value="typeOptions.indexOf(form.type)" :range="typeOptions" @change="handleTypeChange">
        <view class="picker-val">{{ form.type }}</view>
      </picker>
    </view>

    <view class="form-item">
      <view class="label">分类</view>
      <picker :value="categoryOptions.indexOf(form.category)" :range="categoryOptions" @change="handleCategoryChange">
        <view class="picker-val">{{ form.category || '请选择分类' }}</view>
      </picker>
    </view>

    <view class="form-item">
      <view class="label">金额</view>
      <input class="input" v-model="form.amount" type="digit" placeholder="请输入金额" />
    </view>

    <view class="form-item">
      <view class="label">日期</view>
      <picker mode="date" :value="form.date" @change="handleDateChange">
        <view class="picker-val">{{ form.date || '请选择日期' }}</view>
      </picker>
    </view>

    <view class="form-item">
      <view class="label">备注</view>
      <input class="input" v-model="form.note" placeholder="备注（可选）" />
    </view>

    <button class="submit-btn" @click="handleSubmit">{{ isEdit ? '保存修改' : '添加账单' }}</button>
  </view>
</template>

<style>
.container { padding: 30rpx; }
.form-item {
  background: #fff; border-radius: 16rpx; padding: 30rpx;
  margin-bottom: 20rpx; box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.06);
}
.label { font-size: 26rpx; color: #999; margin-bottom: 16rpx; }
.picker-val { font-size: 30rpx; color: #333; padding: 10rpx 0; }
.input { border: 1px solid #eee; border-radius: 8rpx; height: 80rpx; padding: 0 20rpx; font-size: 30rpx; }
.submit-btn { background: #409eff; color: #fff; border-radius: 12rpx; height: 88rpx; line-height: 88rpx; font-size: 32rpx; margin-top: 40rpx; }
</style>
