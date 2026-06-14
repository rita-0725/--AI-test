<template>
  <div class="job-detail-page">
    <el-card v-if="job" class="detail-card">
      <h2 class="job-title">{{ job.title }}</h2>
      <div class="job-meta">
        <span class="salary">{{ job.salary_min }}-{{ job.salary_max }}K</span>
        <span class="location">{{ job.location }}</span>
        <span class="education">{{ job.education }}</span>
        <span class="experience">{{ job.experience }}</span>
      </div>
      
      <el-divider />
      
      <div class="company-info">
        <h3>公司信息</h3>
        <p><strong>公司名称：</strong>{{ job.company }}</p>
      </div>
      
      <el-divider />
      
      <div class="job-desc">
        <h3>职位描述</h3>
        <p>{{ job.description }}</p>
      </div>
      
      <el-divider />
      
      <div class="job-requirements">
        <h3>任职要求</h3>
        <p>{{ job.requirements }}</p>
      </div>
      
      <el-button type="primary" size="large" @click="handleApply" v-if="userStore.isLoggedIn && userStore.user?.role === 'PERSONAL'">
        立即申请
      </el-button>
      <el-button type="warning" size="large" @click="$router.push('/login')" v-else-if="!userStore.isLoggedIn">
        登录后申请
      </el-button>
      <el-button type="info" size="large" disabled v-else>
        企业用户无申请权限
      </el-button>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { jobAPI, applicationAPI } from '../api'
import { useUserStore } from '../stores/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const job = ref(null)

const fetchJob = async () => {
  try {
    const res = await jobAPI.getDetail(route.params.id)
    job.value = res
  } catch (error) {
    console.error(error)
  }
}

const handleApply = async () => {
  try {
    await applicationAPI.apply({
      jobId: Number(route.params.id)
    })
    ElMessage.success('申请成功')
    router.push('/applications')
  } catch (error) {
    console.error(error)
    const errorMsg = error.response?.data?.message || error.message || '申请失败'
    ElMessage.error(errorMsg)
  }
}

onMounted(async () => {
  await fetchJob()
})
</script>

<style scoped>
.job-detail-page {
  max-width: 800px;
  margin: 0 auto;
}

.detail-card {
  padding: 20px;
}

.job-title {
  margin: 0 0 15px 0;
  font-size: 24px;
  color: #303133;
}

.job-meta {
  margin-bottom: 20px;
}

.job-meta span {
  margin-right: 20px;
}

.job-meta .salary {
  color: #F56C6C;
  font-weight: bold;
  font-size: 18px;
}

.job-meta .location,
.job-meta .education,
.job-meta .experience {
  color: #909399;
}

.company-info h3,
.job-desc h3,
.job-requirements h3 {
  margin-bottom: 15px;
  color: #303133;
}

.company-info p,
.job-desc p,
.job-requirements p {
  color: #606266;
  line-height: 1.8;
}
</style>