<template>
  <div class="admin-page">
    <div class="toolbar">
      <el-button type="success" @click="openDialog()">新增公告</el-button>
    </div>
    <el-table :data="records" v-loading="loading" border>
      <el-table-column prop="title" label="标题" min-width="180" />
      <el-table-column prop="content" label="内容" min-width="240" show-overflow-tooltip />
      <el-table-column label="状态" width="90">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'info'">
            {{ row.status === 1 ? '已发布' : '草稿' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" width="170" />
      <el-table-column label="操作" width="160">
        <template #default="{ row }">
          <el-button size="small" @click="openDialog(row)">编辑</el-button>
          <el-button size="small" type="danger" @click="onDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <Pagination :current-page="pageNum" :page-size="10" :total="total" @change="onPage" />

    <el-dialog v-model="dialogVisible" :title="editing ? '编辑公告' : '新增公告'" width="560px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="标题">
          <el-input v-model="form.title" />
        </el-form-item>
        <el-form-item label="内容">
          <el-input v-model="form.content" type="textarea" :rows="6" />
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
import { createNotice, deleteNotice, getNoticePage, updateNotice } from '@/api/admin'
import Pagination from '@/components/common/Pagination.vue'

const records = ref([])
const total = ref(0)
const pageNum = ref(1)
const loading = ref(false)
const dialogVisible = ref(false)
const editing = ref(null)
const form = ref({ title: '', content: '', status: 1 })

onMounted(() => load(1))

async function load(page) {
  pageNum.value = page
  loading.value = true
  try {
    const res = await getNoticePage({ pageNum: page, pageSize: 10 })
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
    form.value = { title: row.title, content: row.content, status: row.status }
  } else {
    editing.value = null
    form.value = { title: '', content: '', status: 1 }
  }
  dialogVisible.value = true
}

async function onSave() {
  try {
    if (editing.value) {
      await updateNotice({ id: editing.value.id, ...form.value })
    } else {
      await createNotice(form.value)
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
    await ElMessageBox.confirm(`确定删除公告「${row.title}」吗？`, '删除公告', {
      type: 'warning',
      confirmButtonText: '删除',
      cancelButtonText: '取消'
    })
    await deleteNotice(row.id)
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
</style>
