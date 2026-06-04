import { ref } from 'vue'

/**
 * 通用表格数据管理
 * @param {Function} fetchFn - (params) => Promise<{ data: { records, total } }>
 */
export function useTable(fetchFn, defaultParams = {}) {
  const loading = ref(false)
  const error = ref(false)
  const list = ref([])
  const total = ref(0)
  const page = ref(1)
  const size = ref(20)
  const searchForm = ref({ ...defaultParams })

  async function fetchData() {
    loading.value = true
    error.value = false
    try {
      const res = await fetchFn({
        page: page.value,
        size: size.value,
        ...searchForm.value,
      })
      list.value = res.data?.records || []
      total.value = res.data?.total || 0
    } catch {
      error.value = true
    } finally {
      loading.value = false
    }
  }

  function onSearch() {
    page.value = 1
    fetchData()
  }

  function onReset() {
    searchForm.value = { ...defaultParams }
    onSearch()
  }

  function onPageChange(p) {
    page.value = p
    fetchData()
  }

  return { loading, error, list, total, page, size, searchForm, fetchData, onSearch, onReset, onPageChange }
}
