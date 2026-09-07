<template>
  <div class="logs-page">
    <van-nav-bar title="操作日志" left-text="返回" @click-left="router.back()" />
    <van-search v-model="keyword" placeholder="搜索用户、操作或详情" clearable />
    <van-pull-refresh v-model="refreshing" @refresh="fetchLogs">
      <van-cell-group inset>
        <van-cell
          v-for="log in filteredLogs"
          :key="log.id"
          :title="formatAction(log.action)"
          :label="`${log.username || '系统'} · ${log.targetType || '-'}${log.targetId ? ` #${log.targetId}` : ''}`"
        >
          <template #value>
            <span class="log-time">{{ log.createTime }}</span>
          </template>
          <template #extra>
            <div class="log-details">{{ log.details || '无详细信息' }}</div>
          </template>
        </van-cell>
      </van-cell-group>
      <van-empty v-if="logs.length === 0" description="暂无操作日志" />
    </van-pull-refresh>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { showToast } from 'vant'
import { useRouter } from 'vue-router'
import request from '../utils/request'

const router = useRouter()
const logs = ref([])
const keyword = ref('')
const refreshing = ref(false)

const filteredLogs = computed(() => {
  const value = keyword.value.trim().toLowerCase()
  if (!value) return logs.value
  return logs.value.filter(log => [log.username, log.action, log.targetType, log.details]
    .filter(Boolean)
    .some(item => String(item).toLowerCase().includes(value)))
})

const formatAction = (action) => {
  const labels = {
    USER_STATUS: '用户状态变更',
    EQUIPMENT_CREATE: '新增设备',
    EQUIPMENT_UPDATE: '修改设备',
    EQUIPMENT_DELETE: '下架设备',
    RESERVATION_APPROVE: '通过预约',
    RESERVATION_REJECT: '拒绝预约',
    RESERVATION_CANCEL: '取消预约'
  }
  return labels[action] || action || '未知操作'
}

const fetchLogs = async () => {
  try {
    const res = await request.get('/operation-logs')
    if (res.success) logs.value = res.data || []
  } catch (error) {
    showToast('日志加载失败')
  } finally {
    refreshing.value = false
  }
}

onMounted(fetchLogs)
</script>

<style scoped>
.logs-page {
  min-height: 100vh;
  background: #f7f8fa;
}
.log-time {
  color: #969799;
  font-size: 12px;
}
.log-details {
  margin-top: 6px;
  color: #646566;
  font-size: 12px;
}
</style>