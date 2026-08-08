<template>
  <div class="admin-page">
    <el-tabs v-model="activeTab">
      <el-tab-pane label="角色" name="role">
        <div class="toolbar">
          <el-button type="success" @click="openRoleDialog()">新增角色</el-button>
        </div>
        <el-table :data="roles" v-loading="roleLoading" border>
          <el-table-column prop="code" label="编码" width="160" />
          <el-table-column prop="name" label="名称" width="160" />
          <el-table-column prop="description" label="描述" min-width="200" />
          <el-table-column label="操作" width="160">
            <template #default="{ row }">
              <el-button size="small" @click="openRoleDialog(row)">编辑</el-button>
              <el-button size="small" type="danger" @click="onDeleteRole(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="权限" name="permission">
        <div class="toolbar">
          <el-button type="success" @click="openPermissionDialog()">新增权限</el-button>
        </div>
        <el-table :data="permissionTree" v-loading="permissionLoading" border row-key="id" default-expand-all>
          <el-table-column prop="name" label="权限名称" min-width="180" />
          <el-table-column prop="code" label="标识" min-width="180" />
          <el-table-column prop="type" label="类型" width="110">
            <template #default="{ row }">
              <el-tag size="small">{{ row.type === 1 ? '菜单' : '按钮/接口' }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="path" label="路径" min-width="160" />
          <el-table-column label="操作" width="160">
            <template #default="{ row }">
              <el-button size="small" @click="openPermissionDialog(row)">编辑</el-button>
              <el-button size="small" type="danger" @click="onDeletePermission(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
    </el-tabs>

    <el-dialog v-model="roleDialogVisible" :title="editingRole ? '编辑角色' : '新增角色'" width="420px">
      <el-form :model="roleForm" label-width="80px">
        <el-form-item label="编码">
          <el-input v-model="roleForm.code" :disabled="Boolean(editingRole)" />
        </el-form-item>
        <el-form-item label="名称">
          <el-input v-model="roleForm.name" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="roleForm.description" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="roleDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveRole">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="permissionDialogVisible" :title="editingPermission ? '编辑权限' : '新增权限'" width="420px">
      <el-form :model="permissionForm" label-width="80px">
        <el-form-item label="父权限">
          <el-select v-model="permissionForm.parentId" style="width: 100%">
            <el-option label="顶级" :value="0" />
            <el-option v-for="node in permissionTree" :key="node.id" :label="node.name" :value="node.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="名称">
          <el-input v-model="permissionForm.name" />
        </el-form-item>
        <el-form-item label="标识">
          <el-input v-model="permissionForm.code" />
        </el-form-item>
        <el-form-item label="类型">
          <el-select v-model="permissionForm.type" style="width: 100%">
            <el-option label="菜单" :value="1" />
            <el-option label="按钮/接口" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="路径">
          <el-input v-model="permissionForm.path" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="permissionDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="savePermission">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import 'element-plus/es/components/message/style/css'
import 'element-plus/es/components/message-box/style/css'
import { createPermission, createRole, deletePermission, deleteRole, getPermissionTree, getRoleList, updatePermission, updateRole } from '@/api/admin'

const activeTab = ref('role')
const roles = ref([])
const roleLoading = ref(false)
const permissionTree = ref([])
const permissionLoading = ref(false)
const roleDialogVisible = ref(false)
const editingRole = ref(null)
const roleForm = ref({ code: '', name: '', description: '' })
const permissionDialogVisible = ref(false)
const editingPermission = ref(null)
const permissionForm = ref({ parentId: 0, name: '', code: '', type: 1, path: '' })

onMounted(() => {
  loadRoles()
  loadPermissions()
})

async function loadRoles() {
  roleLoading.value = true
  try {
    const res = await getRoleList()
    roles.value = res.data || []
  } catch {
    roles.value = []
  } finally {
    roleLoading.value = false
  }
}

async function loadPermissions() {
  permissionLoading.value = true
  try {
    const res = await getPermissionTree()
    permissionTree.value = res.data || []
  } catch {
    permissionTree.value = []
  } finally {
    permissionLoading.value = false
  }
}

function openRoleDialog(row) {
  editingRole.value = row || null
  roleForm.value = row
    ? { code: row.code, name: row.name, description: row.description }
    : { code: '', name: '', description: '' }
  roleDialogVisible.value = true
}

async function saveRole() {
  try {
    if (editingRole.value) {
      await updateRole({ id: editingRole.value.id, ...roleForm.value })
    } else {
      await createRole(roleForm.value)
    }
    ElMessage.success('保存成功')
    roleDialogVisible.value = false
    loadRoles()
  } catch {
    // 错误提示已统一处理
  }
}

async function onDeleteRole(row) {
  try {
    await ElMessageBox.confirm(`确定删除角色「${row.name}」吗？`, '删除角色', {
      type: 'warning',
      confirmButtonText: '删除',
      cancelButtonText: '取消'
    })
    await deleteRole(row.id)
    ElMessage.success('已删除')
    loadRoles()
  } catch {
    // 用户取消或角色已分配
  }
}

function openPermissionDialog(row) {
  editingPermission.value = row || null
  permissionForm.value = row
    ? { parentId: row.parentId, name: row.name, code: row.code, type: row.type, path: row.path }
    : { parentId: 0, name: '', code: '', type: 1, path: '' }
  permissionDialogVisible.value = true
}

async function savePermission() {
  try {
    if (editingPermission.value) {
      await updatePermission({ id: editingPermission.value.id, ...permissionForm.value })
    } else {
      await createPermission(permissionForm.value)
    }
    ElMessage.success('保存成功')
    permissionDialogVisible.value = false
    loadPermissions()
  } catch {
    // 错误提示已统一处理
  }
}

async function onDeletePermission(row) {
  try {
    await ElMessageBox.confirm(`确定删除权限「${row.name}」吗？`, '删除权限', {
      type: 'warning',
      confirmButtonText: '删除',
      cancelButtonText: '取消'
    })
    await deletePermission(row.id)
    ElMessage.success('已删除')
    loadPermissions()
  } catch {
    // 用户取消或权限已分配
  }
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
