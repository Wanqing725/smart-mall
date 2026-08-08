<template>
  <div class="admin-page">
    <div class="toolbar">
      <el-button type="success" @click="openDialog()">新增 Banner</el-button>
    </div>
    <el-table :data="records" v-loading="loading" border>
      <el-table-column label="图片" width="120">
        <template #default="{ row }">
          <img v-img :src="row.imageUrl" class="table-image" />
        </template>
      </el-table-column>
      <el-table-column prop="title" label="标题" width="160" />
      <el-table-column prop="linkUrl" label="跳转链接" min-width="200" show-overflow-tooltip />
      <el-table-column prop="sortOrder" label="排序" width="70" />
      <el-table-column label="状态" width="90">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'info'">
            {{ row.status === 1 ? '上线' : '下线' }}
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

    <el-dialog v-model="dialogVisible" :title="editing ? '编辑 Banner' : '新增 Banner'" width="480px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="标题">
          <el-input v-model="form.title" />
        </el-form-item>
        <el-form-item label="图片 URL">
          <el-input v-model="form.imageUrl" />
        </el-form-item>
        <el-form-item label="跳转链接">
          <el-input v-model="form.linkUrl" />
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
import { createBanner, deleteBanner, getBannerPage, updateBanner } from '@/api/admin'
import Pagination from '@/components/common/Pagination.vue'

const records = ref([])
const total = ref(0)
const pageNum = ref(1)
const loading = ref(false)
const dialogVisible = ref(false)
const editing = ref(null)
const form = ref({ title: '', imageUrl: '', linkUrl: '', sortOrder: 0, status: 1 })

onMounted(() => load(1))

async function load(page) {
  pageNum.value = page
  loading.value = true
  try {
    const res = await getBannerPage({ pageNum: page, pageSize: 10 })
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
    form.value = { title: row.title, imageUrl: row.imageUrl, linkUrl: row.linkUrl, sortOrder: row.sortOrder, status: row.status }
  } else {
    editing.value = null
    form.value = { title: '', imageUrl: '', linkUrl: '', sortOrder: 0, status: 1 }
  }
  dialogVisible.value = true
}

async function onSave() {
  try {
    if (editing.value) {
      await updateBanner({ id: editing.value.id, ...form.value })
    } else {
      await createBanner(form.value)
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
    await ElMessageBox.confirm(`确定删除该 Banner 吗？`, '删除 Banner', {
      type: 'warning',
      confirmButtonText: '删除',
      cancelButtonText: '取消'
    })
    await deleteBanner(row.id)
    ElMessage.success('已删除')
    load(pageNum.value)
  } catch {
    // 用户取消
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

.table-image {
  width: 72px;
  height: 40px;
  border-radius: 4px;
  object-fit: cover;
  background: var(--color-bg);
}
</style>
