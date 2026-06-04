import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { createBooking, getTimeSlots as apiGetTimeSlots } from '@/api/booking'
import { getServiceList, getStoreList } from '@/api/service'
import { usePetStore } from '@/stores/pet'
import { useAuthStore } from '@/stores/auth'
import { useUIStore } from '@/stores/ui'
import { mockServices } from '@/mock/data'
import dayjs from 'dayjs'

const USE_MOCK = import.meta.env.VITE_USE_MOCK === 'true'

export function useBooking() {
  const authStore = useAuthStore()
  const petStore = usePetStore()
  const uiStore = useUIStore()

  const selectedService = ref(null)
  const selectedStoreId = ref(null)
  const selectedPetId = ref(null)
  const selectedDate = ref('')
  const selectedTimeSlot = ref('')
  const note = ref('')
  const timeSlots = ref([])
  const submitting = ref(false)
  const bookingSuccess = ref(false)
  const bookingResult = ref(null)
  const services = ref(USE_MOCK ? mockServices : [])
  const stores = ref([])

  const availableDates = computed(() =>
    Array.from({ length: 7 }, (_, i) => {
      const d = dayjs().add(i + 1, 'day')
      return { value: d.format('YYYY-MM-DD'), label: d.format('M月D日 (ddd)') }
    }),
  )

  const pets = computed(() => petStore.pets)

  const selectedPet = computed(() =>
    pets.value.find(p => p.id === selectedPetId.value) || null,
  )

  const canSubmit = computed(() =>
    selectedService.value && selectedStoreId.value && selectedPetId.value &&
    selectedDate.value && selectedTimeSlot.value && !submitting.value,
  )

  // 用 == 松散比较，兼容 URL 传来的字符串 ID 和 API 返回的数字 ID
  const serviceInfo = computed(() =>
    selectedService.value
      ? services.value.find(s => String(s.id) === String(selectedService.value))
      : null,
  )

  const selectedStore = computed(() =>
    stores.value.find(s => String(s.id) === String(selectedStoreId.value)) || null,
  )

  async function loadServices() {
    if (USE_MOCK) return
    try {
      const data = await getServiceList()
      services.value = Array.isArray(data) ? data : []
    } catch {}
  }

  async function loadStores() {
    try {
      const data = await getStoreList()
      stores.value = Array.isArray(data) ? data : []
      // 只有一家门店时自动选中
      if (stores.value.length === 1 && !selectedStoreId.value) {
        selectedStoreId.value = stores.value[0].id
      }
    } catch {}
  }

  async function loadTimeSlots() {
    if (!selectedDate.value) { timeSlots.value = []; return }

    const storeId = selectedStoreId.value
    const serviceType = serviceInfo.value?.type

    // 有门店时尝试后端 API
    if (storeId) {
      try {
        const slots = await apiGetTimeSlots(storeId, selectedDate.value)
        if (Array.isArray(slots) && slots.length > 0) {
          timeSlots.value = slots
          return
        }
      } catch {}
    }

    // 无门店或后端没数据 → 生成默认时段
    timeSlots.value = generateDefaultSlots(serviceType)
  }

  function generateDefaultSlots(serviceType) {
    if (serviceType === 'boarding') return []

    const isVaccine = serviceType === 'vaccine'
    if (isVaccine) {
      // 疫苗：30分钟间隔
      const slots = []
      for (let h = 9; h < 18; h++) {
        const from = String(h).padStart(2, '0') + ':00'
        const mid = String(h).padStart(2, '0') + ':30'
        const to = String(h + 1).padStart(2, '0') + ':00'
        slots.push({ time: `${from}-${mid}`, available: true })
        slots.push({ time: `${mid}-${to}`, available: true })
      }
      return slots
    }

    // 普通服务：2小时间隔，对齐后端 DEFAULT_TIME_SLOTS
    return [
      { time: '09:00-11:00', available: true },
      { time: '11:00-13:00', available: true },
      { time: '14:00-16:00', available: true },
      { time: '16:00-18:00', available: true },
    ]
  }

  async function submitBooking() {
    if (!canSubmit.value) return

    if (!authStore.isLoggedIn) {
      uiStore.openLogin()
      return
    }

    submitting.value = true
    try {
      const timeParts = selectedTimeSlot.value.split('-')
      const result = await createBooking({
        storeId: Number(selectedStoreId.value),
        petId: Number(selectedPetId.value),
        serviceType: serviceInfo.value?.type || '',
        bookingDate: selectedDate.value,
        timeStart: timeParts[0] || '',
        timeEnd: timeParts[1] || '',
      })
      bookingResult.value = result
      bookingSuccess.value = true
      ElMessage.success('预约成功')
    } catch (e) {
      ElMessage.error(e.message || '预约失败，请稍后重试')
    } finally {
      submitting.value = false
    }
  }

  function reset() {
    selectedService.value = null
    selectedStoreId.value = null
    selectedPetId.value = null
    selectedDate.value = ''
    selectedTimeSlot.value = ''
    note.value = ''
    timeSlots.value = []
    bookingSuccess.value = false
    bookingResult.value = null
  }

  onMounted(() => {
    loadServices()
    loadStores()
    petStore.fetchPets()
  })

  return {
    selectedService,
    selectedStoreId,
    selectedPetId,
    selectedDate,
    selectedTimeSlot,
    note,
    timeSlots,
    submitting,
    bookingSuccess,
    bookingResult,
    services,
    stores,
    serviceInfo,
    selectedStore,
    pets,
    selectedPet,
    availableDates,
    canSubmit,
    loadTimeSlots,
    submitBooking,
    reset,
  }
}
