<template>
  <div class="login-container">
    <div class="login-box">
      <div class="logo-area">
        <h1>🔬 设备预约</h1>
        <p>实验室设备预约管理系统</p>
      </div>
      <van-form @submit="onLogin">
        <van-cell-group inset>
          <van-field
            v-model="username"
            label="账号"
            placeholder="请输入账号"
            left-icon="user-o"
            clearable
          />
          <van-field
            v-model="password"
            type="password"
            label="密码"
            placeholder="请输入密码"
            left-icon="lock-o"
            clearable
          />
        </van-cell-group>
        <div style="margin: 20px 16px;">
          <van-button
            round
            block
            type="primary"
            native-type="submit"
            :loading="loading"
          >
            登录
          </van-button>
        </div>
        <div style="text-align:center; color:#999; font-size:12px; line-height:1.8;">
          管理员：admin / 123456<br>
          普通用户：user / 123456
        </div>
      </van-form>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { showToast } from 'vant'
import request from '../utils/request'

const username = ref('admin')
const password = ref('123456')
const loading = ref(false)
const router = useRouter()

const onLogin = async () => {
  if (!username.value || !password.value) {
    showToast('请输入账号和密码')
    return
  }
  loading.value = true
  try {
    const res = await request.post('/user/login', {
      username: username.value,
      password: password.value
    })
    if (res.success) {
      localStorage.setItem('token', res.token)
      localStorage.setItem('username', res.username)
      localStorage.setItem('role', res.role || 'USER')
      showToast({ message: '登录成功', icon: 'success' })
      router.push('/equipments')
    } else {
      showToast(res.message || '登录失败')
    }
  } catch (e) {
    console.error('login error:', e)
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-container {
  height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}
.login-box {
  width: 90%;
  max-width: 400px;
  background: white;
  padding: 30px 20px 20px;
  border-radius: 16px;
  box-shadow: 0 8px 32px rgba(0,0,0,0.2);
}
.logo-area {
  text-align: center;
  margin-bottom: 24px;
}
.logo-area h1 {
  font-size: 28px;
  color: #333;
}
.logo-area p {
  color: #999;
  font-size: 14px;
  margin-top: 6px;
}
</style>