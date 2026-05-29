<script setup>
import { ref, onMounted } from 'vue'
import axios from 'axios'

const users = ref([])

onMounted(async () => {
  const res = await axios.get('/api/admin/users')
  if (res.data.success) {
    users.value = res.data.list
  }
})
</script>

<template>
  <div>
    <h2>用户管理</h2>
    <p style="color: #999; margin-bottom: 20px;">管理员专用页面，查看所有注册用户。</p>
    <el-table :data="users" border stripe>
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="username" label="用户名" />
      <el-table-column prop="role" label="角色" width="100">
        <template #default="scope">
          <el-tag :type="scope.row.role === 'admin' ? 'danger' : 'primary'">
            {{ scope.row.role === 'admin' ? '管理员' : '普通用户' }}
          </el-tag>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>
