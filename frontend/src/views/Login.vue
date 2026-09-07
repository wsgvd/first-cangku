<template>
  <div class="login-container">
    <div class="login-box">
      <div class="logo-area">
        <h1>🔬 设备预约</h1>
        <p>实验室设备预约管理系统</p>
      </div>
      <van-form @submit="isRegistering ? onRegister() : onLogin()">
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
          <van-field
            v-if="isRegistering"
            v-model="confirmPassword"
            type="password"
            label="确认密码"
            placeholder="请再次输入密码"
            left-icon="lock-o"
            clearable
          />
          <van-field
            v-if="isRegistering"
            v-model="phone"
            label="手机号"
            placeholder="请输入手机号（可选）"
            left-icon="phone-o"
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
            {{ isRegistering ? '注册' : '登录' }}
          </van-button>
        </div>
        <div class="switch-mode" @click="isRegistering = !isRegistering">
          {{ isRegistering ? '已有账号？返回登录' : '没有账号？立即注册' }}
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
import { useRoute, useRouter } from 'vue-router'
import { showToast } from 'vant'
import request from '../utils/request'

const username = ref('admin')
const password = ref('123456')
const confirmPassword = ref('')
const phone = ref('')
const isRegistering = ref(false)
const loading = ref(false)
const router = useRouter()
const route = useRoute()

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
      localStorage.setItem('userId', String(res.userId))
      localStorage.setItem('username', res.username)
      localStorage.setItem('nickname', res.nickname || res.username)
      localStorage.setItem('avatar', res.avatar || '')
      localStorage.setItem('role', res.role || 'USER')
      showToast({ message: '登录成功', icon: 'success' })
      const redirect = typeof route.query.redirect === 'string' ? route.query.redirect : '/home'
      router.push(redirect.startsWith('/') ? redirect : '/home')
    } else {
      showToast(res.message || '登录失败')
    }
  } catch (e) {
    console.error('login error:', e)
  } finally {
    loading.value = false
  }
}

const onRegister = async () => {
  if (!username.value || !password.value) {
    showToast('请输入账号和密码')
    return
  }
  if (password.value !== confirmPassword.value) {
    showToast('两次输入的密码不一致')
    return
  }
  loading.value = true
  try {
    const res = await request.post('/user/register', {
      username: username.value,
      password: password.value,
      phone: phone.value
    })
    if (res.success) {
      showToast({ message: '注册成功，请登录', icon: 'success' })
      isRegistering.value = false
      password.value = ''
      confirmPassword.value = ''
    } else {
      showToast(res.message || '注册失败')
    }
  } catch (e) {
    console.error('register error:', e)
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
.switch-mode {
  color: #1989fa;
  text-align: center;
  font-size: 13px;
  margin: 12px 0;
  cursor: pointer;
}
</style>