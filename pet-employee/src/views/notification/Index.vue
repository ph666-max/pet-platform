<script setup>
import { ref, onMounted } from 'vue'
import { useUserStore } from '@/stores/user'
import { getNotificationList, getUnreadCount, markAsRead, markAllAsRead, deleteNotification } from '@/api/notification'
import { ElMessage, ElMessageBox } from 'element-plus'

const userStore = useUserStore()
const loading = ref(false)
const error = ref(false)
const list = ref([])
const unreadCount = ref(0)
const page = ref(1)
const size = ref(20)
const total = ref(0)

// 筛选条件
const filterType = ref(null)
const filterRead = ref(null)
const keyword = ref('')
const dateRange = ref([])

const typeMap = { 1: '订单通知', 2: '预约通知', 3: '系统通知' }
const typeTagMap = { 1: 'primary', 2: 'warning', 3: 'info' }

const fetchUnread = async () => {
  try {
    const res = await getUnreadCount()
    unreadCount.value = res.data || 0
  } catch {}
}

const buildParams = () => {
  const params = { page: page.value, size: size.value }
  if (filterType.value != null) params.type = filterType.value
  if (filterRead.value != null) params.readStatus = filterRead.value
  if (keyword.value?.trim()) params.keyword = keyword.value.trim()
  if (dateRange.value?.length === 2) {
    params.startDate = dateRange.value[0] + ' 00:00:00'
    params.endDate = dateRange.value[1] + ' 23:59:59'
  }
  return params
}

const fetchList = async () => {
  loading.value = true
  error.value = false
  try {
    const res = await getNotificationList(buildParams())
    list.value = res.data?.records || []
    total.value = Number(res.data?.total) || 0
  } catch {
    error.value = true
  } finally {
    loading.value = false
  }
}

const onSearch = () => { page.value = 1; fetchList() }
const onReset = () => {
  filterType.value = null
  filterRead.value = null
  keyword.value = ''
  dateRange.value = []
  page.value = 1
  fetchList()
}
const onChangePage = (p) => { page.value = p; fetchList() }

const onRead = async (row) => {
  if (row.readStatus === 1) return
  try {
    await markAsRead(row.id)
    row.readStatus = 1
    unreadCount.value = Math.max(0, unreadCount.value - 1)
  } catch {}
}

const onReadAll = async () => {
  try {
    await ElMessageBox.confirm('标记所有通知为已读？', '提示')
    await markAllAsRead()
    list.value.forEach(item => { item.readStatus = 1 })
    unreadCount.value = 0
    ElMessage.success('已全部标记为已读')
  } catch {}
}

const onDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定删除该通知？', '删除确认', { type: 'warning' })
  } catch { return }
  try {
    await deleteNotification(row.id)
    if (row.readStatus === 0) unreadCount.value = Math.max(0, unreadCount.value - 1)
    ElMessage.success('已删除')
    fetchList()
  } catch (err) {
    ElMessage.error(err?.response?.data?.msg || '删除失败')
  }
}

const fmtTime = (t) => {
  if (!t) return ''
  return t.replace('T', ' ').substring(0, 19)
}

onMounted(() => {
  fetchUnread()
  fetchList()
})
</script>

<template>
  <div class="page">
    <el-card>
      <template #header>
        <div class="header-row">
          <span class="page-title">消息中心</span>
          <el-tag v-if="userStore.storeName" type="primary" size="small" effect="plain">{{ userStore.storeName }}</el-tag>
          <el-badge :value="unreadCount" :hidden="unreadCount === 0">
            <span class="badge-placeholder" />
          </el-badge>
          <div style="flex:1" />
          <el-button v-if="unreadCount > 0" type="primary" link @click="onReadAll">全部已读</el-button>
        </div>
      </template>

      <!-- 搜索筛选栏 -->
      <div class="filter-bar">
        <el-input
          v-model="keyword"
          placeholder="搜索标题/内容"
          clearable
          style="width: 200px"
          @keyup.enter="onSearch"
          @clear="onSearch"
        />
        <el-select v-model="filterType" placeholder="通知类型" clearable style="width: 130px" @change="onSearch">
          <el-option label="全部类型" :value="null" />
          <el-option label="订单通知" :value="1" />
          <el-option label="预约通知" :value="2" />
          <el-option label="系统通知" :value="3" />
        </el-select>
        <el-select v-model="filterRead" placeholder="已读状态" clearable style="width: 120px" @change="onSearch">
          <el-option label="全部状态" :value="null" />
          <el-option label="未读" :value="0" />
          <el-option label="已读" :value="1" />
        </el-select>
        <el-date-picker
          v-model="dateRange"
          type="daterange"
          range-separator="至"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          value-format="YYYY-MM-DD"
          style="width: 260px"
          @change="onSearch"
        />
        <el-button type="primary" @click="onSearch">搜索</el-button>
        <el-button @click="onReset">重置</el-button>
      </div>

      <el-skeleton v-if="loading && !list.length" :rows="5" animated />
      <el-empty v-else-if="error" description="加载失败">
        <el-button type="primary" @click="fetchList">重试</el-button>
      </el-empty>
      <el-empty v-else-if="!list.length" description="暂无消息" />

      <template v-else>
        <el-table :data="list" border @row-click="onRead">
          <el-table-column label="" width="40" align="center">
            <template #default="{ row }">
              <span v-if="row.readStatus === 0" class="unread-dot" />
            </template>
          </el-table-column>
          <el-table-column label="类型" width="100" align="center">
            <template #default="{ row }">
              <el-tag :type="typeTagMap[row.type] || ''" size="small">
                {{ typeMap[row.type] || '系统通知' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="title" label="标题" min-width="160" />
          <el-table-column prop="content" label="内容" min-width="240" show-overflow-tooltip />
          <el-table-column label="时间" width="170" align="center">
            <template #default="{ row }">{{ fmtTime(row.createTime) }}</template>
          </el-table-column>
          <el-table-column label="操作" width="80" align="center" fixed="right">
            <template #default="{ row }">
              <el-button type="danger" link @click.stop="onDelete(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
        <div class="pagination">
          <el-pagination
            v-model:current-page="page"
            :page-size="size"
            :total="total"
            layout="total, prev, pager, next"
            @current-change="onChangePage"
          />
        </div>
      </template>
    </el-card>
  </div>
</template>

<style scoped>
.page { padding: 0; }
.page-title { font-size: var(--font-md); font-weight: var(--weight-semibold); }
.header-row { display: flex; align-items: center; gap: var(--spacing-sm); }
.badge-placeholder { width: 0; }

.filter-bar {
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
  margin-bottom: var(--spacing-base);
  flex-wrap: wrap;
}

.unread-dot {
  display: inline-block;
  width: 8px; height: 8px;
  border-radius: var(--border-radius-round);
  background: var(--color-danger);
}
.pagination {
  margin-top: var(--spacing-base);
  display: flex;
  justify-content: flex-end;
}
</style>
