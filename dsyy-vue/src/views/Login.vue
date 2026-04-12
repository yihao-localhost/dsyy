<template>
  <div class="login-page">
    <div class="login-card">
      <h2>电商运营管理系统</h2>
      <p class="subtitle">E-Commerce Operations Platform</p>
      <el-form :model="form" @keyup.enter="handleLogin">
        <el-form-item>
          <el-input v-model="form.username" placeholder="用户名" prefix-icon="User" size="large" />
        </el-form-item>
        <el-form-item>
          <el-input v-model="form.password" type="password" placeholder="密码" prefix-icon="Lock" size="large" show-password />
        </el-form-item>
        <el-button type="primary" size="large" :loading="loading" @click="handleLogin" style="width:100%">
          登 录
        </el-button>
      </el-form>
      <p class="hint">测试账号: admin / 123456</p>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'

const router = useRouter()
const loading = ref(false)
const form = ref({ username: 'admin', password: '123456' })

const handleLogin = async () => {
  loading.value = true
  try {
    const res = await request.post('/auth/login', form.value)
    localStorage.setItem('token', res.data.token)
    localStorage.setItem('userInfo', JSON.stringify(res.data))
    ElMessage.success('登录成功')
    router.push('/dashboard')
  } catch (e) { /* handled by interceptor */ }
  finally { loading.value = false }
}
</script>

<style scoped>
.login-page {
  height: 100vh; display: flex; align-items: center; justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}
.login-card {
  width: 400px; padding: 40px; background: #fff; border-radius: 12px;
  box-shadow: 0 20px 60px rgba(0,0,0,0.2);
}
h2 { text-align: center; margin-bottom: 4px; color: #303133; }
.subtitle { text-align: center; color: #909399; margin-bottom: 30px; font-size: 13px; }
.hint { text-align: center; color: #c0c4cc; font-size: 12px; margin-top: 16px; }
</style>