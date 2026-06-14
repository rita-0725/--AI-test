import { createRouter, createWebHistory } from 'vue-router'
import Home from '../views/Home.vue'
import Login from '../views/Login.vue'
import Register from '../views/Register.vue'
import Jobs from '../views/Jobs.vue'
import JobDetail from '../views/JobDetail.vue'
import Resume from '../views/Resume.vue'
import Applications from '../views/Applications.vue'
import Profile from '../views/Profile.vue'
import Admin from '../views/Admin.vue'
import EnterpriseProfile from '../views/EnterpriseProfile.vue'
import JobManagement from '../views/JobManagement.vue'
import TalentSearch from '../views/TalentSearch.vue'
import Messages from '../views/Messages.vue'

const routes = [
  {
    path: '/',
    name: 'Home',
    component: Home
  },
  {
    path: '/login',
    name: 'Login',
    component: Login
  },
  {
    path: '/register',
    name: 'Register',
    component: Register
  },
  {
    path: '/jobs',
    name: 'Jobs',
    component: Jobs
  },
  {
    path: '/jobs/:id',
    name: 'JobDetail',
    component: JobDetail
  },
  {
    path: '/resume',
    name: 'Resume',
    component: Resume,
    meta: { requiresAuth: true, requiresPersonal: true }
  },
  {
    path: '/applications',
    name: 'Applications',
    component: Applications,
    meta: { requiresAuth: true, requiresPersonal: true }
  },
  {
    path: '/profile',
    name: 'Profile',
    component: Profile,
    meta: { requiresAuth: true }
  },
  {
    path: '/admin',
    name: 'Admin',
    component: Admin,
    meta: { requiresAuth: true, requiresAdmin: true }
  },
  {
    path: '/enterprise-profile',
    name: 'EnterpriseProfile',
    component: EnterpriseProfile,
    meta: { requiresAuth: true, requiresEnterprise: true }
  },
  {
    path: '/job-management',
    name: 'JobManagement',
    component: JobManagement,
    meta: { requiresAuth: true, requiresEnterprise: true }
  },
  {
    path: '/talent-search',
    name: 'TalentSearch',
    component: TalentSearch,
    meta: { requiresAuth: true, requiresEnterprise: true }
  },
  {
    path: '/messages',
    name: 'Messages',
    component: Messages,
    meta: { requiresAuth: true, requiresAdmin: true }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  const user = JSON.parse(localStorage.getItem('user') || 'null')
  
  if (to.meta.requiresAuth && !token) {
    next('/login')
  } else if (to.meta.requiresAdmin && user?.role !== 'ADMIN') {
    next('/')
  } else if (to.meta.requiresEnterprise && user?.role !== 'ENTERPRISE') {
    next('/')
  } else if (to.meta.requiresPersonal && user?.role !== 'PERSONAL') {
    next('/')
  } else {
    next()
  }
})

export default router