import { defineStore } from 'pinia'
import { ref } from 'vue'
import { getMyFoster, checkinFoster, cancelFoster, settleFoster } from '@/api/foster'

export const useFosterStore = defineStore('foster', () => {
  const records = ref([])
  const loading = ref(false)

  async function fetchRecords() {
    loading.value = true
    try {
      const data = await getMyFoster()
      // 后端返回 List<FosterRecordVO>，拦截器已解包
      records.value = Array.isArray(data) ? data : (data?.records || [])
    } catch {
      records.value = []
    } finally {
      loading.value = false
    }
  }

  async function addRecord(r) {
    const result = await checkinFoster(r)
    records.value.unshift(result)
    return result
  }

  async function cancelRecord(id) {
    await cancelFoster(id)
    const r = records.value.find(r => r.id === id)
    if (r) r.status = 99
  }

  async function settleRecord(id, actualCheckOutDate) {
    await settleFoster(id)
    const r = records.value.find(r => r.id === id)
    if (r) {
      r.status = 30
      r.actualCheckOutDate = actualCheckOutDate || new Date().toISOString()
    }
  }

  function updateStatus(id, status) {
    const r = records.value.find(r => r.id === id)
    if (r) r.status = status
  }

  return { records, loading, fetchRecords, addRecord, updateStatus, cancelRecord, settleRecord }
})
