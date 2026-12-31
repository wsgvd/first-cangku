<template>
  <div>
    <van-nav-bar title="设备详情" left-text="返回" @click-left="goBack" />
    <div v-if="equipment" class="detail">
      <van-image
        :src="equipment.imageUrl || 'https://img.yzcdn.cn/vant/ipad.jpeg'"
        width="100%"
        height="280px"
        fit="cover"
      />
      <div class="info">
        <h2>{{ equipment.name }}</h2>
        <div class="tags">
          <van-tag type="primary">{{ equipment.labName }}</van-tag>
          <van-tag
            :type="equipment.statusDesc === '空闲' ? 'success' : 'warning'"
            style="margin-left:8px;"
          >
            {{ equipment.statusDesc || '空闲' }}
          </van-tag>
        </div>
        <div class="price">使用费：¥{{ equipment.fee }} / 次</div>
        <div class="desc">{{ equipment.description }}</div>
        <div class="meta">
          <span>设备型号：{{ equipment.model || '无' }}</span>
          <span style="margin-left:20px;">数量：{{ equipment.totalQuantity }}</span>
        </div>

        <van-divider>用户评论</van-divider>
        <van-cell-group inset>
          <van-field
            v-model="commentContent"
            type="textarea"
            rows="2"
            autosize
            maxlength="1000"
            show-word-limit
            placeholder="分享你的使用体验"
          />
          <van-button block type="primary" plain :loading="commenting" @click="submitComment()">
            发表评论
          </van-button>
        </van-cell-group>
        <div v-for="comment in rootComments" :key="comment.id" class="comment-item">
          <div class="comment-header">
            <van-image :src="comment.avatar || defaultAvatar" round width="36" height="36" fit="cover" />
            <div>
              <div class="comment-user">{{ comment.username || `用户 #${comment.userId}` }}</div>
              <div class="comment-meta">{{ comment.createTime }}</div>
            </div>
          </div>
          <div class="comment-content" @click="openComment(comment)">{{ comment.content }}</div>
          <van-button size="mini" plain @click="openComment(comment)">查看完整评论</van-button>
          <div class="comment-actions">
            <van-button size="mini" plain @click="vote(comment.id, 'LIKE')">赞 {{ comment.likeCount }}</van-button>
            <van-button size="mini" plain @click="vote(comment.id, 'DISLIKE')">踩 {{ comment.dislikeCount }}</van-button>
            <van-button size="mini" plain @click="replyTo = comment.id">回复</van-button>
          </div>
          <div v-for="reply in repliesFor(comment.id)" :key="reply.id" class="reply-item">
            <div class="reply-header">
              <van-image :src="reply.avatar || defaultAvatar" round width="28" height="28" fit="cover" />
              <small>{{ reply.username || `用户 #${reply.userId}` }} · {{ reply.createTime }}</small>
            </div>
            <div>{{ reply.content }}</div>
          </div>
          <van-field
            v-if="replyTo === comment.id"
            v-model="replyContent"
            placeholder="输入回复"
            maxlength="1000"
            @keyup.enter="submitComment(comment.id)"
          />
          <van-button v-if="replyTo === comment.id" size="small" type="primary" @click="submitComment(comment.id)">
            发送回复
          </van-button>
        </div>

        <!-- 预约表单 -->
        <van-divider>预约申请</van-divider>
        <van-form @submit="onReserve">
          <van-field v-model="reserveForm.quantity" label="预约数量" placeholder="请输入数量" type="number" />
          <van-field v-model="reserveForm.applicantName" label="申请人" placeholder="请输入姓名" />
          <van-field v-model="reserveForm.applicantPhone" label="联系电话" placeholder="请输入电话" />
          <van-field v-model="reserveForm.purpose" label="使用用途" placeholder="请输入使用用途" />
          <van-field
            :model-value="formatDisplayTime(reserveForm.startTime)"
            label="开始时间"
            placeholder="请选择（MM/YY/DD HH:mm）"
            is-link
            readonly
            @click="openTimePicker('startTime')"
          />
          <van-field
            :model-value="formatDisplayTime(reserveForm.endTime)"
            label="结束时间"
            placeholder="请选择（MM/YY/DD HH:mm）"
            is-link
            readonly
            @click="openTimePicker('endTime')"
          />
          <div style="margin:16px;">
            <van-button round block type="primary" native-type="submit" :loading="submitting">
              提交预约
            </van-button>
          </div>
        </van-form>
      </div>
    </div>
    <van-empty v-else description="设备不存在" />

    <van-popup v-model:show="showTimePicker" position="bottom" round>
      <van-date-picker
        v-model="pickerDate"
        :columns-type="['month', 'year', 'day']"
        :title="`选择${activeTimeField === 'startTime' ? '开始' : '结束'}日期`"
        :show-toolbar="false"
      />
      <van-time-picker
        v-model="pickerTime"
        :columns-type="['hour', 'minute']"
        :title="`选择${activeTimeField === 'startTime' ? '开始' : '结束'}时间`"
        @confirm="confirmTimePicker"
        @cancel="showTimePicker = false"
      />
    </van-popup>

    <van-popup v-model:show="showCommentDialog" position="bottom" round closeable>
      <div v-if="selectedComment" class="comment-detail">
        <h3>完整评论</h3>
        <div class="detail-user">
          <van-image :src="selectedComment.avatar || defaultAvatar" round width="42" height="42" fit="cover" />
          <div>
            <strong>{{ selectedComment.username || `用户 #${selectedComment.userId}` }}</strong>
            <small>{{ selectedComment.createTime }}</small>
          </div>
        </div>
        <div class="detail-content">{{ selectedComment.content }}</div>
        <div v-for="reply in repliesFor(selectedComment.id)" :key="reply.id" class="detail-reply">
          <div class="detail-user">
            <van-image :src="reply.avatar || defaultAvatar" round width="36" height="36" fit="cover" />
            <div>
              <strong>{{ reply.username || `用户 #${reply.userId}` }}</strong>
              <small>{{ reply.createTime }}</small>
            </div>
          </div>
          <div class="detail-content">{{ reply.content }}</div>
        </div>
      </div>
    </van-popup>
  </div>
