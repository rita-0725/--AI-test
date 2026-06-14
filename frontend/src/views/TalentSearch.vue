<template>
  <div class="talent-search-page">
    <el-card class="search-card">
      <h2>人才查询</h2>
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="关键词">
          <el-input v-model="searchForm.keyword" placeholder="姓名、技能、专业" clearable />
        </el-form-item>
        <el-form-item label="学历">
          <el-select v-model="searchForm.education" placeholder="请选择学历" clearable style="width: 120px">
            <el-option label="大专" value="大专" />
            <el-option label="本科" value="本科" />
            <el-option label="硕士" value="硕士" />
            <el-option label="博士" value="博士" />
          </el-select>
        </el-form-item>
        <el-form-item label="工作经验">
          <el-select v-model="searchForm.experience" placeholder="请选择经验" clearable style="width: 120px">
            <el-option label="应届生" value="应届生" />
            <el-option label="1-3年" value="1-3年" />
            <el-option label="3-5年" value="3-5年" />
            <el-option label="5年以上" value="5年以上" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
        </el-form-item>
      </el-form>
    </el-card>
    
    <el-card class="talent-list">
      <el-table :data="talents" style="width: 100%">
        <el-table-column prop="realName" label="姓名" />
        <el-table-column prop="gender" label="性别" />
        <el-table-column prop="education" label="学历" />
        <el-table-column prop="school" label="毕业院校" />
        <el-table-column prop="major" label="专业" />
        <el-table-column prop="experience" label="工作经验" />
        <el-table-column prop="phone" label="联系电话" />
        <el-table-column prop="skills" label="技能特长" />
        <el-table-column label="操作">
          <template #default="{ row }">
            <el-button size="small" @click="viewResume(row)">查看简历</el-button>
            <el-button size="small" type="primary" @click="contactTalent(row)">联系人才</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
    
    <!-- 简历详情弹窗 -->
    <el-dialog title="简历详情" :visible.sync="showResumeModal" width="800px">
      <div v-if="selectedTalent" class="resume-detail">
        <h3>{{ selectedTalent.realName }} 的简历</h3>
        <el-descriptions :column="2" border>
          <el-descriptions-item label="姓名">{{ selectedTalent.realName }}</el-descriptions-item>
          <el-descriptions-item label="性别">{{ selectedTalent.gender }}</el-descriptions-item>
          <el-descriptions-item label="学历">{{ selectedTalent.education }}</el-descriptions-item>
          <el-descriptions-item label="毕业院校">{{ selectedTalent.school }}</el-descriptions-item>
          <el-descriptions-item label="专业">{{ selectedTalent.major }}</el-descriptions-item>
          <el-descriptions-item label="工作经验">{{ selectedTalent.experience }}</el-descriptions-item>
          <el-descriptions-item label="联系电话">{{ selectedTalent.phone }}</el-descriptions-item>
          <el-descriptions-item label="邮箱">{{ selectedTalent.email }}</el-descriptions-item>
        </el-descriptions>
        <el-divider />
        <h4>技能特长</h4>
        <p>{{ selectedTalent.skills }}</p>
        <el-divider />
        <h4>工作经历</h4>
        <p>{{ selectedTalent.workExperience }}</p>
        <el-divider />
        <h4>自我介绍</h4>
        <p>{{ selectedTalent.selfIntroduction }}</p>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'

const showResumeModal = ref(false)
const selectedTalent = ref(null)

const searchForm = ref({
  keyword: '',
  education: '',
  experience: ''
})

const talents = ref([
  { id: 1, realName: '张三', gender: '男', education: '本科', school: '北京大学', major: '计算机科学', experience: '3-5年', phone: '13800138001', email: 'zhangsan@example.com', skills: 'Java, Spring Boot, MySQL', workExperience: '2019-2024 某科技公司 Java开发工程师', selfIntroduction: '5年Java开发经验' },
  { id: 2, realName: '李四', gender: '女', education: '硕士', school: '清华大学', major: '软件工程', experience: '1-3年', phone: '13900139001', email: 'lisi@example.com', skills: 'Vue, React, TypeScript', workExperience: '2021-2024 某互联网公司 前端开发', selfIntroduction: '热爱前端技术' },
  { id: 3, realName: '王五', gender: '男', education: '本科', school: '浙江大学', major: '电子信息', experience: '应届生', phone: '13700137001', email: 'wangwu@example.com', skills: 'Python, Machine Learning', workExperience: '无正式工作经验', selfIntroduction: '应届毕业生，学习能力强' }
])

const handleSearch = () => {
  ElMessage.success('搜索完成')
}

const viewResume = (row) => {
  selectedTalent.value = row
  showResumeModal.value = true
}

const contactTalent = (row) => {
  ElMessage.success(`已发送联系请求给 ${row.realName}`)
}
</script>

<style scoped>
.talent-search-page {
  max-width: 1200px;
  margin: 0 auto;
}

.search-card {
  margin-bottom: 20px;
  padding: 20px;
}

.search-card h2 {
  margin-bottom: 20px;
}

.talent-list {
  padding: 20px;
}
</style>