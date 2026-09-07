<template>
  <div class="home-page">
    <van-nav-bar title="实验室预约" left-text="退出" @click-left="logout" />
    <div class="profile-banner" @click="router.push('/profile')">
      <van-image :src="profile.avatar || defaultAvatar" round width="64" height="64" fit="cover" />
      <div class="profile-summary">
        <strong>{{ profile.nickname || profile.username || '用户' }}</strong>
        <span>ID: {{ profile.id || '-' }} · {{ profile.role === 'ADMIN' ? '管理员' : '普通用户' }}</span>
      </div>
      <van-icon name="arrow" />
    </div>

    <van-grid :column-num="2" :gutter="12" class="quick-grid">
      <van-grid-item icon="shop-o" text="设备预约" @click="router.push('/equipments')" />
      <van-grid-item icon="records" text="我的预约" @click="router.push('/my-reservations')" />
      <van-grid-item icon="chat-o" text="在线聊天" @click="router.push('/chat')" />
      <van-grid-item icon="bell" text="我的通知" @click="router.push('/notifications')" />
    </van-grid>

    <van-cell-group v-if="isAdmin" inset title="管理功能">
      <van-cell title="管理看板" is-link @click="router.push('/dashboard')" />
      <van-cell title="待审批预约" is-link @click="router.push('/pending-reservations')" />
      <van-cell title="用户管理" is-link @click="router.push('/users')" />
      <van-cell title="操作日志" is-link @click="router.push('/operation-logs')" />
    </van-cell-group>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { showToast } from 'vant'
import { useRouter } from 'vue-router'
import request from '../utils/request'

const router = useRouter()
const isAdmin = localStorage.getItem('role') === 'ADMIN'
const defaultAvatar = 'https://fastly.jsdelivr.net/npm/@vant/assets/cat.jpeg'
const profile = ref({})

const fetchProfile = async () => {
  try {
    const res = await request.get('/user/me')
    if (res.success) profile.value = res.data || {}
  } catch (e) {
    console.error('fetch profile error:', e)
  }
}

const logout = () => {
  localStorage.clear()
  showToast('已退出登录')
  router.push('/login')
}

onMounted(fetchProfile)
</script>

<style scoped>
.home-page {
  min-height: 100vh;
  padding-bottom: 24px;
  background: #f7f8fa;
}
.profile-banner {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 24px 20px;
  color: #fff;
  background: linear-gradient(135deg, #1989fa, #36cfc9);
}
.profile-summary {
  display: flex;
  flex: 1;
  flex-direction: column;
  gap: 8px;
}
.profile-summary strong {
  font-size: 20px;
}
.profile-summary span {
  font-size: 13px;
  opacity: .9;
}
.quick-grid {
  margin: 16px;
}
</style>
