<template>
  <div class="book-page">
    <!-- 成功页 -->
    <template v-if="booking.bookingSuccess.value">
      <el-result
        icon="success"
        title="预约成功"
        sub-title="请在订单中完成支付，并按时到店"
      >
        <template #extra>
          <el-button type="primary" @click="$router.push('/orders')">查看订单</el-button>
          <el-button @click="$router.push('/services')">继续预约</el-button>
        </template>
      </el-result>
    </template>

    <!-- 预约表单 -->
    <template v-else>
      <h1 class="page-title">服务预约</h1>

      <!-- 已选服务信息（只读展示） -->
      <el-card v-if="booking.serviceInfo.value" class="section info-card">
        <div class="info-row">
          <span class="info-label">服务项目</span>
          <span class="info-value">
            {{ booking.serviceInfo.value.name }}
            <el-tag :type="typeTagMap[booking.serviceInfo.value.type]" size="small" style="margin-left:8px">
              {{ SERVICE_TYPE_MAP[booking.serviceInfo.value.type] }}
            </el-tag>
          </span>
          <span class="info-price">¥{{ booking.serviceInfo.value.price }}</span>
        </div>
      </el-card>

      <!-- 选择门店 -->
      <el-card class="section">
        <template #header><h3><el-icon><OfficeBuilding /></el-icon> 选择门店</h3></template>
        <el-select v-model="booking.selectedStoreId.value" placeholder="请选择门店" style="width:100%">
          <el-option
            v-for="s in booking.stores.value"
            :key="s.id"
            :label="s.name"
            :value="s.id"
          >
            <span>{{ s.name }}</span>
            <span v-if="s.address" style="color:var(--text-secondary);font-size:12px;margin-left:8px">{{ s.address }}</span>
          </el-option>
        </el-select>
      </el-card>

      <!-- 选宠物 -->
      <el-card class="section">
        <template #header><h3><el-icon><Guide /></el-icon> 选择宠物</h3></template>
        <template v-if="booking.pets.value.length === 0">
          <el-empty description="您还没有添加宠物">
            <el-button type="primary" @click="$router.push('/profile/pets')">去添加宠物</el-button>
          </el-empty>
        </template>
        <template v-else>
          <el-select v-model="booking.selectedPetId.value" placeholder="请选择要服务的宠物" style="width:100%">
            <el-option
              v-for="p in booking.pets.value"
              :key="p.id"
              :label="`${p.name} (${p.breed}, ${p.gender === 'male' ? '公' : '母'})`"
              :value="p.id"
            />
          </el-select>
          <el-button class="add-pet-btn" @click="$router.push('/profile/pets')">
            + 添加新宠物
          </el-button>
        </template>
      </el-card>

      <!-- Step 3 — 选日期 -->
      <el-card class="section">
        <template #header><h3><el-icon><Calendar /></el-icon> 选择日期</h3></template>
        <div class="date-grid">
          <button
            v-for="d in booking.availableDates.value"
            :key="d.value"
            class="date-btn"
            :class="{ active: booking.selectedDate.value === d.value }"
            @click="onDateSelect(d.value)"
          >{{ d.label }}</button>
        </div>
      </el-card>

      <!-- Step 4 — 选时段 -->
      <el-card class="section">
        <template #header><h3><el-icon><Clock /></el-icon> 选择时间段</h3></template>
        <div v-if="!booking.selectedDate.value" class="empty-msg" style="padding:20px 0;justify-content:center">
          请先选择日期
        </div>
        <template v-else>
          <div class="slot-grid">
            <button
              v-for="s in booking.timeSlots.value"
              :key="s.time"
              class="slot-btn"
              :class="{ active: booking.selectedTimeSlot.value === s.time, disabled: !s.available }"
              :disabled="!s.available"
              @click="s.available && (booking.selectedTimeSlot.value = s.time)"
            >{{ s.time }}<span v-if="!s.available" class="full-tag">已约满</span></button>
          </div>
          <div v-if="booking.timeSlots.value.length > 0 && booking.timeSlots.value.every(s => !s.available)" class="empty-msg">
            <el-icon><WarningFilled /></el-icon> 该日期已满，请选择其他日期
          </div>
          <div v-if="booking.timeSlots.value.length === 0" class="empty-msg" style="padding:20px 0;justify-content:center">
            暂无可选时段
          </div>
        </template>
        <el-input v-model="booking.note.value" type="textarea" :rows="3" placeholder="请输入特殊需求或注意事项（选填）" style="margin-top:16px" />
      </el-card>

      <!-- 汇总 & 提交 -->
      <el-card class="section summary-section">
        <div class="summary-info">
          <div class="s-line"><span>服务项目</span><span>{{ booking.serviceInfo.value?.name || '-' }}</span></div>
          <div class="s-line"><span>预约门店</span><span>{{ booking.selectedStore.value?.name || '-' }}</span></div>
          <div class="s-line"><span>服务宠物</span><span>{{ booking.selectedPet.value?.name || '-' }}</span></div>
          <div class="s-line"><span>预约日期</span><span>{{ booking.selectedDate.value || '-' }}</span></div>
          <div class="s-line"><span>预约时间</span><span>{{ booking.selectedTimeSlot.value || '-' }}</span></div>
          <el-divider />
          <div class="s-line total"><span>应付金额</span><span class="final-price">¥{{ booking.serviceInfo.value?.price || 0 }}</span></div>
        </div>
        <el-button type="primary" size="large" style="width:100%;margin-top:16px" :loading="booking.submitting.value" :disabled="!booking.canSubmit.value" @click="booking.submitBooking()">
          确认预约
        </el-button>
      </el-card>
    </template>
  </div>
