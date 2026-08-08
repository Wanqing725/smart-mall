import { defineStore } from 'pinia'
import { computed, ref } from 'vue'

/**
 * 管理员登录态
 */
export const useAdminStore = defineStore('admin', () => {
  const token = ref(localStorage.getItem('adminToken') || '')
  const user = ref(JSON.parse(localStorage.getItem('adminUser') || 'null'))
  const isLoggedIn = computed(() => Boolean(token.value))

  function setLogin(data) {
    token.value = data.accessToken
    user.value = data.admin
    localStorage.setItem('adminToken', data.accessToken)
    localStorage.setItem('adminUser', JSON.stringify(data.admin))
  }

  function logout() {
    token.value = ''
    user.value = null
    localStorage.removeItem('adminToken')
    localStorage.removeItem('adminUser')
  }

  return { token, user, isLoggedIn, setLogin, logout }
})
