<template>
  <div class="notifications-page">
    <van-nav-bar title="我的通知" left-text="返回" @click-left="router.back()" />
    <van-pull-refresh v-model="refreshing" @refresh="fetchNotifications">
      <van-cell-group inset>
        <van-cell
          v-for="item in notifications"
          :key="item.id"
          :title="item.title"
          :label="item.content"
          :class="{ unread: item.readStatus === 0 }"
          @click="markRead(item)"
        >
          <template #value>
            <van-tag v-if="item.readStatus === 0" type="danger">未读</van-tag>
            <span v-else class="read-label">已读</span>
          </template>
          <template #extra>
            <div class="notification-time">{{ item.createTime }}</div>
          </template>
        </van-cell>
      </van-cell-group>
      <van-empty v-if="notifications.length === 0" description="暂无通知" />
    </van-pull-refresh>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { showToast } from 'vant'
import { useRouter } from 'vue-router'
import request from '../utils/request'

const router = useRouter()
const notifications = ref([])
const refreshing = ref(false)

const fetchNotifications = async () => {
  const userId = Number(localStorage.getItem('userId'))
  if (!userId) {
    router.push('/login')
    return
  }
  try {
    const res = await request.get(`/notifications/user/${userId}`)
    if (res.success) notifications.value = res.data || []
  } finally {
    refreshing.value = false
  }
}

const markRead = async (item) => {
  if (item.readStatus !== 0) return
  const userId = Number(localStorage.getItem('userId'))
  const res = await request.put(`/notifications/${item.id}/read?userId=${userId}`)
  if (res.success) item.readStatus = 1
  else showToast(res.message || '操作失败')
}

onMounted(fetchNotifications)
</script>

<style scoped>
.notifications-page {
  min-height: 100vh;
  background: #f7f8fa;
}
.unread {
  background: #fff8f0;
}
.read-label,
.notification-time {
  color: #969799;
  font-size: 12px;
}
.notification-time {
  margin-top: 6px;
}
</style>