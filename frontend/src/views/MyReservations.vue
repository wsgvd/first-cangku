<template>
  <div>
    <van-nav-bar title="我的预约" left-text="返回" @click-left="router.back()" />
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
          <div style="font-size:12px;color:#999;">
            {{ item.createTime }}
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
  const userId = 1 // 从Token解析，暂写死为1
  const res = await request.get(`/reservation/user/${userId}`)
  if (res.success) {
    list.value = res.data || []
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