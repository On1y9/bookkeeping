<script setup>
import { ref, onMounted } from 'vue'
import axios from 'axios'

const reminders = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const editId = ref(null)

const form = ref({
  title: '',
  content: '',
  remindDate: ''
})

const fetchReminders = async () => {
  const res = await axios.get('/api/reminders')
  reminders.value = res.data
}

onMounted(() => { fetchReminders() })

const openAdd = () => {
  isEdit.value = false
  form.value = { title: '', content: '', remindDate: '' }
  dialogVisible.value = true
}

const openEdit = (row) => {
  isEdit.value = true
  editId.value = row.id
  form.value = {
    title: row.title,
    content: row.content,
    remindDate: row.remindDate
  }
  dialogVisible.value = true
}

const handleSubmit = async () => {
  if (isEdit.value) {
    await axios.put('/api/reminders', { ...form.value, id: editId.value })
  } else {
    await axios.post('/api/reminders', form.value)
  }
  dialogVisible.value = false
  fetchReminders()
}

const toggleDone = async (row) => {
  await axios.put('/api/reminders/' + row.id + '/toggle', { done: row.done ? 0 : 1 })
  fetchReminders()
}

const handleDelete = async (row) => {
  if (window.confirm('确定删除吗？')) {
    await axios.delete('/api/reminders/' + row.id)
    fetchReminders()
  }
}
</script>

<template>
  <div>
    <div class="page-header">
      <h2>备忘录</h2>
      <el-button type="primary" @click="openAdd">新增提醒</el-button>
    </div>

    <el-table :data="reminders" border stripe>
      <el-table-column prop="title" label="标题" width="150">
        <template #default="scope">
          <span :style="{ textDecoration: scope.row.done ? 'line-through' : 'none' }">
            {{ scope.row.title }}
          </span>
        </template>
      </el-table-column>
      <el-table-column prop="content" label="内容" />
      <el-table-column prop="remindDate" label="提醒日期" width="120" />
      <el-table-column label="状态" width="80">
        <template #default="scope">
          <el-tag :type="scope.row.done ? 'success' : 'warning'">
            {{ scope.row.done ? '已完成' : '待办' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200">
        <template #default="scope">
          <el-button size="small" @click="openEdit(scope.row)">编辑</el-button>
          <el-button size="small" :type="scope.row.done ? 'warning' : 'success'" @click="toggleDone(scope.row)">
            {{ scope.row.done ? '撤销' : '完成' }}
          </el-button>
          <el-button size="small" type="danger" @click="handleDelete(scope.row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑提醒' : '新增提醒'" width="450px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="标题">
          <el-input v-model="form.title" placeholder="请输入标题" />
        </el-form-item>
        <el-form-item label="内容">
          <el-input v-model="form.content" type="textarea" :rows="3" placeholder="备注内容（可选）" />
        </el-form-item>
        <el-form-item label="提醒日期">
          <el-date-picker v-model="form.remindDate" type="date" value-format="YYYY-MM-DD" placeholder="选择日期" />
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
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}
</style>
