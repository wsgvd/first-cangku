<template>
  <div class="chat-page">
    <van-nav-bar :title="unreadCount ? `在线咨询 (${unreadCount} 条未读)` : '在线咨询'" left-text="返回" @click-left="router.back()" />
    <van-cell-group inset title="选择聊天对象">
      <van-field
        v-model="selectedUserId"
        is-link
        readonly
        label="用户ID"
        placeholder="请选择用户"
        @click="showUserPicker = true"
      />
    </van-cell-group>
    <van-popup v-model:show="showUserPicker" position="bottom">
      <van-picker :columns="userOptions" @confirm="selectUser" @cancel="showUserPicker = false" />
    </van-popup>

    <div class="messages">
      <van-empty v-if="messages.length === 0" description="暂无聊天记录" />
      <div
        v-for="message in messages"
        :key="message.id"
        class="message-row"
        :class="{ mine: message.senderId === currentUserId }"
      >
        <div class="message-bubble">
          <div>{{ message.content }}</div>
          <small>{{ message.createTime }}</small>
        </div>
      </div>
    </div>

    <van-cell-group inset class="composer">
      <van-field
        v-model="content"
        type="textarea"
        rows="2"
        autosize
        maxlength="1000"
        show-word-limit
        placeholder="输入消息"
      />
      <van-button type="primary" block :loading="sending" @click="sendMessage">发送</van-button>
    </van-cell-group>
  </div>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, ref } from 'vue'
import { showToast } from 'vant'
import { useRouter } from 'vue-router'
import request from '../utils/request'

const router = useRouter()
const isAdmin = localStorage.getItem('role') === 'ADMIN'
const currentUserId = Number(localStorage.getItem('userId'))
const selectedUserId = ref('')
const users = ref([])
const messages = ref([])
const content = ref('')
const sending = ref(false)
const unreadCount = ref(0)
const showUserPicker = ref(false)
let refreshTimer

const userOptions = computed(() => users.value
  .map(user => ({ text: `${user.username} (#${user.id})`, value: String(user.id) })))

const fetchUsers = async () => {
  const res = await request.get(isAdmin ? '/user/list' : '/user/contacts')
  if (res.success) {
    users.value = (res.data || []).filter(user => Number(user.id) !== currentUserId)
    if (!selectedUserId.value && userOptions.value.length > 0) {
      selectedUserId.value = userOptions.value[0].value
    }
  }
}

const fetchMessages = async () => {
  if (!selectedUserId.value) return
  const endpoint = `/chat/conversation?otherUserId=${selectedUserId.value}`
  const res = await request.get(endpoint)
  if (res.success) {
    messages.value = res.data || []
  }
}

const fetchUnreadCount = async () => {
  const res = await request.get('/chat/unread-count')
  if (res.success) unreadCount.value = res.data || 0
}

const selectUser = ({ selectedOptions }) => {
  selectedUserId.value = selectedOptions[0]?.value || ''
  showUserPicker.value = false
  fetchMessages()
}

const sendMessage = async () => {
  if (!content.value.trim() || !selectedUserId.value) {
    showToast('请选择用户并输入消息')
    return
  }
  sending.value = true
  try {
    const res = await request.post('/chat/send', {
      receiverId: Number(selectedUserId.value),
      content: content.value
    })
    if (res.success) {
      content.value = ''
      await fetchMessages()
    } else {
      showToast(res.message || '发送失败')
    }
  } finally {
    sending.value = false
  }
}

onMounted(async () => {
  await fetchUsers()
  await fetchMessages()
  await fetchUnreadCount()
  refreshTimer = window.setInterval(async () => {
    await fetchMessages()
    await fetchUnreadCount()
  }, 5000)
})

onBeforeUnmount(() => window.clearInterval(refreshTimer))
</script>

<style scoped>
.chat-page {
  min-height: 100vh;
  padding-bottom: 20px;
  background: #f7f8fa;
}
.messages {
  min-height: 55vh;
  padding: 16px;
}
.message-row {
  display: flex;
  margin-bottom: 12px;
}
.message-row.mine {
  justify-content: flex-end;
}
.message-bubble {
  max-width: 75%;
  padding: 10px 12px;
  color: #323233;
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, .08);
}
.message-row.mine .message-bubble {
  color: #fff;
  background: #1989fa;
}
.message-bubble small {
  display: block;
  margin-top: 5px;
  font-size: 10px;
  opacity: .7;
}
.composer {
  padding: 10px;
}
</style>