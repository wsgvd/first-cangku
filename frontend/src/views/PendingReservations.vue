<template>
  <div>
    <van-nav-bar title="待审批预约" left-text="返回" @click-left="router.back()" />
    <van-list
      v-model:loading="loading"
      :finished="finished"
      finished-text="没有待审批的预约"
      @load="onLoad"
    >
      <van-cell
        v-for="item in list"
        :key="item.id"
        :title="'预约 #' + item.reservationNo"
        :label="'设备ID: ' + item.equipmentId + ' | 申请人: ' + (item.applicantName || '用户')"
      >
        <template #value>
          <van-button size="mini" type="success" @click="approve(item.id)">通过</van-button>
          <van-button size="mini" type="danger" @click="reject(item.id)" style="margin-left:5px;">拒绝</van-button>
        </template>
        <template #extra>
          <div style="font-size:12px;color:#999;">
            {{ item.startTime }} ~ {{ item.endTime }}
          </div>
        </template>
      </van-cell>
    </van-list>
    <van-empty v-if="list.length === 0" description="暂无待审批预约" />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { showToast, showConfirmDialog } from 'vant'
import request from '../utils/request'

const router = useRouter()
const list = ref([])
const loading = ref(false)
const finished = ref(false)

const getApproverId = () => Number(localStorage.getItem('userId'))

const fetchPending = async () => {
  const res = await request.get('/reservation/pending')
  if (res.success) {
    list.value = res.data || []
  }
}

const approve = async (id) => {
  const approverId = getApproverId()
  if (!approverId) {
    showToast('登录信息已失效，请重新登录')
    router.push('/login')
    return
  }
  try {
    await showConfirmDialog({ title: '确认通过', message: '确定通过该预约申请吗？' })
    const res = await request.put(`/reservation/approve/${id}?approverId=${approverId}`)
    if (res.success) {
      showToast({ message: '已通过', icon: 'success' })
      await fetchPending()
    } else {
      showToast(res.message || '操作失败')
    }
  } catch (e) {
    // 用户取消
  }
}

const reject = async (id) => {
  const approverId = getApproverId()
  if (!approverId) {
    showToast('登录信息已失效，请重新登录')
    router.push('/login')
    return
  }
  try {
    await showConfirmDialog({ title: '确认拒绝', message: '确定拒绝该预约申请吗？' })
    const res = await request.put(`/reservation/reject/${id}?approverId=${approverId}&reason=管理员拒绝`)
    if (res.success) {
      showToast({ message: '已拒绝', icon: 'success' })
      await fetchPending()
    } else {
      showToast(res.message || '操作失败')
    }
  } catch (e) {
    // 用户取消
  }
}

const onLoad = () => {
  if (list.value.length > 0) {
    finished.value = true
  }
  loading.value = false
}

onMounted(() => {
  fetchPending()
})
</script>