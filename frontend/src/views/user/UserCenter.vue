<template>
  <div class="user-center container">
    <div class="center-layout">
      <aside class="sidebar">
        <AvatarUploader
          v-model="avatarUrl"
          :nickname="userStore.user?.nickname || userStore.user?.username"
        />
        <p class="sidebar-name">{{ userStore.user?.nickname || userStore.user?.username }}</p>
        <nav class="menu">
          <div
            v-for="item in menuItems"
            :key="item.key"
            class="menu-item"
            :class="{ active: activeSection === item.key }"
            @click="onMenuClick(item)"
          >
            {{ item.label }}
          </div>
        </nav>
        <el-button class="logout-btn" @click="onLogout">退出登录</el-button>
      </aside>

      <main class="content">
        <!-- 个人资料 -->
        <section v-if="activeSection === 'profile'" class="panel">
          <h3 class="panel-title">个人资料</h3>
          <div class="profile-row">
            <span class="label">头像</span>
            <AvatarUploader v-model="avatarUrl" :nickname="nicknameText" />
          </div>
          <div class="profile-row">
            <span class="label">用户名</span>
            <span>{{ userStore.user?.username }}</span>
          </div>
          <div class="profile-row">
            <span class="label">昵称</span>
            <div class="inline-form">
              <el-input v-model="nickname" style="width: 220px" maxlength="32" />
              <el-button type="primary" :loading="nicknameSaving" @click="saveNickname">
                保存
              </el-button>
            </div>
          </div>
        </section>

        <!-- 修改密码 -->
        <section v-if="activeSection === 'password'" class="panel">
          <h3 class="panel-title">修改密码</h3>
          <el-form ref="pwdFormRef" :model="pwdForm" :rules="pwdRules" label-width="90px" style="max-width: 420px">
            <el-form-item label="原密码" prop="oldPassword">
              <el-input v-model="pwdForm.oldPassword" type="password" show-password />
            </el-form-item>
            <el-form-item label="新密码" prop="newPassword">
              <el-input v-model="pwdForm.newPassword" type="password" show-password />
            </el-form-item>
            <el-form-item label="确认密码" prop="confirmPassword">
              <el-input v-model="pwdForm.confirmPassword" type="password" show-password />
            </el-form-item>
            <el-button type="primary" :loading="pwdSaving" @click="savePassword">确认修改</el-button>
          </el-form>
        </section>

        <!-- 收货地址 -->
        <section v-if="activeSection === 'address'" class="panel">
          <div class="panel-head">
            <h3 class="panel-title">收货地址</h3>
            <el-button type="primary" @click="openAddressDialog()">新增地址</el-button>
          </div>
          <Loading v-if="addressLoading" :rows="3" :min-height="180" />
          <Empty v-else-if="!addresses.length" description="暂无收货地址" />
          <div v-else class="address-list">
            <div v-for="address in addresses" :key="address.id" class="address-item">
              <div class="address-main" @click="setDefault(address)">
                <div class="address-head">
                  <span class="address-name">{{ address.receiverName }}</span>
                  <span class="address-phone">{{ address.receiverPhone }}</span>
                  <el-tag v-if="address.isDefault === 1" size="small" type="primary">默认</el-tag>
                </div>
                <p class="address-detail">
                  {{ address.province }}{{ address.city }}{{ address.district }}{{ address.detailAddress }}
                </p>
              </div>
              <div class="address-actions">
                <el-button text @click="openAddressDialog(address)">编辑</el-button>
                <el-button text type="danger" @click="removeAddress(address)">删除</el-button>
              </div>
            </div>
          </div>
          <AddressDialog v-model="addressDialogVisible" :address="editingAddress" @saved="loadAddresses" />
        </section>

        <!-- 浏览记录 -->
        <section v-if="activeSection === 'browse'" class="panel">
          <h3 class="panel-title">浏览记录</h3>
          <Loading v-if="browseLoading" :rows="3" :min-height="180" />
          <Empty v-else-if="!browseRecords.length" description="暂无浏览记录" />
          <template v-else>
            <div class="card-grid">
              <HistoryCard v-for="item in browseRecords" :key="item.id" :item="item" />
            </div>
            <Pagination :current-page="browsePage" :page-size="10" :total="browseTotal" @change="onBrowsePage" />
          </template>
        </section>

        <!-- 商品收藏 -->
        <section v-if="activeSection === 'favorite'" class="panel">
          <h3 class="panel-title">商品收藏</h3>
          <Loading v-if="favoriteLoading" :rows="3" :min-height="180" />
          <Empty v-else-if="!favoriteRecords.length" description="暂无收藏商品" />
          <template v-else>
            <div class="card-grid">
              <FavoriteCard
                v-for="item in favoriteRecords"
                :key="item.id"
                :item="item"
                @remove="removeFavorite"
              />
            </div>
            <Pagination :current-page="favoritePage" :page-size="10" :total="favoriteTotal" @change="onFavoritePage" />
          </template>
        </section>

        <!-- 优惠券 -->
        <section v-if="activeSection === 'coupon'" class="panel">
          <h3 class="panel-title">我的优惠券</h3>
          <Loading v-if="couponLoading" :rows="2" :min-height="120" />
          <Empty v-else-if="!coupons.length" description="暂无可用优惠券" />
          <div v-else class="coupon-grid">
            <CouponCard v-for="coupon in coupons" :key="coupon.id" :coupon="coupon" />
          </div>
        </section>

        <!-- 我的订单 -->
        <section v-if="activeSection === 'order'" class="panel order-panel">
          <h3 class="panel-title">我的订单</h3>
          <p class="order-desc">查看订单状态、物流与历史订单</p>
          <el-button type="primary" size="large" @click="router.push('/order')">
            进入订单中心
          </el-button>
        </section>
      </main>
    </div>
  </div>
