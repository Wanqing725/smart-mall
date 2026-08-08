import { defineStore } from 'pinia'
import { ref } from 'vue'

/**
 * 主题状态（亮色/暗色）
 */
export const useThemeStore = defineStore('theme', () => {
  const dark = ref(localStorage.getItem('theme') === 'dark')

  function apply() {
    document.documentElement.classList.toggle('dark', dark.value)
    localStorage.setItem('theme', dark.value ? 'dark' : 'light')
  }

  function toggle() {
    dark.value = !dark.value
    apply()
  }

  apply()

  return { dark, toggle }
})
