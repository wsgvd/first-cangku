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
      <van-button
        type="success"
        size="small"
        plain
        style="margin-left:10px;"
        @click="router.push('/dashboard')"
      >
        管理看板
      </van-button>
      <van-button type="primary" size="small" plain style="margin-left:10px;" @click="router.push('/chat')">
        在线咨询
      </van-button>
    </div>
    <div v-else style="padding:10px 16px;">
      <van-button type="primary" size="small" plain @click="router.push('/chat')">在线咨询</van-button>
    </div>
    <van-search v-model="searchText" placeholder="搜索设备名称、型号或实验室" clearable />
    <van-pull-refresh v-model="refreshing" @refresh="onRefresh">
      <van-list
        v-model:loading="loading"
        :finished="finished"
        finished-text="没有更多了"
        @load="onLoad"
      >
        <van-card
          v-for="item in filteredList"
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
            <div class="card-footer">
              <span>数量: {{ item.totalQuantity }}</span>
              <span v-if="role === 'ADMIN'" class="admin-actions" @click.stop>
                <van-button size="mini" type="primary" plain @click="startEdit(item)">编辑</van-button>
                <van-button size="mini" type="danger" plain @click="removeEquipment(item)">下架</van-button>
              </span>
            </div>
          </template>
        </van-card>
      </van-list>
    </van-pull-refresh>

    <!-- 添加设备弹窗（仅管理员） -->
    <van-dialog
      v-model:show="showAddDialog"
      :title="editingId ? '编辑设备' : '添加设备'"
      @confirm="editingId ? onUpdateEquipment() : onAddEquipment()"
    >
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
import { computed, ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { showConfirmDialog, showToast } from 'vant'
import request from '../utils/request'

const router = useRouter()
const list = ref([])
const searchText = ref('')
const loading = ref(false)
const finished = ref(false)
const refreshing = ref(false)
const role = ref(localStorage.getItem('role') || 'USER')

const filteredList = computed(() => {
  const keyword = searchText.value.trim().toLowerCase()
  if (!keyword) return list.value
  return list.value.filter(item => [item.name, item.model, item.labName, item.description]
    .filter(Boolean)
    .some(value => String(value).toLowerCase().includes(keyword)))
})

// 添加设备
const showAddDialog = ref(false)
const editingId = ref(null)
const newEquipment = ref({
  name: '',
  description: '',
  fee: '',
  totalQuantity: '',
  labName: '',
  model: ''
})

const fetchEquipments = async () => {
  loading.value = true
  try {
    const res = await request.get('/equipment/list')
    if (res.success) {
      list.value = res.data || []
    } else {
      showToast(res.message || '设备列表加载失败')
    }
  } catch (error) {
    showToast('设备列表加载失败，请稍后重试')
  } finally {
    loading.value = false
    refreshing.value = false
  }
}

const onLoad = () => {
  finished.value = true
}

const onRefresh = async () => {
  await fetchEquipments()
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
    if (!data.name.trim() || !data.labName.trim() || !data.model.trim()) {
      showToast('请填写设备名称、实验室和型号')
      return
    }
    data.fee = parseFloat(data.fee) || 0
    data.totalQuantity = parseInt(data.totalQuantity) || 0
    if (data.totalQuantity < 1) {
      showToast('设备数量必须大于 0')
      return
    }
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

const startEdit = (item) => {
  editingId.value = item.id
  newEquipment.value = {
    name: item.name || '',
    description: item.description || '',
    fee: item.fee || 0,
    totalQuantity: item.totalQuantity || 0,
    labName: item.labName || '',
    model: item.model || ''
  }
  showAddDialog.value = true
}

const onUpdateEquipment = async () => {
  if (!newEquipment.value.name.trim() || !newEquipment.value.labName.trim() || !newEquipment.value.model.trim()) {
    showToast('请填写设备名称、实验室和型号')
    return
  }
  const data = { ...newEquipment.value, id: editingId.value }
  data.fee = parseFloat(data.fee) || 0
  data.totalQuantity = parseInt(data.totalQuantity) || 0
  if (data.totalQuantity < 1) {
    showToast('设备数量必须大于 0')
    return
  }
  const res = await request.put('/equipment/update', data)
  if (res.success) {
    showToast({ message: '更新成功', icon: 'success' })
    showAddDialog.value = false
    editingId.value = null
    newEquipment.value = { name: '', description: '', fee: '', totalQuantity: '', labName: '', model: '' }
    await fetchEquipments()
  } else {
    showToast(res.message || '更新失败')
  }
}

const removeEquipment = async (item) => {
  try {
    await showConfirmDialog({ title: '确认下架', message: `确定下架“${item.name}”吗？` })
    const res = await request.delete(`/equipment/${item.id}`)
    if (res.success) {
      showToast({ message: '设备已下架', icon: 'success' })
      await fetchEquipments()
    } else {
      showToast(res.message || '下架失败')
    }
  } catch (e) {
    // 用户取消确认时无需提示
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
.card-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  color: #999;
  font-size: 12px;
}
.admin-actions {
  display: flex;
  gap: 6px;
}
</style>