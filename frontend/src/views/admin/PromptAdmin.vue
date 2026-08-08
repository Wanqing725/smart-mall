<template>
  <div class="admin-page">
    <div class="toolbar">
      <el-button type="success" @click="openDialog()">新增 Prompt</el-button>
    </div>
    <el-table :data="records" v-loading="loading" border>
      <el-table-column prop="code" label="标识" width="180" />
      <el-table-column prop="name" label="名称" width="160" />
      <el-table-column prop="content" label="内容" min-width="260" show-overflow-tooltip />
      <el-table-column prop="version" label="版本" width="70" />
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

    <el-dialog v-model="dialogVisible" :title="editing ? '编辑 Prompt' : '新增 Prompt'" width="560px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="标识">
          <el-input v-model="form.code" placeholder="如 CUSTOMER_SERVICE" :disabled="Boolean(editing)" />
        </el-form-item>
        <el-form-item label="名称">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="内容">
          <el-input v-model="form.content" type="textarea" :rows="8" />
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
import { createPrompt, deletePrompt, getPromptList, updatePrompt } from '@/api/admin'

const records = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const editing = ref(null)
const form = ref({ code: '', name: '', content: '', status: 1 })

onMounted(load)

async function load() {
  loading.value = true
  try {
    const res = await getPromptList()
    records.value = res.data || []
  } catch {
    records.value = []
  } finally {
    loading.value = false
  }
}

function openDialog(row) {
  if (row) {
    editing.value = row
    form.value = { code: row.code, name: row.name, content: row.content, status: row.status }
  } else {
    editing.value = null
    form.value = { code: '', name: '', content: '', status: 1 }
  }
  dialogVisible.value = true
}

async function onSave() {
  try {
    if (editing.value) {
      await updatePrompt({ id: editing.value.id, ...form.value })
    } else {
      await createPrompt(form.value)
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
    await ElMessageBox.confirm(`确定删除 Prompt「${row.name}」吗？`, '删除提示词', {
      type: 'warning',
      confirmButtonText: '删除',
      cancelButtonText: '取消'
    })
    await deletePrompt(row.id)
    ElMessage.success('已删除')
    load()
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
