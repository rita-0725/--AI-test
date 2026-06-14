<template>
  <div class="jobs-page">
    <el-card class="search-card">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="关键词">
          <el-input v-model="searchForm.keyword" placeholder="职位名称" clearable />
        </el-form-item>
        <el-form-item label="地点">
          <el-input v-model="searchForm.location" placeholder="工作地点" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
        </el-form-item>
      </el-form>
    </el-card>
    
    <div class="job-list">
      <el-card v-for="job in jobs" :key="job.id" class="job-item" @click="$router.push(`/jobs/${job.id}`)">
        <div class="job-info">
          <h3 class="job-title">{{ job.title }}</h3>
          <p class="company">{{ job.company }}</p>
          <p class="salary">{{ job.salary_min }}-{{ job.salary_max }}K</p>
        </div>
        <div class="job-meta">
          <span class="location">{{ job.location }}</span>
          <span class="education">{{ job.education }}</span>
          <span class="experience">{{ job.experience }}</span>
        </div>
      </el-card>
    </div>
    
    <el-pagination
      v-model:current-page="currentPage"
      :page-size="10"
      :total="total"
      layout="prev, pager, next"
      @current-change="fetchJobs"
    />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { jobAPI } from '../api'

const jobs = ref([])
const total = ref(0)
const currentPage = ref(1)

const searchForm = ref({
  keyword: '',
  location: ''
})

const fetchJobs = async () => {
  try {
    const res = await jobAPI.getList({
      page: currentPage.value,
      keyword: searchForm.value.keyword,
      location: searchForm.value.location
    })
    jobs.value = res.data || []
    total.value = res.total || 0
  } catch (error) {
    console.error(error)
  }
}

const handleSearch = () => {
  currentPage.value = 1
  fetchJobs()
}

onMounted(() => {
  fetchJobs()
})
</script>

<style scoped>
.jobs-page {
  max-width: 1000px;
  margin: 0 auto;
}

.search-card {
  margin-bottom: 20px;
}

.job-list {
  margin-bottom: 20px;
}

.job-item {
  margin-bottom: 15px;
  cursor: pointer;
  transition: transform 0.3s;
}

.job-item:hover {
  transform: translateY(-3px);
}

.job-info .job-title {
  margin: 0 0 10px 0;
  font-size: 18px;
  color: #303133;
}

.job-info .company {
  color: #909399;
  margin-bottom: 5px;
}

.job-info .salary {
  color: #F56C6C;
  font-weight: bold;
}

.job-meta {
  margin-top: 10px;
}

.job-meta span {
  margin-right: 15px;
  color: #909399;
}
</style>