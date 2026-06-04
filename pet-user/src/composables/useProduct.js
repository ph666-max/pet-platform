import { ref, computed, watch } from 'vue'
import { getProductList, getCategoryList } from '@/api/product'

// 价格区间
const PRICE_RANGES = [
  { value: 'all', label: '全部', min: 0, max: Infinity },
  { value: '0-100', label: '0-100元', min: 0, max: 100 },
  { value: '100-300', label: '100-300元', min: 100, max: 300 },
  { value: '300-500', label: '300-500元', min: 300, max: 500 },
  { value: '500+', label: '500元以上', min: 500, max: Infinity },
]

// 排序选项
const SORT_OPTIONS = [
  { label: '默认', value: '' },
  { label: '价格从低到高', value: 'price_asc' },
  { label: '价格从高到低', value: 'price_desc' },
  { label: '销量优先', value: 'sales_desc' },
]

export function useProduct() {
  // ===== 筛选状态 =====
  const searchKeyword = ref('')
  const selectedCategories = ref([])
  const selectedBrands = ref([])
  const selectedPriceRange = ref('all')
  const sortOption = ref('')

  // ===== 数据状态 =====
  const products = ref([])
  const total = ref(0)
  const loading = ref(false)
  const error = ref(false)
  const currentPage = ref(1)
  const pageSize = ref(20)
  const categories = ref([])
  const brands = ref([])

  // ===== 计算属性 =====
  const activePriceRange = computed(() =>
    PRICE_RANGES.find(r => r.value === selectedPriceRange.value) || PRICE_RANGES[0],
  )

  const hasActiveFilters = computed(() =>
    selectedCategories.value.length > 0
    || selectedBrands.value.length > 0
    || selectedPriceRange.value !== 'all',
  )

  const priceRanges = PRICE_RANGES
  const sortOptions = SORT_OPTIONS

  // 递归展开分类树为扁平列表
  function flattenCategories(list) {
    const result = []
    for (const c of list) {
      result.push({ value: c.id, label: c.name })
      if (c.children?.length) {
        result.push(...flattenCategories(c.children))
      }
    }
    return result
  }

  // 加载分类列表
  async function loadCategories() {
    try {
      const data = await getCategoryList()
      if (Array.isArray(data)) {
        categories.value = flattenCategories(data)
      }
    } catch {
      // 分类加载失败不影响商品展示
    }
  }

  // 加载所有品牌（从全量商品中提取）
  async function loadBrands() {
    try {
      const data = await getProductList({ page: 1, size: 1000 })
      if (data.records?.length > 0) {
        const brandSet = new Set()
        data.records.forEach(p => { if (p.brand) brandSet.add(p.brand) })
        brands.value = Array.from(brandSet).sort()
      }
    } catch {
      // 品牌加载失败不影响商品展示
    }
  }

  // ===== 防抖搜索 =====
  let debounceTimer = null
  watch(searchKeyword, () => {
    clearTimeout(debounceTimer)
    debounceTimer = setTimeout(() => {
      currentPage.value = 1
      fetchProducts()
    }, 300)
  })

  // ===== 方法 =====
  async function fetchProducts() {
    loading.value = true
    error.value = false

    try {
      const params = {
        page: currentPage.value,
        size: pageSize.value,
      }
      if (searchKeyword.value) params.name = searchKeyword.value
      if (selectedCategories.value.length > 0) params.categoryIds = selectedCategories.value
      if (selectedBrands.value.length > 0) params.brand = selectedBrands.value[0]
      if (activePriceRange.value.min > 0) params.minPrice = activePriceRange.value.min
      if (activePriceRange.value.max !== Infinity) params.maxPrice = activePriceRange.value.max
      if (sortOption.value) params.sort = sortOption.value

      const data = await getProductList(params)
      products.value = data.records || []
      total.value = data.total || 0
    } catch {
      error.value = true
    } finally {
      loading.value = false
    }
  }

  function clearFilters() {
    selectedCategories.value = []
    selectedBrands.value = []
    selectedPriceRange.value = 'all'
    searchKeyword.value = ''
    sortOption.value = ''
    currentPage.value = 1
    fetchProducts()
  }

  function handlePageChange(page) {
    currentPage.value = page
    fetchProducts()
  }

  function handleSortChange(sort) {
    sortOption.value = sort
    currentPage.value = 1
    fetchProducts()
  }

  // 初始化
  loadCategories()
  loadBrands()

  return {
    // 筛选状态
    searchKeyword,
    selectedCategories,
    selectedBrands,
    selectedPriceRange,
    sortOption,
    // 数据状态
    products,
    total,
    loading,
    error,
    currentPage,
    pageSize,
    // 计算属性
    hasActiveFilters,
    activePriceRange,
    priceRanges,
    brands,
    categories,
    sortOptions,
    // 方法
    fetchProducts,
    clearFilters,
    handlePageChange,
    handleSortChange,
    loadCategories,
  }
}
