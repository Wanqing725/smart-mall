<template>
  <div class="admin-page">
    <div class="toolbar">
      <el-button type="success" @click="openDialog()">新增分类</el-button>
    </div>
    <el-table :data="tree" v-loading="loading" border row-key="id" default-expand-all>
      <el-table-column prop="name" label="分类名称" min-width="200" />
      <el-table-column prop="icon" label="图标" width="200" />
      <el-table-column prop="sortOrder" label="排序" width="80" />
      <el-table-column label="状态" width="90">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'info'">
            {{ row.status === 1 ? '启用' : '禁用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="180">
        <template #default="{ row }">
          <el-button size="small" @click="openDialog(row)">编辑</el-button>
          <el-button size="small" type="danger" @click="onDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" :title="editing ? '编辑分类' : '新增分类'" width="420px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="父分类">
          <el-select v-model="form.parentId" style="width: 100%">
            <el-option label="顶级分类" :value="0" />
            <el-option v-for="category in tree" :key="category.id" :label="category.name" :value="category.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="名称">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sortOrder" :min="0" />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="form.status" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="onSave">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import 'element-plus/es/components/message/style/css'
import 'element-plus/es/components/message-box/style/css'
import { createCategory, deleteCategory, getCategoryTree, updateCategory } from '@/api/admin'

const tree = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const editing = ref(null)
const form = ref({ parentId: 0, name: '', sortOrder: 0, status: 1 })

onMounted(load)

async function load() {
  loading.value = true
  try {
    const res = await getCategoryTree()
    tree.value = res.data || []
  } catch {
    tree.value = []
  } finally {
    loading.value = false
  }
}

function openDialog(row) {
  if (row) {
    editing.value = row
    form.value = { parentId: row.parentId, name: row.name, sortOrder: row.sortOrder, status: row.status }
  } else {
    editing.value = null
    form.value = { parentId: 0, name: '', sortOrder: 0, status: 1 }
  }
  dialogVisible.value = true
}

async function onSave() {
  try {
    if (editing.value) {
      await updateCategory({ id: editing.value.id, ...form.value })
    } else {
      await createCategory(form.value)
    }
    ElMessage.success('保存成功')
    dialogVisible.value = false
    load()
  } catch {
    // 错误提示已统一处理
  }
}

async function onDelete(row) {
  try {
    await ElMessageBox.confirm(`确定删除「${row.name}」吗？`, '删除分类', {
      type: 'warning',
      confirmButtonText: '删除',
      cancelButtonText: '取消'
    })
    await deleteCategory(row.id)
    ElMessage.success('已删除')
    load()
  } catch {
    // 用户取消或存在子分类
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