</template>

<script setup>
import { computed, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import 'element-plus/es/components/message/style/css'
import 'element-plus/es/components/message-box/style/css'
import { useUserStore } from '@/stores/user'
import { useCartStore } from '@/stores/cart'
import {
  deleteAddress,
  getAddressList,
  getBrowseHistoryPage,
  setDefaultAddress,
  updateNickname,
  updatePassword
} from '@/api/user'
import { getFavoritePage, removeFavorite as removeFavoriteApi } from '@/api/product'
import { getUsableCoupons } from '@/api/order'
import { logout as logoutApi } from '@/api/auth'
import AvatarUploader from '@/components/user/AvatarUploader.vue'
import AddressDialog from '@/components/user/AddressDialog.vue'
import FavoriteCard from '@/components/user/FavoriteCard.vue'
import HistoryCard from '@/components/user/HistoryCard.vue'
import CouponCard from '@/components/user/CouponCard.vue'
import Loading from '@/components/common/Loading.vue'
import Empty from '@/components/common/Empty.vue'
import Pagination from '@/components/common/Pagination.vue'

const router = useRouter()
const userStore = useUserStore()
const cartStore = useCartStore()

const activeSection = ref('profile')
const menuItems = [
  { key: 'profile', label: '个人资料' },
  { key: 'password', label: '修改密码' },
  { key: 'address', label: '收货地址' },
  { key: 'browse', label: '浏览记录' },
  { key: 'favorite', label: '商品收藏' },
  { key: 'coupon', label: '我的优惠券' },
  { key: 'order', label: '我的订单' }
]

const avatarUrl = ref(userStore.user?.avatar || '')
const nickname = ref(userStore.user?.nickname || '')
const nicknameText = computed(() => nickname.value || userStore.user?.username || 'U')
const nicknameSaving = ref(false)

const pwdFormRef = ref()
const pwdForm = ref({ oldPassword: '', newPassword: '', confirmPassword: '' })
const pwdSaving = ref(false)
const pwdRules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 64, message: '密码长度需在6-64位之间', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== pwdForm.value.newPassword) {
          callback(new Error('两次输入的密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

const addresses = ref([])
const addressLoading = ref(false)
const addressDialogVisible = ref(false)
const editingAddress = ref(null)

const browseRecords = ref([])
const browseTotal = ref(0)
const browsePage = ref(1)
const browseLoading = ref(false)

const favoriteRecords = ref([])
const favoriteTotal = ref(0)
const favoritePage = ref(1)
const favoriteLoading = ref(false)

const coupons = ref([])
const couponLoading = ref(false)

function onMenuClick(item) {
  activeSection.value = item.key
  if (item.key === 'address') loadAddresses()
  if (item.key === 'browse') loadBrowse(1)
  if (item.key === 'favorite') loadFavorites(1)
  if (item.key === 'coupon') loadCoupons()
}

async function saveNickname() {
  if (!nickname.value.trim()) {
    ElMessage.warning('昵称不能为空')
    return
  }
  nicknameSaving.value = true
  try {
    await updateNickname({ nickname: nickname.value.trim() })
    const user = { ...userStore.user, nickname: nickname.value.trim() }
    userStore.setUser(user)
    ElMessage.success('昵称已更新')
  } catch {
    // 错误提示已统一处理
  } finally {
    nicknameSaving.value = false
  }
}

async function savePassword() {
  await pwdFormRef.value.validate()
  pwdSaving.value = true
  try {
    await updatePassword(pwdForm.value)
    ElMessage.success('密码修改成功，请重新登录')
    userStore.logout()
    cartStore.clearLocal()
    router.push('/login')
  } catch {
    // 错误提示已统一处理
  } finally {
    pwdSaving.value = false
  }
}

async function loadAddresses() {
  addressLoading.value = true
  try {
    const res = await getAddressList()
    addresses.value = res.data || []
  } catch {
    addresses.value = []
  } finally {
    addressLoading.value = false
  }
}

function openAddressDialog(address = null) {
  editingAddress.value = address
  addressDialogVisible.value = true
}

async function setDefault(address) {
  if (address.isDefault === 1) return
  try {
    await setDefaultAddress(address.id)
    ElMessage.success('已设为默认地址')
    loadAddresses()
  } catch {
    // 错误提示已统一处理
  }
}

async function removeAddress(address) {
  try {
    await ElMessageBox.confirm(`确定删除该地址吗？`, '删除地址', {
      type: 'warning',
      confirmButtonText: '删除',
      cancelButtonText: '取消'
    })
    await deleteAddress(address.id)
    ElMessage.success('已删除')
    loadAddresses()
  } catch {
    // 用户取消
  }
}

async function loadBrowse(page) {
  browseLoading.value = true
  try {
    const res = await getBrowseHistoryPage({ pageNum: page, pageSize: 10 })
    browseRecords.value = res.data?.records || []
    browseTotal.value = res.data?.total || 0
    browsePage.value = page
  } catch {
    browseRecords.value = []
  } finally {
    browseLoading.value = false
  }
}

function onBrowsePage({ page }) {
  loadBrowse(page)
}

async function loadFavorites(page) {
  favoriteLoading.value = true
  try {
    const res = await getFavoritePage({ pageNum: page, pageSize: 10 })
    favoriteRecords.value = res.data?.records || []
    favoriteTotal.value = res.data?.total || 0
    favoritePage.value = page
  } catch {
    favoriteRecords.value = []
  } finally {
    favoriteLoading.value = false
  }
}

function onFavoritePage({ page }) {
  loadFavorites(page)
}

async function removeFavorite(item) {
  try {
    await removeFavoriteApi(item.id)
    ElMessage.success('已取消收藏')
    loadFavorites(favoritePage.value)
  } catch {
    // 错误提示已统一处理
  }
}

async function loadCoupons() {
  couponLoading.value = true
  try {
    const res = await getUsableCoupons()
    coupons.value = res.data || []
  } catch {
    coupons.value = []
  } finally {
    couponLoading.value = false
  }
}

async function onLogout() {
  try {
    await logoutApi()
  } catch {
    // 即使失败也清理本地登录态
  }
  userStore.logout()
  cartStore.clearLocal()
  ElMessage.success('已退出登录')
  router.push('/')
}
</script>

<style scoped>
.user-center {
  padding-top: 16px;
}

.center-layout {
  display: grid;
  grid-template-columns: 240px 1fr;
  gap: 16px;
  align-items: start;
}

.sidebar {
  background: var(--color-card);
  border-radius: var(--radius);
  box-shadow: var(--shadow-card);
  padding: 24px 16px;
  display: flex;
  flex-direction: column;
  align-items: center;
  position: sticky;
  top: 84px;
}

.sidebar-name {
  margin: 12px 0 16px;
  font-size: 16px;
  font-weight: 600;
}

.menu {
  width: 100%;
}

.menu-item {
  padding: 10px 16px;
  border-radius: 6px;
  cursor: pointer;
  color: var(--color-text-secondary);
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

.logout-btn {
  margin-top: 16px;
  width: 100%;
}

.content {
  min-width: 0;
}

.panel {
  background: var(--color-card);
  border-radius: var(--radius);
  box-shadow: var(--shadow-card);
  padding: 24px;
  margin-bottom: 16px;
}

.panel-title {
  font-size: 16px;
  margin-bottom: 16px;
}

.panel-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.profile-row {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 12px 0;
}

.profile-row .label {
  width: 70px;
  color: var(--color-text-muted);
  flex-shrink: 0;
}

.inline-form {
  display: flex;
  gap: 10px;
}

.address-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.address-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  border: 1px solid var(--color-border);
  border-radius: var(--radius);
  padding: 12px 16px;
}

.address-main {
  flex: 1;
  cursor: pointer;
}

.address-head {
  display: flex;
  align-items: center;
  gap: 10px;
}

.address-name {
  font-weight: 600;
}

.address-phone {
  color: var(--color-text-secondary);
}

.address-detail {
  margin-top: 6px;
  font-size: 13px;
  color: var(--color-text-secondary);
}

.card-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 10px;
}

.coupon-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 10px;
}

.order-desc {
  color: var(--color-text-muted);
  margin-bottom: 16px;
}

@media (max-width: 992px) {
  .center-layout {
    grid-template-columns: 1fr;
  }

  .sidebar {
    position: static;
  }

  .card-grid,
  .coupon-grid {
    grid-template-columns: 1fr;
  }
}
</style>
