import { defineStore } from 'pinia'
import { ref } from 'vue'
import { ALL_PERMISSIONS } from '@/constants/permissions'

/**
 * 按钮权限：授予集合（后续可由后端权限数据驱动）
 */
export const usePermissionStore = defineStore('permission', () => {
  const granted = ref(new Set(ALL_PERMISSIONS))

  function has(code) {
    return granted.value.has(code)
  }

  return { granted, has }
})
