import { defineStore } from 'pinia'
import { computed, ref } from 'vue'

/**
 * 用户状态（登录态 + 用户信息）
 */
export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const refreshToken = ref(localStorage.getItem('refreshToken') || '')
  const user = ref(JSON.parse(localStorage.getItem('user') || 'null'))

  const isLoggedIn = computed(() => Boolean(token.value))

  function setToken(value) {
    token.value = value
    localStorage.setItem('token', value)
  }

  function setRefreshToken(value) {
    refreshToken.value = value
    localStorage.setItem('refreshToken', value)
  }

  function setUser(value) {
    user.value = value
    localStorage.setItem('user', JSON.stringify(value))
  }

  function logout() {
    token.value = ''
    refreshToken.value = ''
    user.value = null
    localStorage.removeItem('token')
    localStorage.removeItem('refreshToken')
    localStorage.removeItem('user')
  }

  return { token, refreshToken, user, isLoggedIn, setToken, setRefreshToken, setUser, logout }
})
