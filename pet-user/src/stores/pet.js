import { defineStore } from 'pinia'
import { ref } from 'vue'
import { getMyPets, createPet, updatePet as updatePetApi, deletePet as deletePetApi } from '@/api/pet'

export const usePetStore = defineStore('pet', () => {
  const pets = ref([])
  const loading = ref(false)

  async function fetchPets() {
    loading.value = true
    try {
      const data = await getMyPets()
      pets.value = Array.isArray(data) ? data : []
    } catch {
    } finally {
      loading.value = false
    }
  }

  async function addPet(pet) {
    try {
      const result = await createPet(pet)
      pets.value.push(result || pet)
    } catch {
      pets.value.push({ ...pet, id: Date.now() })
    }
  }

  async function updatePet(id, data) {
    try {
      await updatePetApi(id, data)
      const p = pets.value.find(p => p.id === id)
      if (p) Object.assign(p, data)
    } catch {
      const p = pets.value.find(p => p.id === id)
      if (p) Object.assign(p, data)
    }
  }

  async function deletePet(id) {
    try {
      await deletePetApi(id)
    } catch {
    }
    pets.value = pets.value.filter(p => p.id !== id)
  }

  return { pets, loading, fetchPets, addPet, updatePet, deletePet }
})
