<template>
  <div class="notif-page">
    <div class="page-header">
      <h1>消息中心</h1>
      <el-button v-if="unreadCount > 0" type="primary" link @click="handleMarkAllRead">全部已读</el-button>
    </div>

    <!-- loading -->
    <el-skeleton v-if="loading" :rows="4" animated />

    <!-- empty -->
    <div v-else-if="list.length === 0" class="state-box">
      <el-empty description="暂无通知" />
    </div>

    <!-- list -->
    <el-tabs v-else v-model="activeTab">
      <el-tab-pane label="全部" name="all" />
      <el-tab-pane :label="`未读 (${unreadCount})`" name="unread" />
    </el-tabs>

    <div v-if="filteredList.length === 0 && !loading" class="state-box">
      <el-empty :description="activeTab === 'unread' ? '没有未读通知' : '暂无通知'" :image-size="60" />
    </div>

    <div v-else-if="!loading" class="notif-list">
      <el-card
        v-for="n in filteredList"
        :key="n.id"
        shadow="hover"
        class="notif-card"
        :class="{ unread: !n.isRead }"
        @click="handleRead(n)"
      >
        <div class="notif-dot" v-if="!n.isRead" />
        <div class="notif-body">
          <div class="notif-top">
            <h3>{{ n.title }}</h3>
            <div class="notif-actions">
              <span class="notif-time">{{ timeAgo(n.createdAt) }}</span>
              <el-button type="danger" link size="small" @click.stop="handleDelete(n)">删除</el-button>
            </div>
          </div>
          <p class="notif-content">{{ n.content }}</p>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { getNotifications, markRead, markAllRead, deleteNotification } from '@/api/notification'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'

const list = ref([])
const loading = ref(true)
const activeTab = ref('all')

const unreadCount = computed(() => list.value.filter(n => !n.isRead).length)

const filteredList = computed(() =>
  activeTab.value === 'unread' ? list.value.filter(n => !n.isRead) : list.value,
)

function timeAgo(iso) {
  const diff = dayjs().diff(dayjs(iso), 'minute')
  if (diff < 60) return `${diff}分钟前`
  if (diff < 1440) return `${Math.floor(diff / 60)}小时前`
  return `${Math.floor(diff / 1440)}天前`
}

async function handleRead(n) {
  if (n.isRead) return
  await markRead(n.id)
  n.isRead = true
}

async function handleMarkAllRead() {
  try {
    await ElMessageBox.confirm('标记所有通知为已读？', '提示')
    await markAllRead()
    list.value.forEach(n => { n.isRead = true })
    ElMessage.success('已全部标记为已读')
  } catch {}
}

async function handleDelete(n) {
  try {
    await ElMessageBox.confirm('确定删除该通知？', '删除确认', { type: 'warning' })
    await deleteNotification(n.id)
    list.value = list.value.filter(item => item.id !== n.id)
    ElMessage.success('已删除')
  } catch {}
}

onMounted(async () => {
  try {
    const data = await getNotifications()
    list.value = data?.records || data || []
  } catch {} finally {
    loading.value = false
  }
})
</script>

<style scoped>
.notif-page { max-width: 720px; margin: 0 auto; padding: 24px 16px; }
.page-header { margin-bottom: 16px; display: flex; align-items: center; justify-content: space-between; }
.page-header h1 { font-size: 22px; font-weight: 700; margin: 0; }
.state-box { padding: 40px 0; }

.notif-list { display: flex; flex-direction: column; gap: 8px; }
.notif-card { cursor: pointer; position: relative; padding-left: 18px; transition: background var(--transition-fast); }
.notif-card.unread { background: #ecf5ff; }
.notif-dot { position: absolute; left: 8px; top: 22px; width: 8px; height: 8px; border-radius: 50%; background: var(--el-color-primary); }
.notif-top { display: flex; justify-content: space-between; align-items: baseline; margin-bottom: 6px; }
.notif-actions { display: flex; align-items: center; gap: 8px; flex-shrink: 0; }
.notif-top h3 { margin: 0; font-size: var(--el-font-size-base); }
.notif-time { color: var(--text-placeholder); font-size: var(--el-font-size-small); white-space: nowrap; }
.notif-content { margin: 0; color: var(--text-secondary); font-size: var(--el-font-size-small); }
</style>
