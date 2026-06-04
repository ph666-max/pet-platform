import { useUserStore } from '@/stores/user'

export default {
  mounted(el, binding) {
    const store = useUserStore()
    const perm = binding.value
    if (!perm) return
    if (store.hasPermission(perm)) return

    if (binding.arg === 'disabled') {
      el.setAttribute('disabled', 'true')
      el.classList.add('is-disabled')
    } else {
      el.style.display = 'none'
    }
  },
}
