import { ref, computed, watch } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getProductDetail } from '@/api/product'
import { getProductReviews } from '@/api/review'
import eventBus from '@/utils/eventBus'
import Decimal from 'decimal.js'

export function useProductDetail() {
  const route = useRoute()

  const product = ref(null)
  const reviews = ref([])
  const loading = ref(false)
  const error = ref(false)
  const quantity = ref(1)
  const selectedImage = ref(0)

  const productId = computed(() => route.params.id)

  // 折扣百分比
  const discountPercent = computed(() => {
    if (!product.value?.originalPrice || !product.value?.price) return 0
    const p = new Decimal(product.value.price)
    const o = new Decimal(product.value.originalPrice)
    if (o.eq(0)) return 0
    return new Decimal(1).minus(p.div(o)).times(100).round()
  })

  // 选中的图片 URL
  const currentImage = computed(() =>
    product.value?.images?.[selectedImage.value] ?? '',
  )

  // 切换缩略图
  function selectImage(index) {
    if (index >= 0 && index < (product.value?.images?.length ?? 0)) {
      selectedImage.value = index
    }
  }

  // 加入购物车
  function addToCart() {
    if (!product.value || product.value.stock <= 0) return
    eventBus.emit('cart:add', {
      product: product.value,
      quantity: quantity.value,
    })
    ElMessage.success(`已将 ${product.value.name} 加入购物车`)
  }

  // 加载数据
  async function fetch() {
    loading.value = true
    error.value = false
    try {
      const [prod, revs] = await Promise.all([
        getProductDetail(productId.value),
        getProductReviews(productId.value),
      ])
      product.value = prod
      reviews.value = Array.isArray(revs) ? revs : []
      quantity.value = 1
      selectedImage.value = 0
    } catch {
      error.value = true
    } finally {
      loading.value = false
    }
  }

  // id 变化时重新加载
  watch(productId, () => { fetch() }, { immediate: true })

  return {
    product,
    reviews,
    loading,
    error,
    quantity,
    selectedImage,
    discountPercent,
    currentImage,
    selectImage,
    addToCart,
    fetch,
  }
}
