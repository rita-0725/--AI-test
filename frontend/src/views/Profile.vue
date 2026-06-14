<template>
  <div class="profile-page">
    <el-card class="profile-card">
      <h2>个人信息</h2>
      <el-descriptions :column="1" border>
        <el-descriptions-item label="用户名">{{ userStore.user?.username }}</el-descriptions-item>
        <el-descriptions-item label="用户类型">{{ getRoleText(userStore.user?.role) }}</el-descriptions-item>
      </el-descriptions>
      
      <el-divider />
      
      <h3>修改密码</h3>
      <el-form :model="passwordForm" :rules="passwordRules" ref="passwordFormRef" label-width="100px">
        <el-form-item label="新密码" prop="newPassword">
          <el-input v-model="passwordForm.newPassword" type="password" show-password />
        </el-form-item>
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input v-model="passwordForm.confirmPassword" type="password" show-password />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleChangePassword" :loading="loading">修改密码</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { useUserStore } from '../stores/user'

const userStore = useUserStore()
const passwordFormRef = ref()
const loading = ref(false)

const passwordForm = ref({
  newPassword: '',
  confirmPassword: ''
})

const passwordRules = {
  newPassword: [{ required: true, message: '请输入新密码', trigger: 'blur' }],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    { validator: (rule, value, callback) => {
      if (value !== passwordForm.value.newPassword) {
        callback(new Error('两次密码不一致'))
      } else {
        callback()
      }
    }, trigger: 'blur' }
  ]
}

const getRoleText = (role) => {
  const texts = {
    'PERSONAL': '个人用户',
    'ENTERPRISE': '企业用户',
    'ADMIN': '管理员'
  }
  return texts[role] || role
}

const handleChangePassword = async () => {
  try {
    await passwordFormRef.value.validate()
    loading.value = true
    // TODO: 调用修改密码API
    ElMessage.success('密码修改成功')
    passwordForm.value = { newPassword: '', confirmPassword: '' }
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.profile-page {
  max-width: 600px;
  margin: 0 auto;
}

.profile-card {
  padding: 20px;
}

.profile-card h2 {
  margin-bottom: 20px;
}

.profile-card h3 {
  margin-bottom: 20px;
}
</style>