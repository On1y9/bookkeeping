<script setup>
import { ref, onMounted } from 'vue'
import axios from 'axios'

const bills = ref([])
const page = ref(1)
const pageSize = ref(10)
const total = ref(0)

const filters = ref({
  type: '',
  category: '',
  dateRange: []
})

const fetchBills = async () => {
  const params = {}
  if (filters.value.type) params.type = filters.value.type
  if (filters.value.category) params.category = filters.value.category
  if (filters.value.dateRange && filters.value.dateRange.length === 2) {
    params.startDate = filters.value.dateRange[0]
    params.endDate = filters.value.dateRange[1]
  }
  params.page = page.value
  params.size = pageSize.value
  const res = await axios.get('/api/bills', { params })
  bills.value = res.data.list
  total.value = res.data.total
}

const handleSearch = () => {
  page.value = 1
  fetchBills()
}

const handleReset = () => {
  filters.value = { type: '', category: '', dateRange: [] }
  page.value = 1
  fetchBills()
}

const handlePageChange = (val) => {
  page.value = val
  fetchBills()
}

const handleSizeChange = (val) => {
  pageSize.value = val
  page.value = 1
  fetchBills()
}

onMounted(() => {
  fetchBills()
})

const dialogVisible = ref(false)
const isEdit = ref(false)
const editId = ref(null)
const billFormRef = ref(null)

const form = ref({
  type: '支出',
  category: '',
  amount: 0,
  date: '',
  note: ''
})

const formRules = {
  category: [{ required: true, message: '请选择分类', trigger: 'change' }],
  amount: [{ required: true, message: '请输入金额', trigger: 'blur' }],
  date: [{ required: true, message: '请选择日期', trigger: 'change' }]
}

const openAddDialog = () => {
  isEdit.value = false
  form.value = { type: '支出', category: '', amount: 0, date: '', note: '' }
  billFormRef.value?.clearValidate()
  dialogVisible.value = true
}

const openEditDialog = (row) => {
  isEdit.value = true
  editId.value = row.id
  form.value = {
    type: row.type,
    category: row.category,
    amount: row.amount,
    date: row.date,
    note: row.note
  }
  billFormRef.value?.clearValidate()
  dialogVisible.value = true
}

const handleSubmit = () => {
  billFormRef.value.validate(async (valid) => {
    if (!valid) return
    if (isEdit.value) {
      await axios.put('/api/bills', { ...form.value, id: editId.value })
    } else {
      await axios.post('/api/bills', form.value)
    }
    dialogVisible.value = false
    fetchBills()
  })
}

const handleDelete = async (row) => {
  if (window.confirm('确定删除这条账单吗？')) {
    await axios.delete('/api/bills/' + row.id)
    fetchBills()
  }
}
</script>

<template>
  <div>
    <div class="page-header">
      <h2>账单管理</h2>
      <el-button type="primary" @click="openAddDialog">新增账单</el-button>
    </div>

    <div class="filter-bar">
      <el-select v-model="filters.type" placeholder="全部类型" clearable style="width: 120px;">
        <el-option label="收入" value="收入" />
        <el-option label="支出" value="支出" />
      </el-select>
      <el-select v-model="filters.category" placeholder="全部分类" clearable style="width: 120px; margin-left: 10px;">
        <el-option label="餐饮" value="餐饮" />
        <el-option label="交通" value="交通" />
        <el-option label="购物" value="购物" />
        <el-option label="娱乐" value="娱乐" />
        <el-option label="工资" value="工资" />
        <el-option label="其他" value="其他" />
      </el-select>
      <el-date-picker
        v-model="filters.dateRange"
        type="daterange"
        range-separator="至"
        start-placeholder="开始日期"
        end-placeholder="结束日期"
        value-format="YYYY-MM-DD"
        style="margin-left: 10px;"
      />
      <el-button type="primary" @click="handleSearch" style="margin-left: 10px;">搜索</el-button>
      <el-button @click="handleReset">重置</el-button>
    </div>

    <el-table :data="bills" border stripe>
      <el-table-column prop="date" label="日期" width="120" />
      <el-table-column prop="type" label="类型" width="80">
        <template #default="scope">
          <el-tag :type="scope.row.type === '收入' ? 'success' : 'danger'">
            {{ scope.row.type }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="category" label="分类" width="100" />
      <el-table-column prop="amount" label="金额" width="120">
        <template #default="scope">
          <span :style="{ color: scope.row.type === '收入' ? '#67c23a' : '#f56c6c' }">
            {{ scope.row.type === '收入' ? '+' : '-' }}{{ scope.row.amount }}
          </span>
        </template>
      </el-table-column>
      <el-table-column prop="note" label="备注" />
      <el-table-column label="操作" width="140">
        <template #default="scope">
          <el-button size="small" @click="openEditDialog(scope.row)">编辑</el-button>
          <el-button size="small" type="danger" @click="handleDelete(scope.row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <div class="pagination-wrap">
      <el-pagination
        v-model:current-page="page"
        v-model:page-size="pageSize"
        :page-sizes="[5, 10, 20, 50]"
        :total="total"
        layout="total, sizes, prev, pager, next, jumper"
        @current-change="handlePageChange"
        @size-change="handleSizeChange"
      />
    </div>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑账单' : '新增账单'" width="500px">
      <el-form ref="billFormRef" :model="form" :rules="formRules" label-width="60px">
        <el-form-item label="类型">
          <el-select v-model="form.type">
            <el-option label="支出" value="支出" />
            <el-option label="收入" value="收入" />
          </el-select>
        </el-form-item>
        <el-form-item label="分类" prop="category">
          <el-select v-model="form.category" placeholder="请选择分类">
            <el-option label="餐饮" value="餐饮" />
            <el-option label="交通" value="交通" />
            <el-option label="购物" value="购物" />
            <el-option label="娱乐" value="娱乐" />
            <el-option label="工资" value="工资" />
            <el-option label="其他" value="其他" />
          </el-select>
        </el-form-item>
        <el-form-item label="金额" prop="amount">
          <el-input-number v-model="form.amount" :min="0" :precision="2" />
        </el-form-item>
        <el-form-item label="日期" prop="date">
          <el-date-picker v-model="form.date" type="date" value-format="YYYY-MM-DD" placeholder="选择日期" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.note" placeholder="备注信息（可选）" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.filter-bar {
  display: flex;
  align-items: center;
  margin-bottom: 20px;
  padding: 15px;
  background: #fff;
  border-radius: 8px;
}
.pagination-wrap {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
}
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}
</style>
