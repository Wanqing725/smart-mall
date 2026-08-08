<template>
  <div class="admin-layout">
    <aside class="sidebar">
      <router-link to="/admin/dashboard" class="logo">
        <span class="logo-icon">S</span>
        <span class="logo-text">smart-mall Admin</span>
      </router-link>
      <nav class="menu">
        <router-link
          v-for="menu in menus"
          :key="menu.path"
          :to="menu.path"
          class="menu-item"
          :class="{ active: route.path.startsWith(menu.path) }"
        >
          <el-icon class="menu-icon"><component :is="menu.icon" /></el-icon>
          <span>{{ menu.title }}</span>
        </router-link>
      </nav>
    </aside>

    <div class="main">
      <header class="topbar">
        <el-breadcrumb separator="/">
          <el-breadcrumb-item :to="{ path: '/admin/dashboard' }">后台</el-breadcrumb-item>
          <el-breadcrumb-item>{{ route.meta.title || '' }}</el-breadcrumb-item>
        </el-breadcrumb>
        <div class="topbar-actions">
          <el-button circle :icon="dark ? Sunny : Moon" @click="themeStore.toggle()" />
          <el-dropdown trigger="click">
            <div class="admin-info">
              <el-avatar :size="30">{{ adminInitial }}</el-avatar>
              <span>{{ adminStore.user?.username }}</span>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="onLogout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </header>

      <div class="tabs">
        <div
          v-for="tab in tabs"
          :key="tab.path"
          class="tab"
          :class="{ active: route.path === tab.path }"
          @click="router.push(tab.path)"
        >
          {{ tab.title }}
          <el-icon class="tab-close" @click.stop="closeTab(tab)">
            <Close />
          </el-icon>
        </div>
      </div>

      <main class="content">
        <router-view />
      </main>
    </div>
  </div>
</template>

<script setup>
import { computed, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Close, DataAnalysis, Goods, Menu as MenuIcon, Flag, List, User, ChatLineSquare, Cpu, Bell, Picture, Key, Avatar, Document, Moon, Sunny } from '@element-plus/icons-vue'
import { useAdminStore } from '@/stores/admin'
import { useThemeStore } from '@/stores/theme'

const route = useRoute()
const router = useRouter()
const adminStore = useAdminStore()
const themeStore = useThemeStore()

const menus = [
  { path: '/admin/dashboard', title: '数据统计', icon: DataAnalysis },
  { path: '/admin/product', title: '商品管理', icon: Goods },
  { path: '/admin/category', title: '分类管理', icon: MenuIcon },
  { path: '/admin/brand', title: '品牌管理', icon: Flag },
  { path: '/admin/order', title: '订单管理', icon: List },
  { path: '/admin/user', title: '用户管理', icon: User },
  { path: '/admin/prompt', title: 'AI Prompt', icon: ChatLineSquare },
  { path: '/admin/model', title: 'AI Model', icon: Cpu },
  { path: '/admin/notice', title: '公告管理', icon: Bell },
  { path: '/admin/banner', title: 'Banner', icon: Picture },
  { path: '/admin/permission', title: '权限管理', icon: Key },
  { path: '/admin/admin-user', title: '管理员', icon: Avatar },
  { path: '/admin/log', title: '日志', icon: Document }
]

const tabs = ref([{ path: '/admin/dashboard', title: '数据统计' }])
const dark = computed(() => themeStore.dark)
const adminInitial = computed(() => (adminStore.user?.username || 'A').slice(0, 1).toUpperCase())

watch(
  () => route.fullPath,
  () => {
    const current = { path: route.path, title: route.meta.title || '' }
    if (current.path.startsWith('/admin/') && !tabs.value.some((tab) => tab.path === current.path)) {
      tabs.value.push(current)
    }
  },
  { immediate: true }
)

function closeTab(tab) {
  const index = tabs.value.findIndex((item) => item.path === tab.path)
  if (index === -1) return
  tabs.value.splice(index, 1)
  if (route.path === tab.path) {
    const target = tabs.value[index - 1] || tabs.value[0]
    router.push(target ? target.path : '/admin/dashboard')
  }
}

function onLogout() {
  adminStore.logout()
  router.push('/admin/login')
}
</script>

<style scoped>
.admin-layout {
  display: flex;
  height: 100vh;
  background: var(--color-bg);
}

.sidebar {
  width: 220px;
  flex-shrink: 0;
  background: var(--color-card);
  border-right: 1px solid var(--color-border);
  display: flex;
  flex-direction: column;
}

.logo {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 18px 16px;
  border-bottom: 1px solid var(--color-border);
}

.logo-icon {
  width: 34px;
  height: 34px;
  border-radius: 8px;
  background: var(--color-primary);
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 700;
}

.logo-text {
  font-weight: 700;
  color: var(--color-primary);
}

.menu {
  flex: 1;
  overflow-y: auto;
  padding: 10px 8px;
}

.menu-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 11px 14px;
  border-radius: 6px;
  color: var(--color-text-secondary);
  margin-bottom: 4px;
  transition: all 0.2s;
}

.menu-item:hover {
  color: var(--color-primary);
  background: var(--color-primary-light);
}

.menu-item.active {
  color: var(--color-primary);
  background: var(--color-primary-light);
  font-weight: 600;
}

.menu-icon {
  font-size: 16px;
}

.main {
  flex: 1;
  display: flex;
  flex-direction: column;
  min-width: 0;
}

.topbar {
  height: 56px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  background: var(--color-card);
  border-bottom: 1px solid var(--color-border);
}

.topbar-actions {
  display: flex;
  align-items: center;
  gap: 12px;
}

.admin-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
}

.tabs {
  display: flex;
  gap: 4px;
  padding: 8px 20px;
  background: var(--color-card);
  border-bottom: 1px solid var(--color-border);
  overflow-x: auto;
}

.tab {
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 5px 12px;
  border-radius: 4px;
  font-size: 13px;
  cursor: pointer;
  color: var(--color-text-secondary);
  background: var(--color-bg);
  white-space: nowrap;
}

.tab.active {
  color: var(--color-primary);
  background: var(--color-primary-light);
}

.tab-close {
  font-size: 12px;
}

.content {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
}

@media (max-width: 992px) {
  .sidebar {
    width: 64px;
  }

  .logo-text,
  .menu-item span {
    display: none;
  }
}
</style>
