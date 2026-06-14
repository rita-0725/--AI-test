<template>
  <div class="job-management-page">
    <el-card class="search-card">
      <div class="card-header">
        <h2>岗位信息管理</h2>
        <el-button type="primary" @click="showAddModal = true">发布新岗位</el-button>
      </div>
      
      <el-table :data="jobs" style="width: 100%">
        <el-table-column prop="id" label="ID" />
        <el-table-column prop="title" label="岗位名称" />
        <el-table-column prop="salary_min" label="最低薪资" />
        <el-table-column prop="salary_max" label="最高薪资" />
        <el-table-column prop="location" label="工作地点" />
        <el-table-column prop="education" label="学历要求" />
        <el-table-column prop="experience" label="经验要求" />
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-tag :type="row.status === 'ACTIVE' ? 'success' : 'warning'">
              {{ row.status === 'ACTIVE' ? '招聘中' : '已关闭' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作">
          <template #default="{ row }">
            <el-button size="small" @click="editJob(row)">编辑</el-button>
            <el-button size="small" type="danger" @click="deleteJob(row)">删除</el-button>
            <el-button size="small" @click="toggleStatus(row)">
              {{ row.status === 'ACTIVE' ? '关闭' : '开启' }}
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
    
    <!-- 添加/编辑岗位弹窗 -->
    <el-dialog title="发布岗位" :visible.sync="showAddModal" width="600px">
      <el-form :model="jobForm" :rules="jobRules" ref="jobFormRef" label-width="100px">
        <el-form-item label="岗位名称" prop="title">
          <el-input v-model="jobForm.title" placeholder="请输入岗位名称" />
        </el-form-item>
        <el-form-item label="最低薪资" prop="salary_min">
          <el-input v-model="jobForm.salary_min" type="number" placeholder="最低薪资(K)" />
        </el-form-item>
        <el-form-item label="最高薪资" prop="salary_max">
          <el-input v-model="jobForm.salary_max" type="number" placeholder="最高薪资(K)" />
        </el-form-item>
        <el-form-item label="工作地点" prop="location">
          <el-input v-model="jobForm.location" placeholder="请输入工作地点" />
        </el-form-item>
        <el-form-item label="学历要求" prop="education">
          <el-select v-model="jobForm.education" placeholder="请选择学历要求" style="width: 100%">
            <el-option label="不限" value="不限" />
            <el-option label="大专" value="大专" />
            <el-option label="本科" value="本科" />
            <el-option label="硕士" value="硕士" />
            <el-option label="博士" value="博士" />
          </el-select>
        </el-form-item>
        <el-form-item label="经验要求" prop="experience">
          <el-select v-model="jobForm.experience" placeholder="请选择经验要求" style="width: 100%">
            <el-option label="不限" value="不限" />
            <el-option label="应届生" value="应届生" />
            <el-option label="1-3年" value="1-3年" />
            <el-option label="3-5年" value="3-5年" />
            <el-option label="5年以上" value="5年以上" />
          </el-select>
        </el-form-item>
        <el-form-item label="岗位描述" prop="description">
          <el-input v-model="jobForm.description" type="textarea" :rows="4" placeholder="请输入岗位描述" />
        </el-form-item>
        <el-form-item label="任职要求" prop="requirements">
          <el-input v-model="jobForm.requirements" type="textarea" :rows="4" placeholder="请输入任职要求" />
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="showAddModal = false">取消</el-button>
        <el-button type="primary" @click="saveJob">确定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'

const showAddModal = ref(false)
const jobFormRef = ref()

const jobs = ref([
  { id: 1, title: 'Java开发工程师', salary_min: 15, salary_max: 25, location: '北京', education: '本科', experience: '3-5年', status: 'ACTIVE' },
  { id: 2, title: '前端开发工程师', salary_min: 12, salary_max: 20, location: '北京', education: '本科', experience: '2-3年', status: 'ACTIVE' },
  { id: 3, title: '产品经理', salary_min: 18, salary_max: 30, location: '上海', education: '本科', experience: '3-5年', status: 'CLOSED' }
])

const jobForm = ref({
  title: '',
  salary_min: '',
  salary_max: '',
  location: '',
  education: '',
  experience: '',
  description: '',
  requirements: ''
})

const jobRules = {
  title: [{ required: true, message: '请输入岗位名称', trigger: 'blur' }],
  salary_min: [{ required: true, message: '请输入最低薪资', trigger: 'blur' }],
  salary_max: [{ required: true, message: '请输入最高薪资', trigger: 'blur' }]
}

const editJob = (row) => {
  jobForm.value = { ...row }
  showAddModal.value = true
}

const deleteJob = (row) => {
  jobs.value = jobs.value.filter(j => j.id !== row.id)
  ElMessage.success('删除成功')
}

const toggleStatus = (row) => {
  row.status = row.status === 'ACTIVE' ? 'CLOSED' : 'ACTIVE'
  ElMessage.success('状态已更新')
}

const saveJob = async () => {
  try {
    await jobFormRef.value.validate()
    if (jobForm.value.id) {
      const index = jobs.value.findIndex(j => j.id === jobForm.value.id)
      if (index !== -1) {
        jobs.value[index] = { ...jobForm.value }
      }
      ElMessage.success('修改成功')
    } else {
      jobForm.value.id = Date.now()
      jobForm.value.status = 'ACTIVE'
      jobs.value.unshift({ ...jobForm.value })
      ElMessage.success('发布成功')
    }
    showAddModal.value = false
    jobForm.value = { title: '', salary_min: '', salary_max: '', location: '', education: '', experience: '', description: '', requirements: '' }
  } catch (error) {
    console.error(error)
  }
}
</script>

<style scoped>
.job-management-page {
  max-width: 1200px;
  margin: 0 auto;
}

.search-card {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.card-header h2 {
  margin: 0;
}
</style>