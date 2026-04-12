<template>
  <el-container class="main-layout">
    <!-- 侧边栏 -->
    <el-aside :width="isCollapse ? '64px' : '200px'" class="sidebar">
      <div class="logo">
        <span v-if="!isCollapse">电商运营工作台</span>
        <span v-else>EC</span>
      </div>
      <el-menu
        :default-active="$route.path"
        :collapse="isCollapse"
        router
        background-color="#304156"
        text-color="#bfcbd9"
        active-text-color="#409EFF"
      >
        <el-menu-item index="/dashboard">
          <el-icon><HomeFilled /></el-icon>
          <span>首页</span>
        </el-menu-item>
        <el-menu-item index="/products">
          <el-icon><Goods /></el-icon>
          <span>商品中心</span>
        </el-menu-item>
        <el-menu-item index="/orders">
          <el-icon><List /></el-icon>
          <span>订单中心</span>
        </el-menu-item>
        <el-menu-item index="/promotions">
          <el-icon><Opportunity /></el-icon>
          <span>营销活动</span>
        </el-menu-item>
        <el-menu-item index="/content">
          <el-icon><ChatDotRound /></el-icon>
          <span>内容工厂</span>
        </el-menu-item>
        <el-menu-item index="/analytics">
          <el-icon><DataAnalysis /></el-icon>
          <span>数据概览</span>
        </el-menu-item>
        <el-menu-item index="/channels">
          <el-icon><Promotion /></el-icon>
          <span>平台渠道</span>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <el-container>
      <!-- 顶栏 -->
      <el-header class="header">
        <div class="header-left">
          <el-icon class="collapse-btn" @click="isCollapse = !isCollapse">
            <Fold v-if="!isCollapse" /><Expand v-else />
          </el-icon>
          <span class="page-title">{{ $route.meta.title }} | 首页仪表</span>
        </div>
        <div class="header-right">
          <span class="date">{{ currentDate }}</span>
          <el-dropdown @command="handleCommand">
            <span class="user-info">
              <el-icon><Avatar /></el-icon>
              {{ userInfo.nickname || '管理员' }}
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <!-- 主内容区 -->
      <el-main class="main-content">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import dayjs from 'dayjs'

const router = useRouter()
const isCollapse = ref(false)
const currentDate = computed(() => dayjs().format('YYYY年M月D日'))
const userInfo = ref(JSON.parse(localStorage.getItem('userInfo') || '{}'))

const handleCommand = (cmd) => {
  if (cmd === 'logout') {
    localStorage.removeItem('token')
    localStorage.removeItem('userInfo')
    router.push('/login')
  }
}
</script>

<style scoped>
.main-layout { height: 100vh; }
.sidebar { background: #304156; overflow-y: auto; transition: width 0.3s; }
.logo {
  height: 50px; display: flex; align-items: center; justify-content: center;
  color: #fff; font-size: 16px; font-weight: bold; border-bottom: 1px solid #3a4a5e;
}
.header {
  background: #fff; display: flex; align-items: center; justify-content: space-between;
  border-bottom: 1px solid #e6e6e6; padding: 0 20px;
}
.header-left { display: flex; align-items: center; gap: 12px; }
.collapse-btn { cursor: pointer; font-size: 20px; }
.page-title { font-size: 14px; color: #606266; }
.header-right { display: flex; align-items: center; gap: 20px; }
.date { color: #909399; font-size: 13px; }
.user-info { display: flex; align-items: center; gap: 6px; cursor: pointer; color: #606266; }
.main-content { background: #f0f2f5; padding: 20px; overflow-y: auto; }
</style>