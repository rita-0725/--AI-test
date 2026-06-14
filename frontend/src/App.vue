<template>
  <el-container class="app-container">
    <el-header class="app-header">
      <div class="header-content">
        <h1 class="logo">人才招聘系统</h1>
        <div class="nav-menu">
          <el-menu mode="horizontal" :default-active="activeMenu" router>
            <el-menu-item index="/">首页</el-menu-item>
            <el-menu-item index="/jobs">职位列表</el-menu-item>
            
            <!-- 未登录状态 -->
            <template v-if="!userStore.isLoggedIn">
              <el-menu-item index="/login">登录</el-menu-item>
              <el-menu-item index="/register">注册</el-menu-item>
            </template>
            
            <!-- 个人用户菜单 -->
            <template v-else-if="userStore.user?.role === 'PERSONAL'">
              <el-menu-item index="/resume">我的简历</el-menu-item>
              <el-menu-item index="/applications">求职管理</el-menu-item>
              <el-sub-menu index="user">
                <template #title>{{ userStore.user?.username || '用户' }}</template>
                <el-menu-item index="/profile">个人信息</el-menu-item>
                <el-menu-item @click="handleLogout">退出登录</el-menu-item>
              </el-sub-menu>
            </template>
            
            <!-- 企业用户菜单 -->
            <template v-else-if="userStore.user?.role === 'ENTERPRISE'">
              <el-menu-item index="/enterprise-profile">企业信息</el-menu-item>
              <el-menu-item index="/job-management">岗位管理</el-menu-item>
              <el-menu-item index="/talent-search">人才查询</el-menu-item>
              <el-sub-menu index="user">
                <template #title>{{ userStore.user?.username || '用户' }}</template>
                <el-menu-item index="/profile">密码设置</el-menu-item>
                <el-menu-item @click="handleLogout">退出登录</el-menu-item>
              </el-sub-menu>
            </template>
            
            <!-- 管理员菜单 -->
            <template v-else-if="userStore.user?.role === 'ADMIN'">
              <el-menu-item index="/admin">会员审核</el-menu-item>
              <el-menu-item index="/messages">留言管理</el-menu-item>
              <el-sub-menu index="user">
                <template #title>{{ userStore.user?.username || '管理员' }}</template>
                <el-menu-item index="/profile">密码设置</el-menu-item>
                <el-menu-item @click="handleLogout">退出登录</el-menu-item>
              </el-sub-menu>
            </template>
          </el-menu>
        </div>
      </div>
    </el-header>
    <el-main class="app-main">
      <router-view />
    </el-main>
    <el-footer class="app-footer">
      <p>人才招聘系统 © 2024</p>
    </el-footer>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from './stores/user'

const router = useRouter()
const userStore = useUserStore()

const activeMenu = computed(() => router.currentRoute.value.path)

const handleLogout = () => {
  userStore.logout()
  router.push('/')
}
</script>

<style>
.app-container {
  min-height: 100vh;
}

.app-header {
  background-color: #409EFF;
  color: white;
  height: 60px;
  display: flex;
  align-items: center;
}

.header-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  width: 100%;
  padding: 0 20px;
}

.logo {
  font-size: 20px;
  margin: 0;
}

.nav-menu {
  background-color: transparent;
}

.nav-menu .el-menu {
  background-color: transparent;
  border-bottom: none;
}

.nav-menu .el-menu-item,
.nav-menu .el-sub-menu__title {
  color: white !important;
}

.nav-menu .el-menu-item:hover,
.nav-menu .el-sub-menu__title:hover {
  background-color: rgba(255, 255, 255, 0.1) !important;
}

.app-main {
  padding: 20px;
  background-color: #f5f5f5;
}

.app-footer {
  text-align: center;
  background-color: #333;
  color: white;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
}
</style>