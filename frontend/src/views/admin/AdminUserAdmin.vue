<template>
  <div class="admin-page">
    <div class="toolbar">
      <el-button type="success" @click="openCreateDialog()">新增管理员</el-button>
    </div>
    <el-table :data="records" v-loading="loading" border>
      <el-table-column prop="username" label="用户名" width="140" />
      <el-table-column prop="realName" label="姓名" width="120" />
      <el-table-column prop="phone" label="手机号" width="130" />
      <el-table-column label="状态" width="90">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'danger'">
            {{ row.status === 1 ? '启用' : '禁用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="lastLoginTime" label="最近登录" width="170" />
      <el-table-column label="操作" width="220">
        <template #default="{ row }">
          <el-button size="small" :type="row.status === 1 ? 'danger' : 'success'" @click="toggleStatus(row)">
            {{ row.status === 1 ? '禁用' : '启用' }}
          </el-button>
          <el-button size="small" @click="openRoleDialog(row)">分配角色</el-button>
        </template>
      </el-table-column>
    </el-table>
    <Pagination :current-page="pageNum" :page-size="10" :total="total" @change="onPage" />

    <el-dialog v-model="createVisible" title="新增管理员" width="420px">
      <el-form :model="createForm" label-width="80px">
        <el-form-item label="用户名">
          <el-input v-model="createForm.username" />
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="createForm.password" type="password" show-password />
        </el-form-item>
        <el-form-item label="姓名">
          <el-input v-model="createForm.realName" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="createForm.phone" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="createVisible = false">取消</el-button>
        <el-button type="primary" @click="onCreate">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="roleVisible" :title="`分配角色：${roleTarget?.username || ''}`" width="420px">
      <el-checkbox-group v-model="selectedRoleIds">
        <el-checkbox v-for="role in roles" :key="role.id" :value="role.id">
          {{ role.name }}
        </el-checkbox>
      </el-checkbox-group>
      <template #footer>
        <el-button @click="roleVisible = false">取消</el-button>
        <el-button type="primary" @click="saveRoles">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import 'element-plus/es/components/message/style/css'
import { assignAdminRoles, createAdminUser, getAdminUserPage, getRoleList, updateAdminUserStatus } from '@/api/admin'
import Pagination from '@/components/common/Pagination.vue'

const records = ref([])
const total = ref(0)
const pageNum = ref(1)
const loading = ref(false)
const createVisible = ref(false)
const createForm = ref({ username: '', password: '', realName: '', phone: '' })
const roles = ref([])
const roleVisible = ref(false)
const roleTarget = ref(null)
const selectedRoleIds = ref([])

onMounted(() => {
  load(1)
  getRoleList().then((res) => {
    roles.value = res.data || []
  }).catch(() => {
    roles.value = []
  })
})

async function load(page) {
  pageNum.value = page
  loading.value = true
  try {
    const res = await getAdminUserPage({ pageNum: page, pageSize: 10 })
    records.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch {
    records.value = []
  } finally {
    loading.value = false
  }
}

function onPage({ page }) {
  load(page)
}

function openCreateDialog() {
  createForm.value = { username: '', password: '', realName: '', phone: '' }
  createVisible.value = true
}

async function onCreate() {
  try {
    await createAdminUser(createForm.value)
    ElMessage.success('管理员已创建')
    createVisible.value = false
    load(pageNum.value)
  } catch {
    // 错误提示已统一处理
  }
}

async function toggleStatus(row) {
  const target = row.status === 1 ? 0 : 1
  await updateAdminUserStatus(row.id, target)
  ElMessage.success(target === 1 ? '已启用' : '已禁用')
  load(pageNum.value)
}

function openRoleDialog(row) {
  roleTarget.value = row
  selectedRoleIds.value = []
  roleVisible.value = true
}

async function saveRoles() {
  await assignAdminRoles({ adminUserId: roleTarget.value.id, roleIds: selectedRoleIds.value })
  ElMessage.success('角色已更新')
  roleVisible.value = false
}
</script>

<style scoped>
.admin-page {
  background: var(--color-card);
  border-radius: var(--radius);
  box-shadow: var(--shadow-card);
  padding: 20px;
}

.toolbar {
  margin-bottom: 16px;
}
</style>
