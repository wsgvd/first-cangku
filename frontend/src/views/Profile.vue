<template>
  <div class="profile-page">
    <van-nav-bar title="个人资料" left-text="返回" @click-left="router.back()" />
    <van-cell-group inset>
      <div class="avatar-editor">
        <van-image :src="form.avatar || defaultAvatar" round width="88" height="88" fit="cover" />
      </div>
      <van-field v-model="form.id" label="用户ID" readonly />
      <van-field v-model="form.username" label="登录账号" readonly />
      <van-field v-model="form.nickname" label="昵称" maxlength="50" placeholder="请输入昵称" />
      <van-field v-model="form.avatar" label="头像地址" maxlength="500" placeholder="请输入图片地址" />
      <van-field v-model="form.roleText" label="角色" readonly />
    </van-cell-group>
    <div class="actions">
      <van-button type="primary" block :loading="saving" @click="saveProfile">保存资料</van-button>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { showToast } from 'vant'
import { useRouter } from 'vue-router'
import request from '../utils/request'

const router = useRouter()
const defaultAvatar = 'https://fastly.jsdelivr.net/npm/@vant/assets/cat.jpeg'
const saving = ref(false)
const form = ref({ id: '', username: '', nickname: '', avatar: '', roleText: '' })

const fetchProfile = async () => {
  try {
    const res = await request.get('/user/me')
    if (res.success) {
      const data = res.data || {}
      form.value = {
        id: data.id,
        username: data.username,
        nickname: data.nickname || data.username,
        avatar: data.avatar || '',
        roleText: data.role === 'ADMIN' ? '管理员' : '普通用户'
      }
    }
  } catch (e) {
    console.error('fetch profile error:', e)
  }
}

const saveProfile = async () => {
  if (!form.value.nickname.trim()) {
    showToast('昵称不能为空')
    return
  }
  saving.value = true
  try {
    const res = await request.put('/user/me', {
      nickname: form.value.nickname,
      avatar: form.value.avatar
    })
    if (res.success) {
      localStorage.setItem('nickname', form.value.nickname.trim())
      localStorage.setItem('avatar', form.value.avatar || '')
      showToast({ message: '资料已保存', icon: 'success' })
      await fetchProfile()
    } else {
      showToast(res.message || '保存失败')
    }
  } finally {
    saving.value = false
  }
}

onMounted(fetchProfile)
</script>

<style scoped>
.profile-page {
  min-height: 100vh;
  padding-top: 1px;
  background: #f7f8fa;
}
.avatar-editor {
  display: flex;
  justify-content: center;
  padding: 24px 0 12px;
}
.actions {
  margin: 24px 16px;
}
</style>
