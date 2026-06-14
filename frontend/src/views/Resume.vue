<template>
  <div class="resume-page">
    <el-card class="resume-card">
      <h2>我的简历</h2>
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="简历标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入简历标题" />
        </el-form-item>
        <el-form-item label="真实姓名" prop="realName">
          <el-input v-model="form.realName" placeholder="请输入真实姓名" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="form.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="form.email" placeholder="请输入邮箱" />
        </el-form-item>
        <el-form-item label="性别" prop="gender">
          <el-radio-group v-model="form.gender">
            <el-radio label="男">男</el-radio>
            <el-radio label="女">女</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="学历" prop="education">
          <el-select v-model="form.education" placeholder="请选择学历" style="width: 100%">
            <el-option label="大专" value="大专" />
            <el-option label="本科" value="本科" />
            <el-option label="硕士" value="硕士" />
            <el-option label="博士" value="博士" />
          </el-select>
        </el-form-item>
        <el-form-item label="学校" prop="school">
          <el-input v-model="form.school" placeholder="请输入毕业院校" />
        </el-form-item>
        <el-form-item label="专业" prop="major">
          <el-input v-model="form.major" placeholder="请输入专业" />
        </el-form-item>
        <el-form-item label="工作经历" prop="workExperience">
          <el-input v-model="form.workExperience" type="textarea" :rows="4" placeholder="请输入工作经历" />
        </el-form-item>
        <el-form-item label="技能特长" prop="skills">
          <el-input v-model="form.skills" type="textarea" :rows="3" placeholder="请输入技能特长" />
        </el-form-item>
        <el-form-item label="自我介绍" prop="selfIntroduction">
          <el-input v-model="form.selfIntroduction" type="textarea" :rows="3" placeholder="请输入自我介绍" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSave" :loading="loading">保存简历</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { resumeAPI } from '../api'

const formRef = ref()
const loading = ref(false)

const form = ref({
  title: '',
  realName: '',
  phone: '',
  email: '',
  gender: '',
  education: '',
  school: '',
  major: '',
  workExperience: '',
  skills: '',
  selfIntroduction: ''
})

const rules = {
  title: [{ required: true, message: '请输入简历标题', trigger: 'blur' }],
  realName: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }],
  phone: [{ required: true, message: '请输入手机号', trigger: 'blur' }],
  email: [{ required: true, message: '请输入邮箱', trigger: 'blur' }]
}

const fetchResume = async () => {
  try {
    const res = await resumeAPI.getList()
    if (res.data && res.data.length > 0) {
      form.value = res.data[0]
    }
  } catch (error) {
    console.error(error)
  }
}

const handleSave = async () => {
  try {
    await formRef.value.validate()
    loading.value = true
    const data = { ...form.value, isDefault: 1 }
    await resumeAPI.create(data)
    ElMessage.success('保存成功')
  } catch (error) {
    console.error(error)
    ElMessage.error(error.response?.data?.message || '保存失败')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchResume()
})
</script>

<style scoped>
.resume-page {
  max-width: 800px;
  margin: 0 auto;
}

.resume-card {
  padding: 20px;
}

.resume-card h2 {
  margin-bottom: 30px;
  text-align: center;
}
</style>