</template>

<script setup>
import { computed, ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { showToast } from 'vant'
import request from '../utils/request'

const route = useRoute()
const router = useRouter()
const defaultAvatar = 'https://fastly.jsdelivr.net/npm/@vant/assets/cat.jpeg'
const goBack = () => {
  if (router.options.history.state.back) router.back()
  else router.push('/equipments')
}

const equipment = ref(null)
const submitting = ref(false)
const comments = ref([])
const commentContent = ref('')
const replyContent = ref('')
const replyTo = ref(null)
const commenting = ref(false)
const showCommentDialog = ref(false)
const selectedComment = ref(null)

const reserveForm = ref({
  quantity: 1,
  applicantName: '',
  applicantPhone: '',
  purpose: '',
  startTime: '',
  endTime: ''
})

const showTimePicker = ref(false)
const activeTimeField = ref('startTime')
const pickerDate = ref([])
const pickerTime = ref([])

const formatTime = (date) => {
  const d = new Date(date)
  return d.getFullYear() + '-' + String(d.getMonth()+1).padStart(2,'0') + '-' +
         String(d.getDate()).padStart(2,'0') + 'T' +
         String(d.getHours()).padStart(2,'0') + ':' +
         String(d.getMinutes()).padStart(2,'0') + ':00'
}

const formatDisplayTime = (value) => {
  if (!value) return ''
  const date = new Date(value)
  if (Number.isNaN(date.getTime())) return value
  return `${String(date.getMonth() + 1).padStart(2, '0')}/${String(date.getFullYear()).slice(-2)}/${String(date.getDate()).padStart(2, '0')} ${String(date.getHours()).padStart(2, '0')}:${String(date.getMinutes()).padStart(2, '0')}`
}

const openTimePicker = (field) => {
  activeTimeField.value = field
  const existingValue = reserveForm.value[field]
  const date = existingValue ? new Date(existingValue) : new Date(Date.now() + 60 * 60 * 1000)
  if (Number.isNaN(date.getTime())) return
  pickerDate.value = [
    String(date.getMonth() + 1).padStart(2, '0'),
    String(date.getFullYear()),
    String(date.getDate()).padStart(2, '0')
  ]
  pickerTime.value = [
    String(date.getHours()).padStart(2, '0'),
    String(date.getMinutes()).padStart(2, '0')
  ]
  showTimePicker.value = true
}

const confirmTimePicker = ({ selectedValues }) => {
  const [month, year, day] = pickerDate.value
  const [hour, minute] = selectedValues
  const date = new Date(Number(year), Number(month) - 1, Number(day), Number(hour), Number(minute))
  reserveForm.value[activeTimeField.value] = formatTime(date)
  showTimePicker.value = false
}

const fetchDetail = async () => {
  const id = route.params.id
  const res = await request.get(`/equipment/${id}`)
  if (res.success) {
    equipment.value = res.data
  } else {
    showToast('设备不存在')
    goBack()
  }
}

const fetchComments = async () => {
  const res = await request.get(`/comments/equipment/${route.params.id}`)
  if (res.success) comments.value = res.data || []
}

const rootComments = computed(() => comments.value.filter(comment => !comment.parentId))
const repliesFor = (commentId) => comments.value.filter(comment => comment.parentId === commentId)

const openComment = (comment) => {
  selectedComment.value = comment
  showCommentDialog.value = true
}

const submitComment = async (parentId = null) => {
  const content = parentId ? replyContent.value : commentContent.value
  if (!content.trim()) {
    showToast('请输入评论内容')
    return
  }
  commenting.value = true
  try {
    const res = await request.post('/comments', {
      equipmentId: Number(route.params.id),
      parentId,
      content
    })
    if (res.success) {
      commentContent.value = ''
      replyContent.value = ''
      replyTo.value = null
      await fetchComments()
    } else {
      showToast(res.message || '发表失败')
    }
  } finally {
    commenting.value = false
  }
}

const vote = async (commentId, type) => {
  const res = await request.post(`/comments/${commentId}/vote?type=${type}`)
  if (res.success) await fetchComments()
  else showToast(res.message || '操作失败')
}

const onReserve = async () => {
  const userId = Number(localStorage.getItem('userId'))
  if (!userId) {
    showToast('登录信息已失效，请重新登录')
    router.push('/login')
    return
  }
  const form = reserveForm.value
  const quantity = Number(form.quantity)
  const startTime = form.startTime ? new Date(form.startTime) : null
  const endTime = form.endTime ? new Date(form.endTime) : null
  if (!Number.isInteger(quantity) || quantity < 1) {
    showToast('预约数量必须为正整数')
    return
  }
  if (equipment.value.totalQuantity && quantity > equipment.value.totalQuantity) {
    showToast('预约数量不能超过设备总数')
    return
  }
  if (!form.applicantName.trim() || !form.applicantPhone.trim() || !form.purpose.trim()) {
    showToast('请完整填写申请人、联系电话和使用用途')
    return
  }
  if (!startTime || !endTime) {
    showToast('请选择预约起止时间')
    return
  }
  if (Number.isNaN(startTime.getTime()) || Number.isNaN(endTime.getTime()) || endTime <= startTime) {
    showToast('结束时间必须晚于开始时间')
    return
  }
  if (startTime <= new Date()) {
    showToast('开始时间必须晚于当前时间')
    return
  }
  submitting.value = true
  try {
    const data = {
      userId,
      equipmentId: equipment.value.id,
      quantity,
      applicantName: form.applicantName.trim(),
      applicantPhone: form.applicantPhone.trim(),
      purpose: form.purpose.trim(),
      startTime: form.startTime,
      endTime: form.endTime
    }
    const res = await request.post('/reservation/create', data)
    if (res.success) {
      showToast({ message: '预约提交成功，等待审批', icon: 'success' })
      router.push('/my-reservations')
    } else {
      showToast(res.message || '预约失败')
    }
  } catch (e) {
    showToast('预约失败，请重试')
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  fetchDetail()
  fetchComments()
})
</script>

<style scoped>
.detail .info {
  padding: 16px;
}
.tags { margin: 8px 0; }
.price {
  font-size: 24px;
  color: #ee0a24;
  font-weight: bold;
  margin: 12px 0;
}
.desc {
  color: #666;
  margin: 8px 0;
  line-height: 1.6;
}
.meta {
  font-size: 13px;
  color: #999;
  margin: 12px 0;
}
.comment-item {
  padding: 12px 16px;
  border-bottom: 1px solid #f2f3f5;
}
.comment-header,
.reply-header,
.detail-user {
  display: flex;
  align-items: center;
  gap: 8px;
}
.comment-user,
.detail-user strong {
  color: #323233;
  font-size: 14px;
}
.comment-content {
  color: #323233;
  line-height: 1.5;
  margin-top: 8px;
  cursor: pointer;
}
.comment-meta,
.reply-item small {
  color: #969799;
  font-size: 12px;
}
.comment-actions {
  display: flex;
  gap: 8px;
  margin-top: 8px;
}
.reply-item {
  margin: 10px 0 0 16px;
  padding: 8px;
  background: #f7f8fa;
  border-radius: 4px;
}
.reply-header {
  margin-bottom: 6px;
}
.comment-detail {
  padding: 20px;
  max-height: 70vh;
  overflow-y: auto;
}
.comment-detail h3 {
  margin: 0 0 16px;
}
.detail-user small {
  display: block;
  color: #969799;
  font-size: 12px;
  margin-top: 2px;
}
.detail-content {
  margin: 10px 0 16px;
  line-height: 1.6;
  white-space: pre-wrap;
}
.detail-reply {
  margin-top: 14px;
  padding: 12px;
  background: #f7f8fa;
  border-radius: 6px;
}
</style>
