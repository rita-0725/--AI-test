<template>
  <div class="home-page">
    <el-carousel height="400px">
      <el-carousel-item v-for="item in banners" :key="item.id">
        <div class="banner-content" :style="{ backgroundColor: item.color }">
          <h2>{{ item.title }}</h2>
          <p>{{ item.desc }}</p>
        </div>
      </el-carousel-item>
    </el-carousel>
    
    <div class="section">
      <h2 class="section-title">热门职位</h2>
      <el-row :gutter="20">
        <el-col :span="8" v-for="job in hotJobs" :key="job.id">
          <el-card class="job-card" @click="$router.push(`/jobs/${job.id}`)">
            <h3>{{ job.title }}</h3>
            <p class="company">{{ job.company }}</p>
            <p class="salary">{{ job.salary }}</p>
            <p class="location">{{ job.location }}</p>
          </el-card>
        </el-col>
      </el-row>
    </div>
    
    <div class="section">
      <h2 class="section-title">系统特点</h2>
      <el-row :gutter="20">
        <el-col :span="6">
          <el-card class="feature-card">
            <el-icon size="40"><Search /></el-icon>
            <h4>智能搜索</h4>
            <p>快速找到心仪职位</p>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="feature-card">
            <el-icon size="40"><Document /></el-icon>
            <h4>简历管理</h4>
            <p>在线编辑简历</p>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="feature-card">
            <el-icon size="40"><ChatDotRound /></el-icon>
            <h4>实时沟通</h4>
            <p>与企业直接交流</p>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="feature-card">
            <el-icon size="40"><Lock /></el-icon>
            <h4>安全可靠</h4>
            <p>保护个人信息</p>
          </el-card>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { Search, Document, ChatDotRound, Lock } from '@element-plus/icons-vue'

const banners = ref([
  { id: 1, title: '找到理想工作', desc: '海量职位等你来选', color: '#409EFF' },
  { id: 2, title: '企业招聘', desc: '快速找到优秀人才', color: '#67C23A' },
  { id: 3, title: '职业发展', desc: '开启你的职业之旅', color: '#E6A23C' }
])

const hotJobs = ref([
  { id: 1, title: 'Java开发工程师', company: '北京科技有限公司', salary: '15-25K', location: '北京' },
  { id: 2, title: '前端开发工程师', company: '北京科技有限公司', salary: '12-20K', location: '北京' },
  { id: 3, title: '产品经理', company: '上海创新科技', salary: '18-30K', location: '上海' }
])
</script>

<style scoped>
.home-page {
  max-width: 1200px;
  margin: 0 auto;
}

.banner-content {
  height: 100%;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  color: white;
}

.banner-content h2 {
  font-size: 36px;
  margin-bottom: 10px;
}

.banner-content p {
  font-size: 18px;
}

.section {
  margin: 40px 0;
}

.section-title {
  font-size: 24px;
  margin-bottom: 20px;
  color: #303133;
}

.job-card {
  cursor: pointer;
  transition: transform 0.3s;
}

.job-card:hover {
  transform: translateY(-5px);
}

.job-card h3 {
  margin: 0 0 10px 0;
  color: #303133;
}

.job-card .company {
  color: #909399;
  margin-bottom: 5px;
}

.job-card .salary {
  color: #F56C6C;
  font-weight: bold;
  margin-bottom: 5px;
}

.job-card .location {
  color: #909399;
}

.feature-card {
  text-align: center;
  padding: 20px;
}

.feature-card h4 {
  margin: 15px 0 10px 0;
}

.feature-card p {
  color: #909399;
}
</style>