</template>

<script setup>
import { onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { Guide, Calendar, Clock, WarningFilled, OfficeBuilding } from '@element-plus/icons-vue'
import { useBooking } from '@/composables/useBooking'
import { SERVICE_TYPE_MAP } from '@/utils/constants'

const route = useRoute()
const booking = useBooking()
const typeTagMap = { grooming: '', bath: 'success', boarding: 'warning', vaccine: 'danger' }

onMounted(() => {
  const sid = route.query.service
  if (sid) {
    booking.selectedService.value = sid
  }
})

function onDateSelect(date) {
  booking.selectedDate.value = date
  booking.selectedTimeSlot.value = ''
  booking.loadTimeSlots()
}
</script>

<style scoped>
.book-page { max-width: 680px; margin: 0 auto; padding: 24px 16px 40px; }
.page-title { font-size: 24px; font-weight: 700; margin: 0 0 24px; }
.section { margin-bottom: 16px; }
.section h3 { margin: 0; font-size: 16px; display: flex; align-items: center; gap: 6px; }

/* 服务信息卡 */
.info-card { background: #f0f7ff; }
.info-row { display: flex; align-items: center; gap: 12px; }
.info-label { color: var(--text-secondary); font-size: var(--el-font-size-small); white-space: nowrap; }
.info-value { flex: 1; font-weight: 600; font-size: 16px; display: flex; align-items: center; }
.info-price { font-size: 22px; font-weight: 700; color: var(--color-price); white-space: nowrap; }

.date-grid { display: grid; grid-template-columns: repeat(7, 1fr); gap: 8px; }
.date-btn { padding: 10px 8px; border: 2px solid var(--border-color); border-radius: 8px; background: #fff; cursor: pointer; text-align: center; font-size: var(--el-font-size-small); transition: all var(--transition-fast); }
.date-btn:hover { border-color: var(--el-color-primary); }
.date-btn.active { border-color: var(--el-color-primary); background: #ecf5ff; color: var(--el-color-primary); font-weight: 600; }
.slot-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(140px, 1fr)); gap: 8px; }
.slot-btn { padding: 12px; border: 2px solid var(--border-color); border-radius: 8px; background: #fff; cursor: pointer; text-align: center; font-size: var(--el-font-size-base); transition: all var(--transition-fast); position: relative; }
.slot-btn:hover:not(.disabled) { border-color: var(--el-color-primary); }
.slot-btn.active { border-color: var(--el-color-primary); background: #ecf5ff; color: var(--el-color-primary); font-weight: 600; }
.slot-btn.disabled { background: var(--bg-stripe); color: var(--text-placeholder); cursor: not-allowed; border-color: var(--border-color); }
.full-tag { display: block; font-size: var(--el-font-size-extra-small); color: var(--text-placeholder); margin-top: 2px; }
.empty-msg { margin-top: 8px; color: var(--el-color-warning); font-size: var(--el-font-size-small); display: flex; align-items: center; gap: 4px; }
.add-pet-btn { margin-top: 12px; width: 100%; border-style: dashed; }
.summary-section { position: sticky; bottom: 16px; }
.s-line { display: flex; justify-content: space-between; margin-bottom: 8px; }
.s-line.total { font-size: 16px; font-weight: 600; }
.final-price { color: var(--color-price); font-size: 22px; font-weight: 700; }
</style>
