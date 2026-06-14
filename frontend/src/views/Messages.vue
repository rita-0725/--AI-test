<template>
  <div class="messages-page">
    <el-card class="messages-card">
      <div class="card-header">
        <h2>留言管理</h2>
        <el-select v-model="filterStatus" placeholder="筛选状态" style="width: 150px">
          <el-option label="全部" value="ALL" />
          <el-option label="未读" value="UNREAD" />
          <el-option label="已回复" value="REPLIED" />
        </el-select>
      </div>
      
      <el-table :data="filteredMessages" style="width: 100%">
        <el-table-column prop="id" label="ID" />
        <el-table-column prop="title" label="标题" />
        <el-table-column prop="name" label="姓名" />
        <el-table-column prop="email" label="邮箱" />
        <el-table-column prop="phone" label="电话" />
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-tag :type="row.status === 'UNREAD' ? 'warning' : 'success'">
              {{ row.status === 'UNREAD' ? '未读' : '已回复' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="created_at" label="创建时间" />
        <el-table-column label="操作">
          <template #default="{ row }">
            <el-button size="small" @click="viewMessage(row)">查看详情</el-button>
            <el-button size="small" type="primary" v-if="row.status === 'UNREAD'" @click="replyMessage(row)">回复</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
    
    <!-- 留言详情弹窗 -->
    <el-dialog title="留言详情" :visible.sync="showDetailModal" width="600px">
      <div v-if="selectedMessage" class="message-detail">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="标题">{{ selectedMessage.title }}</el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="selectedMessage.status === 'UNREAD' ? 'warning' : 'success'">
              {{ selectedMessage.status === 'UNREAD' ? '未读' : '已回复' }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="姓名">{{ selectedMessage.name }}</el-descriptions-item>
          <el-descriptions-item label="邮箱">{{ selectedMessage.email }}</el-descriptions-item>
          <el-descriptions-item label="电话">{{ selectedMessage.phone || '-' }}</el-descriptions-item>
          <el-descriptions-item label="创建时间">{{ selectedMessage.created_at }}</el-descriptions-item>
        </el-descriptions>
        <el-divider />
        <h4>留言内容</h4>
        <p>{{ selectedMessage.content }}</p>
        
        <el-divider v-if="selectedMessage.reply" />
        <div v-if="selectedMessage.reply">
          <h4>回复内容</h4>
          <p>{{ selectedMessage.reply }}</p>
        </div>
        
        <div v-if="selectedMessage.status === 'UNREAD'" class="reply-section">
          <el-divider />
          <h4>回复留言</h4>
          <el-textarea v-model="replyContent" :rows="4" placeholder="请输入回复内容" />
        </div>
      </div>
      
      <div slot="footer" class="dialog-footer">
        <el-button @click="showDetailModal = false">关闭</el-button>
        <el-button type="primary" v-if="selectedMessage?.status === 'UNREAD'" @click="submitReply">提交回复</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { ElMessage } from 'element-plus'

const showDetailModal = ref(false)
const selectedMessage = ref(null)
const replyContent = ref('')
const filterStatus = ref('ALL')

const messages = ref([
  { id: 1, title: '咨询招聘流程', content: '您好，想咨询一下招聘流程是怎样的？', name: '匿名用户', email: 'guest@example.com', phone: '13800138000', status: 'UNREAD', created_at: '2024-01-15 10:30:00', reply: '' },
  { id: 2, title: '建议反馈', content: '建议增加职位搜索功能，方便求职者更快找到合适的职位。', name: '匿名用户', email: 'feedback@example.com', phone: '', status: 'UNREAD', created_at: '2024-01-14 15:20:00', reply: '' },
  { id: 3, title: '投诉处理', content: '我投递的简历一直没有收到回复，希望能处理一下。', name: '张三', email: 'zhangsan@example.com', phone: '13800138001', status: 'REPLIED', created_at: '2024-01-10 09:15:00', reply: '您好，您的简历已收到，我们会尽快安排面试。' }
])

const filteredMessages = computed(() => {
  if (filterStatus.value === 'ALL') {
    return messages.value
  }
  return messages.value.filter(m => m.status === filterStatus.value)
})

const viewMessage = (row) => {
  selectedMessage.value = { ...row }
  replyContent.value = ''
  showDetailModal.value = true
}

const replyMessage = (row) => {
  viewMessage(row)
}

const submitReply = () => {
  if (!replyContent.value.trim()) {
    ElMessage.warning('请输入回复内容')
    return
  }
  
  const message = messages.value.find(m => m.id === selectedMessage.value.id)
  if (message) {
    message.reply = replyContent.value
    message.status = 'REPLIED'
    selectedMessage.value = { ...message }
    ElMessage.success('回复成功')
  }
}
</script>

<style scoped>
.messages-page {
  max-width: 1200px;
  margin: 0 auto;
}

.messages-card {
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

.message-detail {
  margin-bottom: 20px;
}

.reply-section {
  margin-top: 10px;
}
</style>