<template>
  <div class="notifications-page">
    <van-nav-bar
      :title="unreadCount ? `通知 (${unreadCount} 条未读)` : '通知'"
      left-text="返回"
      :right-text="notifications.length ? '全部已读' : ''"
      @click-left="goBack"
      @click-right="markAllRead"
    />

    <div v-if="isAdmin" class="publish-bar">
      <van-button type="primary" block icon="plus" @click="openPublish">发布通知</van-button>
    </div>

    <van-pull-refresh v-model="refreshing" @refresh="loadAll">
      <van-cell-group inset>
        <van-cell
          v-for="item in notifications"
          :key="item.id"
          :title="item.title"
          :label="item.content"
          :class="{ unread: item.readStatus === 0 }"
          @click="openNotification(item)"
        >
          <template #value>
            <van-tag v-if="item.readStatus === 0" type="danger">未读</van-tag>
            <span v-else class="read-label">已读</span>
          </template>
          <template #extra>
            <div class="notification-time">{{ formatTime(item.createTime) }}</div>
          </template>
        </van-cell>
      </van-cell-group>
      <van-empty v-if="notifications.length === 0" description="暂无通知" />
    </van-pull-refresh>

    <!-- 发布通知（仅管理员） -->
    <van-dialog
      v-model:show="showPublishDialog"
      title="发布通知"
      show-cancel-button
      :before-close="onPublishBeforeClose"
    >
      <van-field
        v-model="publishForm.targetLabel"
        is-link
        readonly
        label="接收人"
        placeholder="请选择接收人"
        @click="showUserPicker = true"
      />
      <van-field
        v-model="publishForm.title"
        label="标题"
        maxlength="100"
        placeholder="请输入通知标题"
      />
      <van-field
        v-model="publishForm.content"
        label="内容"
        type="textarea"
        rows="3"
        autosize
        maxlength="500"
        show-word-limit
        placeholder="请输入通知内容"
      />
    </van-dialog>

    <van-popup v-model:show="showUserPicker" position="bottom" round>
      <van-picker :columns="userOptions" @confirm="selectReceiver" @cancel="showUserPicker = false" />
    </van-popup>

    <van-popup v-model:show="showNotificationDetail" position="bottom" round closeable>
      <div v-if="selectedNotification" class="notification-detail">
        <h3>{{ selectedNotification.title }}</h3>
        <div class="notification-detail-time">{{ formatTime(selectedNotification.createTime) }}</div>
        <div class="notification-detail-content">{{ selectedNotification.content }}</div>
      </div>
    </van-popup>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { showToast } from 'vant'
import { useRouter } from 'vue-router'
import request from '../utils/request'

const router = useRouter()
const isAdmin = localStorage.getItem('role') === 'ADMIN'
const notifications = ref([])
const unreadCount = ref(0)
const refreshing = ref(false)
const showNotificationDetail = ref(false)
const selectedNotification = ref(null)

const showPublishDialog = ref(false)
const showUserPicker = ref(false)
const users = ref([])
const publishForm = ref({ userId: 'all', targetLabel: '全部用户', title: '', content: '' })

const userOptions = computed(() => [
  { text: '全部用户', value: 'all' },
  ...users.value.map(user => ({ text: `${user.username} (#${user.id})`, value: String(user.id) }))
])

const formatTime = (value) => {
  if (!value) return ''
  const match = String(value).match(/^(\d{4})-(\d{2})-(\d{2})[T ](\d{2}):(\d{2})/)
  if (!match) return String(value)
  return `${match[1]}-${match[2]}-${match[3]} ${match[4]}:${match[5]}`
}

const goBack = () => {
  if (window.history.length > 1) router.back()
  else router.push('/home')
}

const fetchNotifications = async () => {
  const userId = Number(localStorage.getItem('userId'))
  if (!userId) {
    router.push('/login')
    return
  }
  try {
    const res = await request.get(`/notifications/user/${userId}`)
    if (res.success) notifications.value = res.data || []
  } catch (error) {
    console.error('fetch notifications error:', error)
  }
}

const fetchUnreadCount = async () => {
  try {
    const res = await request.get('/notifications/unread-count')
    if (res.success) unreadCount.value = res.data || 0
  } catch (error) {
    console.error('fetch unread count error:', error)
  }
}

const loadAll = async () => {
  await fetchNotifications()
  await fetchUnreadCount()
  refreshing.value = false
}

const openNotification = async (item) => {
  selectedNotification.value = item
  showNotificationDetail.value = true
  await markRead(item)
}

const markRead = async (item) => {
  if (item.readStatus !== 0) return
  try {
    const res = await request.put(`/notifications/${item.id}/read`)
    if (res.success) {
      item.readStatus = 1
      unreadCount.value = Math.max(0, unreadCount.value - 1)
    } else {
      showToast(res.message || '操作失败')
    }
  } catch (error) {
    console.error('mark read error:', error)
  }
}

const markAllRead = async () => {
  if (!notifications.value.some(item => item.readStatus === 0)) {
    showToast('没有未读通知')
    return
  }
  try {
    const res = await request.put('/notifications/read-all')
    if (res.success) {
      notifications.value.forEach(item => { item.readStatus = 1 })
      unreadCount.value = 0
      showToast({ message: '已全部标记为已读', icon: 'success' })
    } else {
      showToast(res.message || '操作失败')
    }
  } catch (error) {
    console.error('mark all read error:', error)
  }
}

/** 打开发布弹窗前加载用户列表，供"接收人"选择 */
const openPublish = async () => {
  publishForm.value = { userId: 'all', targetLabel: '全部用户', title: '', content: '' }
  showPublishDialog.value = true
  try {
    const res = await request.get('/user/list')
    if (res.success) users.value = res.data || []
  } catch (error) {
    console.error('fetch users error:', error)
  }
}

const selectReceiver = ({ selectedOptions }) => {
  const selected = selectedOptions[0]
  publishForm.value.userId = selected ? selected.value : 'all'
  publishForm.value.targetLabel = selected ? selected.text : '全部用户'
  showUserPicker.value = false
}

/** 校验并提交；返回 false 时对话框保持打开 */
const onPublishBeforeClose = async (action) => {
  if (action !== 'confirm') return true
  const title = publishForm.value.title.trim()
  const content = publishForm.value.content.trim()
  if (!title || !content) {
    showToast('请填写通知标题和内容')
    return false
  }
  const payload = { title, content }
  if (publishForm.value.userId && publishForm.value.userId !== 'all') {
    payload.userId = publishForm.value.userId
  }
  try {
    const res = await request.post('/notifications/publish', payload)
    if (res.success) {
      showToast({ message: res.message || '发布成功', icon: 'success' })
      await loadAll()
      return true
    }
    showToast(res.message || '发布失败')
    return false
  } catch (error) {
    console.error('publish notification error:', error)
    return false
  }
}

onMounted(loadAll)
</script>

<style scoped>
.notifications-page {
  min-height: 100vh;
  background: #f7f8fa;
}
.publish-bar {
  padding: 12px 16px 4px;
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
.notification-detail {
  padding: 24px 20px 30px;
  max-height: 70vh;
  overflow-y: auto;
}
.notification-detail h3 {
  margin: 0;
  line-height: 1.5;
}
.notification-detail-time {
  color: #969799;
  font-size: 12px;
  margin-top: 8px;
}
.notification-detail-content {
  margin-top: 18px;
  line-height: 1.7;
  white-space: pre-wrap;
  word-break: break-word;
}
</style>
