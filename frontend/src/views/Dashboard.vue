<template>
  <div class="dashboard-page">
    <van-nav-bar title="管理看板" left-text="返回" @click-left="router.back()" />
    <div class="dashboard-actions">
      <van-button type="primary" size="small" plain @click="router.push('/users')">用户管理</van-button>
      <van-button type="warning" size="small" plain @click="router.push('/operation-logs')">操作日志</van-button>
      <van-button type="success" size="small" plain @click="router.push('/chat')">在线咨询</van-button>
      <van-button type="success" size="small" plain @click="exportReservations">导出预约</van-button>
    </div>
    <van-cell-group inset title="统计时间范围">
      <van-field v-model="fromDate" type="date" label="开始日期" />
      <van-field v-model="toDate" type="date" label="结束日期" />
      <van-button block type="primary" plain @click="fetchOverview">应用筛选</van-button>
    </van-cell-group>
    <van-pull-refresh v-model="refreshing" @refresh="fetchOverview">
      <div class="summary-grid">
        <div v-for="card in summaryCards" :key="card.label" class="summary-card">
          <span class="summary-label">{{ card.label }}</span>
          <strong>{{ card.value }}</strong>
        </div>
      </div>

      <van-cell-group inset title="预约状态">
        <van-cell v-for="item in statusCards" :key="item.label" :title="item.label">
          <template #value>
            <van-tag :type="item.type">{{ item.value }}</van-tag>
          </template>
        </van-cell>
      </van-cell-group>

      <van-cell-group inset title="费用概览" class="fee-section">
        <van-cell title="已批准预约费用">
          <template #value>¥{{ overview.approvedFee || 0 }}</template>
        </van-cell>
      </van-cell-group>
    </van-pull-refresh>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { showToast } from 'vant'
import { useRouter } from 'vue-router'
import request from '../utils/request'

const router = useRouter()
const refreshing = ref(false)
const overview = ref({})
const fromDate = ref('')
const toDate = ref('')

const summaryCards = computed(() => [
  { label: '设备总数', value: overview.value.equipmentTotal || 0 },
  { label: '可用设备', value: overview.value.equipmentAvailable || 0 },
  { label: '预约总数', value: overview.value.reservationTotal || 0 },
  { label: '待审批', value: overview.value.pendingReservations || 0 }
])

const statusCards = computed(() => [
  { label: '待审批', value: overview.value.pendingReservations || 0, type: 'warning' },
  { label: '已批准', value: overview.value.approvedReservations || 0, type: 'success' },
  { label: '已完成', value: overview.value.completedReservations || 0, type: 'primary' },
  { label: '已拒绝', value: overview.value.rejectedReservations || 0, type: 'danger' },
  { label: '已取消', value: overview.value.cancelledReservations || 0, type: 'default' }
])

const fetchOverview = async () => {
  try {
    const params = new URLSearchParams()
    if (fromDate.value) params.set('from', fromDate.value)
    if (toDate.value) params.set('to', toDate.value)
    const query = params.toString()
    const res = await request.get(`/dashboard/overview${query ? `?${query}` : ''}`)
    if (res.success) overview.value = res.data || {}
  } catch (error) {
    showToast('看板数据加载失败')
  } finally {
    refreshing.value = false
  }
}

const exportReservations = async () => {
  const response = await fetch('/api/dashboard/export', {
    headers: { Authorization: `Bearer ${localStorage.getItem('token') || ''}` }
  })
  if (!response.ok) {
    showToast('导出失败')
    return
  }
  const blob = await response.blob()
  const url = URL.createObjectURL(blob)
  const link = document.createElement('a')
  link.href = url
  link.download = 'reservations.csv'
  link.click()
  URL.revokeObjectURL(url)
}

onMounted(fetchOverview)
</script>

<style scoped>
.dashboard-page {
  min-height: 100vh;
  background: #f7f8fa;
}
.summary-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
  padding: 16px;
}
.summary-card {
  padding: 16px;
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}
.summary-label {
  display: block;
  color: #969799;
  font-size: 13px;
  margin-bottom: 10px;
}
.summary-card strong {
  color: #323233;
  font-size: 26px;
}
.fee-section {
  margin-top: 16px;
}
.dashboard-actions {
  display: flex;
  gap: 8px;
  padding: 0 16px 4px;
}
</style>