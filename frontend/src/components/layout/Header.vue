<template>
  <header class="header">
    <div class="container header-inner">
      <router-link to="/" class="logo">
        <span class="logo-icon">S</span>
        <span class="logo-text">smart-mall</span>
      </router-link>

      <nav class="nav">
        <router-link
          v-for="item in navItems"
          :key="item.path"
          :to="item.path"
          class="nav-item"
          :class="{ active: isActive(item) }"
        >
          {{ item.label }}
          <el-badge
            v-if="item.badge && cartStore.count"
            :value="cartStore.count"
            :max="99"
            class="nav-badge"
          />
        </router-link>
      </nav>

      <SearchBar />

      <div class="actions">
        <el-button circle :icon="themeStore.dark ? Sunny : Moon" @click="themeStore.toggle()" />
        <template v-if="userStore.isLoggedIn">
          <el-dropdown trigger="click">
            <div class="user-info">
              <el-avatar :size="32" :src="userStore.user?.avatar">
                {{ avatarText }}
              </el-avatar>
              <span class="username">{{ userStore.user?.nickname || userStore.user?.username }}</span>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="router.push('/user')">个人中心</el-dropdown-item>
                <el-dropdown-item divided @click="onLogout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </template>
        <template v-else>
          <el-button text type="primary" @click="router.push('/login')">登录</el-button>
          <el-button text @click="router.push('/register')">注册</el-button>
        </template>
      </div>
    </div>
  </header>
</template>

<script setup>
import { computed, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import 'element-plus/es/components/message/style/css'
import { useUserStore } from '@/stores/user'
import { useCartStore } from '@/stores/cart'
import { useThemeStore } from '@/stores/theme'
import { logout as logoutApi } from '@/api/auth'
import SearchBar from '@/components/product/SearchBar.vue'
import { Moon, Sunny } from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const cartStore = useCartStore()
const themeStore = useThemeStore()

const navItems = [
  { path: '/', label: '首页' },
  { path: '/product', label: '商品' },
  { path: '/ai', label: 'AI导购' },
  { path: '/user', label: '个人中心' },
  { path: '/cart', label: '购物车', badge: true }
]

const avatarText = computed(() => {
  const name = userStore.user?.nickname || userStore.user?.username || 'U'
  return name.slice(0, 1).toUpperCase()
})

onMounted(() => {
  if (userStore.isLoggedIn) {
    cartStore.fetchCart()
  }
})

watch(
  () => userStore.isLoggedIn,
  (loggedIn) => {
    if (loggedIn) {
      cartStore.fetchCart()
    } else {
      cartStore.clearLocal()
    }
  }
)

function isActive(item) {
  if (item.path === '/') {
    return route.path === '/'
  }
  return route.path.startsWith(item.path)
}

async function onLogout() {
  try {
    await logoutApi()
  } catch {
    // 即使退出接口失败也清理本地登录态
  }
  userStore.logout()
  cartStore.clearLocal()
  ElMessage.success('已退出登录')
  router.push('/')
}
</script>

<style scoped>
.header {
  position: sticky;
  top: 0;
  z-index: 100;
  background: var(--color-card);
  box-shadow: var(--shadow-header);
}

.header-inner {
  display: flex;
  align-items: center;
  gap: 24px;
  height: var(--header-height);
}

.logo {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-shrink: 0;
}

.logo-icon {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 36px;
  height: 36px;
  border-radius: 8px;
  background: var(--color-primary);
  color: #fff;
  font-size: 20px;
  font-weight: 700;
}

.logo-text {
  font-size: 20px;
  font-weight: 700;
  color: var(--color-primary);
}

.nav {
  display: flex;
  gap: 4px;
  flex-shrink: 0;
}

.nav-item {
  padding: 6px 12px;
  border-radius: 6px;
  color: var(--color-text-secondary);
  transition: all 0.2s;
}

.nav-item:hover,
.nav-item.active {
  color: var(--color-primary);
  background: var(--color-primary-light);
}

.nav-badge {
  margin-left: 2px;
}

.actions {
  display: flex;
  align-items: center;
  gap: 4px;
  flex-shrink: 0;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 4px 8px;
  border-radius: 6px;
}

.user-info:hover {
  background: var(--color-bg);
}

.username {
  max-width: 96px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

@media (max-width: 992px) {
  .header-inner {
    gap: 12px;
  }

  .logo-text {
    display: none;
  }

  .nav-item {
    padding: 6px 8px;
  }
}

@media (max-width: 768px) {
  .header-inner {
    flex-wrap: wrap;
    height: auto;
    padding: 8px 16px;
    gap: 8px;
  }

  .search-bar {
    order: 3;
    flex-basis: 100%;
    max-width: none;
  }

  .nav {
    overflow-x: auto;
  }
}
</style>
