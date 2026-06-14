<template>
  <div class="enterprise-profile-page">
    <el-card class="enterprise-card">
      <h2>企业信息管理</h2>
      <el-form :model="form" :rules="rules" ref="formRef" label-width="120px">
        <el-form-item label="公司名称" prop="companyName">
          <el-input v-model="form.companyName" placeholder="请输入公司名称" />
        </el-form-item>
        <el-form-item label="联系人" prop="contactPerson">
          <el-input v-model="form.contactPerson" placeholder="请输入联系人" />
        </el-form-item>
        <el-form-item label="联系电话" prop="contactPhone">
          <el-input v-model="form.contactPhone" placeholder="请输入联系电话" />
        </el-form-item>
        <el-form-item label="公司地址" prop="address">
          <el-input v-model="form.address" placeholder="请输入公司地址" />
        </el-form-item>
        <el-form-item label="公司简介" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="4" placeholder="请输入公司简介" />
        </el-form-item>
        <el-form-item label="公司规模" prop="scale">
          <el-select v-model="form.scale" placeholder="请选择公司规模" style="width: 100%">
            <el-option label="1-50人" value="1-50" />
            <el-option label="50-100人" value="50-100" />
            <el-option label="100-500人" value="100-500" />
            <el-option label="500-1000人" value="500-1000" />
            <el-option label="1000人以上" value="1000+" />
          </el-select>
        </el-form-item>
        <el-form-item label="所属行业" prop="industry">
          <el-input v-model="form.industry" placeholder="请输入所属行业" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSave" :loading="loading">保存信息</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'

const formRef = ref()
const loading = ref(false)

const form = ref({
  companyName: '',
  contactPerson: '',
  contactPhone: '',
  address: '',
  description: '',
  scale: '',
  industry: ''
})

const rules = {
  companyName: [{ required: true, message: '请输入公司名称', trigger: 'blur' }],
  contactPerson: [{ required: true, message: '请输入联系人', trigger: 'blur' }],
  contactPhone: [{ required: true, message: '请输入联系电话', trigger: 'blur' }]
}

const handleSave = async () => {
  try {
    await formRef.value.validate()
    loading.value = true
    // TODO: 调用API保存企业信息
    ElMessage.success('保存成功')
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  // 模拟加载企业信息
  form.value = {
    companyName: '北京科技有限公司',
    contactPerson: '李四',
    contactPhone: '13900139001',
    address: '北京市朝阳区科技园区',
    description: '专注于互联网技术研发的创新企业',
    scale: '100-500',
    industry: '互联网'
  }
})
</script>

<style scoped>
.enterprise-profile-page {
  max-width: 800px;
  margin: 0 auto;
}

.enterprise-card {
  padding: 20px;
}

.enterprise-card h2 {
  margin-bottom: 30px;
  text-align: center;
}
</style>