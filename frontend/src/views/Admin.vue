<template>
  <div class="admin-page">
    <el-card class="admin-card">
      <h2>管理员控制台</h2>
      
      <el-row :gutter="20">
        <el-col :span="6">
          <el-card class="stat-card">
            <div class="stat-number">{{ stats.users }}</div>
            <div class="stat-label">用户总数</div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="stat-card">
            <div class="stat-number">{{ stats.jobs }}</div>
            <div class="stat-label">职位总数</div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="stat-card">
            <div class="stat-number">{{ stats.applications }}</div>
            <div class="stat-label">申请总数</div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="stat-card">
            <div class="stat-number">{{ stats.resumes }}</div>
            <div class="stat-label">简历总数</div>
          </el-card>
        </el-col>
      </el-row>
      
      <el-tabs v-model="activeTab" class="admin-tabs">
        <el-tab-pane label="用户管理" name="users">
          <el-table :data="users" style="width: 100%">
            <el-table-column prop="id" label="ID" />
            <el-table-column prop="username" label="用户名" />
            <el-table-column prop="role" label="角色">
              <template #default="{ row }">
                <el-tag :type="getRoleType(row.role)">{{ getRoleText(row.role) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作">
              <template #default="{ row }">
                <el-button size="small" @click="viewUser(row)">查看</el-button>
                <el-button size="small" type="danger" @click="deleteUser(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>
        
        <el-tab-pane label="职位管理" name="jobs">
          <el-table :data="jobs" style="width: 100%">
            <el-table-column prop="id" label="ID" />
            <el-table-column prop="title" label="职位名称" />
            <el-table-column prop="company" label="公司" />
            <el-table-column prop="salary_min" label="最低薪资" />
            <el-table-column prop="salary_max" label="最高薪资" />
            <el-table-column label="操作">
              <template #default="{ row }">
                <el-button size="small">编辑</el-button>
                <el-button size="small" type="danger">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>
        
        <el-tab-pane label="申请管理" name="applications">
          <el-table :data="applications" style="width: 100%">
            <el-table-column prop="id" label="ID" />
            <el-table-column prop="job_title" label="职位" />
            <el-table-column prop="username" label="申请人" />
            <el-table-column prop="status" label="状态">
              <template #default="{ row }">
                <el-tag :type="getStatusType(row.status)">{{ getStatusText(row.status) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作">
              <template #default="{ row }">
                <el-button size="small" @click="handleAccept(row)" v-if="row.status === 'PENDING'">通过</el-button>
                <el-button size="small" type="danger" @click="handleReject(row)" v-if="row.status === 'PENDING'">拒绝</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script setup>
import { ref } from 'vue'

const activeTab = ref('users')

const stats = ref({
  users: 156,
  jobs: 89,
  applications: 234,
  resumes: 189
})

const users = ref([
  { id: 1, username: 'admin', role: 'ADMIN' },
  { id: 2, username: 'zhangsan', role: 'PERSONAL' },
  { id: 3, username: 'company1', role: 'ENTERPRISE' }
])

const jobs = ref([
  { id: 1, title: 'Java开发工程师', company: '北京科技', salary_min: 15, salary_max: 25 },
  { id: 2, title: '前端开发工程师', company: '上海创新', salary_min: 12, salary_max: 20 }
])

const applications = ref([
  { id: 1, job_title: 'Java开发工程师', username: 'zhangsan', status: 'PENDING' },
  { id: 2, job_title: '前端开发工程师', username: 'lisi', status: 'ACCEPTED' }
])

const getRoleType = (role) => {
  const types = { 'ADMIN': 'danger', 'PERSONAL': 'primary', 'ENTERPRISE': 'success' }
  return types[role] || 'info'
}

const getRoleText = (role) => {
  const texts = { 'ADMIN': '管理员', 'PERSONAL': '个人用户', 'ENTERPRISE': '企业用户' }
  return texts[role] || role
}

const getStatusType = (status) => {
  const types = { 'PENDING': 'warning', 'ACCEPTED': 'success', 'REJECTED': 'danger' }
  return types[status] || 'info'
}

const getStatusText = (status) => {
  const texts = { 'PENDING': '待处理', 'ACCEPTED': '已通过', 'REJECTED': '已拒绝' }
  return texts[status] || status
}

const viewUser = (row) => {
  console.log('查看用户:', row)
}

const deleteUser = (row) => {
  console.log('删除用户:', row)
}

const handleAccept = (row) => {
  row.status = 'ACCEPTED'
}

const handleReject = (row) => {
  row.status = 'REJECTED'
}
</script>

<style scoped>
.admin-page {
  max-width: 1200px;
  margin: 0 auto;
}

.admin-card {
  padding: 20px;
}

.admin-card h2 {
  margin-bottom: 20px;
}

.stat-card {
  text-align: center;
}

.stat-number {
  font-size: 32px;
  font-weight: bold;
  color: #409EFF;
}

.stat-label {
  color: #909399;
  margin-top: 5px;
}

.admin-tabs {
  margin-top: 20px;
}
</style>