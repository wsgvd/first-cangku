<template>
  <div>
    <van-nav-bar title="我的预约" left-text="返回" right-text="通知" @click-left="router.back()" @click-right="router.push('/notifications')" />
    <van-list
      v-model:loading="loading"
      :finished="finished"
      finished-text="没有更多了"
      @load="onLoad"
    >
      <van-cell
        v-for="item in list"
        :key="item.id"
        :title="'预约 #' + item.reservationNo"
        :label="'设备ID: ' + item.equipmentId + ' | 数量: ' + item.quantity"
      >
        <template #value>
          <van-tag :type="getStatusType(item.status)">
            {{ getStatusText(item.status) }}
          </van-tag>
        </template>
        <template #extra>
          <div class="reservation-extra">
            {{ item.createTime }}
            <van-button
              v-if="item.status === 'PENDING'"
              size="mini"
              type="danger"
              plain
              @click="cancelReservation(item.id)"
            >
              取消预约
            </van-button>
            <van-button
              v-if="item.status === 'APPROVED'"
              size="mini"
              type="primary"
              plain
              @click="completeReservation(item.id)"
            >
              标记完成
            </van-button>
          </div>
        </template>
      </van-cell>
    </van-list>
    <van-empty v-if="list.length === 0" description="暂无预约记录" />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { showConfirmDialog, showToast } from 'vant'
import request from '../utils/request'

const router = useRouter()
const list = ref([])
const loading = ref(false)
const finished = ref(false)

const getStatusText = (status) => {
  const map = {
    PENDING: '待审批',
    APPROVED: '已批准',
    REJECTED: '已拒绝',
    COMPLETED: '已完成',
    CANCELLED: '已取消'
  }
  return map[status] || status
}

const getStatusType = (status) => {
  const map = {
    PENDING: 'warning',
    APPROVED: 'success',
    REJECTED: 'danger',
    COMPLETED: 'primary',
    CANCELLED: 'default'
  }
  return map[status] || 'default'
}

const fetchReservations = async () => {
  const userId = Number(localStorage.getItem('userId'))
  if (!userId) {
    router.push('/login')
    return
  }
  const res = await request.get(`/reservation/user/${userId}`)
  if (res.success) {
    list.value = res.data || []
  }
}

const cancelReservation = async (id) => {
  try {
    await showConfirmDialog({ title: '取消预约', message: '确定取消这条待审批预约吗？' })
    const res = await request.put(`/reservation/cancel/${id}`)
    if (res.success) {
      showToast({ message: '预约已取消', icon: 'success' })
      await fetchReservations()
    } else {
      showToast(res.message || '取消失败')
    }
  } catch (error) {
    // 用户取消确认时无需提示
  }
}

const completeReservation = async (id) => {
  try {
    await showConfirmDialog({ title: '完成预约', message: '确认已完成本次设备使用吗？' })
    const res = await request.put(`/reservation/complete/${id}`)
    if (res.success) {
      showToast({ message: '预约已完成', icon: 'success' })
      await fetchReservations()
    } else {
      showToast(res.message || '操作失败')
    }
  } catch (error) {
    // 用户取消确认时无需提示
  }
}

const onLoad = () => {
  if (list.value.length > 0) {
    finished.value = true
  }
  loading.value = false
}

onMounted(() => {
  fetchReservations()
})
</script>

<style scoped>
.reservation-extra {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 8px;
  color: #999;
  font-size: 12px;
}
</style>