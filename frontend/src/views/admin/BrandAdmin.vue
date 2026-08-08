<template>
  <div class="admin-page">
    <div class="toolbar">
      <el-button type="success" @click="openDialog()">新增品牌</el-button>
    </div>
    <el-table :data="records" v-loading="loading" border>
      <el-table-column prop="name" label="品牌名称" min-width="160" />
      <el-table-column prop="description" label="描述" min-width="200" />
      <el-table-column prop="sortOrder" label="排序" width="80" />
      <el-table-column label="状态" width="90">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'info'">
            {{ row.status === 1 ? '启用' : '禁用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="160">
        <template #default="{ row }">
          <el-button size="small" @click="openDialog(row)">编辑</el-button>
          <el-button size="small" type="danger" @click="onDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <Pagination :current-page="pageNum" :page-size="10" :total="total" @change="onPage" />

    <el-dialog v-model="dialogVisible" :title="editing ? '编辑品牌' : '新增品牌'" width="420px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="名称">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" />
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
import { createBrand, deleteBrand, getBrandPage, updateBrand } from '@/api/admin'
import Pagination from '@/components/common/Pagination.vue'

const records = ref([])
const total = ref(0)
const pageNum = ref(1)
const loading = ref(false)
const dialogVisible = ref(false)
const editing = ref(null)
const form = ref({ name: '', description: '', sortOrder: 0, status: 1 })

onMounted(() => load(1))

async function load(page) {
  pageNum.value = page
  loading.value = true
  try {
    const res = await getBrandPage({ pageNum: page, pageSize: 10 })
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

function openDialog(row) {
  if (row) {
    editing.value = row
    form.value = { name: row.name, description: row.description, sortOrder: row.sortOrder, status: row.status }
  } else {
    editing.value = null
    form.value = { name: '', description: '', sortOrder: 0, status: 1 }
  }
  dialogVisible.value = true
}

async function onSave() {
  try {
    if (editing.value) {
      await updateBrand({ id: editing.value.id, ...form.value })
    } else {
      await createBrand(form.value)
    }
    ElMessage.success('保存成功')
    dialogVisible.value = false
    load(pageNum.value)
  } catch {
    // 错误提示已统一处理
  }
}

async function onDelete(row) {
  try {
    await ElMessageBox.confirm(`确定删除「${row.name}」吗？`, '删除品牌', {
      type: 'warning',
      confirmButtonText: '删除',
      cancelButtonText: '取消'
    })
    await deleteBrand(row.id)
    ElMessage.success('已删除')
    load(pageNum.value)
  } catch {
    // 用户取消或品牌下存在商品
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
