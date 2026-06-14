<template>
  <div class="applications-page">
    <el-card class="applications-card">
      <h2>我的申请</h2>
      <el-table :data="applications" style="width: 100%">
        <el-table-column prop="job_title" label="职位名称" />
        <el-table-column prop="company" label="公司" />
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ getStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="created_at" label="申请时间" />
        <el-table-column label="操作">
          <template #default="{ row }">
            <el-button size="small" @click="$router.push(`/jobs/${row.job_id}`)">查看职位</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { applicationAPI } from '../api'

const applications = ref([])

const getStatusType = (status) => {
  const types = {
    'PENDING': 'warning',
    'ACCEPTED': 'success',
    'REJECTED': 'danger'
  }
  return types[status] || 'info'
}

const getStatusText = (status) => {
  const texts = {
    'PENDING': '待处理',
    'ACCEPTED': '已通过',
    'REJECTED': '已拒绝'
  }
  return texts[status] || status
}

const fetchApplications = async () => {
  try {
    const res = await applicationAPI.getList()
    applications.value = res.data || []
  } catch (error) {
    console.error(error)
  }
}

onMounted(() => {
  // 暂时使用模拟数据
  applications.value = [
    { id: 1, job_id: 1, job_title: 'Java高级开发工程师', company: '北京科技有限公司', status: 'PENDING', created_at: '2024-01-15' },
    { id: 2, job_id: 2, job_title: '前端开发工程师', company: '北京科技有限公司', status: 'ACCEPTED', created_at: '2024-01-10' }
  ]
})
</script>

<style scoped>
.applications-page {
  max-width: 1000px;
  margin: 0 auto;
}

.applications-card {
  padding: 20px;
}

.applications-card h2 {
  margin-bottom: 20px;
}
</style>