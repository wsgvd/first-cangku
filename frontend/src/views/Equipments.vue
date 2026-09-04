<template>
  <div>
    <van-nav-bar
      title="设备列表"
      left-text="退出"
      @click-left="onLogout"
      right-text="我的预约"
      @click-right="router.push('/my-reservations')"
    />
    <div v-if="role === 'ADMIN'" style="padding:10px 16px;">
      <van-button type="primary" size="small" @click="showAddDialog = true">
        + 添加设备
      </van-button>
      <van-button
        type="warning"
        size="small"
        plain
        style="margin-left:10px;"
        @click="router.push('/pending-reservations')"
      >
        待审批
      </van-button>
    </div>
    <van-pull-refresh v-model="refreshing" @refresh="onRefresh">
      <van-list
        v-model:loading="loading"
        :finished="finished"
        finished-text="没有更多了"
        @load="onLoad"
      >
        <van-card
          v-for="item in list"
          :key="item.id"
          :title="item.name"
          :price="'¥' + item.fee"
          :desc="item.description"
          :thumb="item.imageUrl || 'https://img.yzcdn.cn/vant/ipad.jpeg'"
          @click="goDetail(item.id)"
        >
          <template #tags>
            <van-tag type="primary" size="small">{{ item.labName }}</van-tag>
            <van-tag
              :type="item.statusDesc === '空闲' ? 'success' : 'warning'"
              size="small"
              style="margin-left:5px;"
            >
              {{ item.statusDesc || '空闲' }}
            </van-tag>
          </template>
          <template #footer>
            <div style="font-size:12px;color:#999;">
              数量: {{ item.totalQuantity }}
            </div>
          </template>
        </van-card>
      </van-list>
    </van-pull-refresh>

    <!-- 添加设备弹窗（仅管理员） -->
    <van-dialog v-model:show="showAddDialog" title="添加设备" @confirm="onAddEquipment">
      <van-form ref="addFormRef">
        <van-field v-model="newEquipment.name" label="名称" placeholder="请输入设备名称" />
        <van-field v-model="newEquipment.description" label="描述" placeholder="请输入设备描述" />
        <van-field v-model="newEquipment.fee" label="费用(元)" placeholder="请输入使用费用" />
        <van-field v-model="newEquipment.totalQuantity" label="数量" placeholder="请输入设备数量" />
        <van-field v-model="newEquipment.labName" label="实验室" placeholder="请输入所属实验室" />
        <van-field v-model="newEquipment.model" label="型号" placeholder="请输入设备型号" />
      </van-form>
    </van-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { showToast } from 'vant'
import request from '../utils/request'

const router = useRouter()
const list = ref([])
const loading = ref(false)
const finished = ref(false)
const refreshing = ref(false)
const role = ref(localStorage.getItem('role') || 'USER')

// 添加设备
const showAddDialog = ref(false)
const newEquipment = ref({
  name: '',
  description: '',
  fee: '',
  totalQuantity: '',
  labName: '',
  model: ''
})

const fetchEquipments = async () => {
  const res = await request.get('/equipment/list')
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

const onRefresh = async () => {
  await fetchEquipments()
  refreshing.value = false
}

const goDetail = (id) => {
  router.push(`/equipment/${id}`)
}

const onLogout = () => {
  localStorage.clear()
  router.push('/login')
}

const onAddEquipment = async () => {
  try {
    const data = { ...newEquipment.value }
    data.fee = parseFloat(data.fee) || 0
    data.totalQuantity = parseInt(data.totalQuantity) || 0
    const res = await request.post('/equipment/add', data)
    if (res.success) {
      showToast({ message: '添加成功', icon: 'success' })
      showAddDialog.value = false
      newEquipment.value = { name: '', description: '', fee: '', totalQuantity: '', labName: '', model: '' }
      await fetchEquipments()
    } else {
      showToast(res.message || '添加失败')
    }
  } catch (e) {
    showToast('添加失败')
  }
}

onMounted(() => {
  fetchEquipments()
})
</script>

<style scoped>
.van-card {
  margin-bottom: 8px;
}
</style>