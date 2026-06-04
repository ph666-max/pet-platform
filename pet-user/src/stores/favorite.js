import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

export const useFavoriteStore = defineStore(
  'favorite',
  () => {
    const products = ref([])
    const pets = ref([])

    function isProductFav(productId) {
      return products.value.some(p => p.id === productId)
    }

    function isPetFav(petId) {
      return pets.value.some(p => p.id === petId)
    }

    function toggleProduct(product) {
      const idx = products.value.findIndex(p => p.id === product.id)
      if (idx >= 0) {
        products.value.splice(idx, 1)
      } else {
        products.value.push({ ...product })
      }
    }

    function togglePet(pet) {
      const idx = pets.value.findIndex(p => p.id === pet.id)
      if (idx >= 0) {
        pets.value.splice(idx, 1)
      } else {
        pets.value.push({ ...pet })
      }
    }

    function removeProduct(id) {
      products.value = products.value.filter(p => p.id !== id)
    }

    function removePet(id) {
      pets.value = pets.value.filter(p => p.id !== id)
    }

    return {
      products,
      pets,
      isProductFav,
      isPetFav,
      toggleProduct,
      togglePet,
      removeProduct,
      removePet,
    }
  },
  {
    persist: {
      key: 'pet-favorites',
      storage: localStorage,
    },
  },
)
