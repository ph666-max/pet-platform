import { ref, computed, onMounted, onUnmounted } from 'vue'

export function useResponsive() {
  const width = ref(window.innerWidth)

  const isDesktop = computed(() => width.value >= 1366)
  const isTablet = computed(() => width.value >= 992 && width.value < 1366)
  const isMobile = computed(() => width.value < 992)

  function onResize() {
    width.value = window.innerWidth
  }

  onMounted(() => window.addEventListener('resize', onResize))
  onUnmounted(() => window.removeEventListener('resize', onResize))

  return { width, isDesktop, isTablet, isMobile }
}
