<template>
  <div class="users-page">
    <van-nav-bar title="用户管理" left-text="返回" @click-left="router.back()" />
    <van-pull-refresh v-model="refreshing" @refresh="fetchUsers">
      <van-cell-group inset>
        <van-cell v-for="user in users" :key="user.id" :title="user.username">
          <template #label>
            {{ user.phone || '未填写手机号' }} · {{ user.role === 'ADMIN' ? '管理员' : '普通用户' }}
          </template>
          <template #value>
            <van-button
              v-if="user.role !== 'ADMIN'"
              size="small"
              :type="user.status === 1 ? 'danger' : 'success'"
              plain
              @click="toggleStatus(user)"
            >
              {{ user.status === 1 ? '禁用' : '启用' }}
            </van-button>
            <van-tag v-else type="primary">管理员</van-tag>
          </template>
        </van-cell>
      </van-cell-group>
      <van-empty v-if="users.length === 0" description="暂无用户" />
    </van-pull-refresh>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { showToast } from 'vant'
import { useRouter } from 'vue-router'
import request from '../utils/request'

const router = useRouter()
const users = ref([])
const refreshing = ref(false)

const fetchUsers = async () => {
  try {
    const res = await request.get('/user/list')
    if (res.success) users.value = res.data || []
  } finally {
    refreshing.value = false
  }
}

const toggleStatus = async (user) => {
  const nextStatus = user.status === 1 ? 0 : 1
  const res = await request.put(`/user/${user.id}/status?status=${nextStatus}`)
  if (res.success) {
    showToast({ message: nextStatus === 1 ? '账号已启用' : '账号已禁用', icon: 'success' })
    await fetchUsers()
  } else {
    showToast(res.message || '操作失败')
  }
}

onMounted(fetchUsers)
</script>

<style scoped>
.users-page {
  min-height: 100vh;
  background: #f7f8fa;
}
</style>