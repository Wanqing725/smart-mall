<template>
  <div class="admin-page">
    <div class="toolbar">
      <el-button type="success" @click="openDialog()">新增模型</el-button>
    </div>
    <el-table :data="records" v-loading="loading" border>
      <el-table-column prop="code" label="编码" width="120" />
      <el-table-column prop="name" label="名称" width="140" />
      <el-table-column prop="modelName" label="模型标识" width="160" />
      <el-table-column prop="baseUrl" label="API 地址" min-width="200" show-overflow-tooltip />
      <el-table-column label="默认" width="80">
        <template #default="{ row }">
          <el-tag v-if="row.isDefault === 1" type="success">默认</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="90">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'info'">
            {{ row.status === 1 ? '启用' : '禁用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="220">
        <template #default="{ row }">
          <el-button size="small" @click="openDialog(row)">编辑</el-button>
          <el-button v-if="row.isDefault !== 1" size="small" type="warning" @click="setDefault(row)">
            设为默认
          </el-button>
          <el-button size="small" type="danger" @click="onDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" :title="editing ? '编辑模型' : '新增模型'" width="520px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="编码">
          <el-input v-model="form.code" placeholder="如 DEEPSEEK" :disabled="Boolean(editing)" />
        </el-form-item>
        <el-form-item label="名称">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="模型标识">
          <el-input v-model="form.modelName" placeholder="如 deepseek-chat" />
        </el-form-item>
        <el-form-item label="API 地址">
          <el-input v-model="form.baseUrl" />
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
import { createModel, deleteModel, getModelList, setDefaultModel, updateModel } from '@/api/admin'

const records = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const editing = ref(null)
const form = ref({ code: '', name: '', modelName: '', baseUrl: '', status: 1 })

onMounted(load)

async function load() {
  loading.value = true
  try {
    const res = await getModelList()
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
    form.value = { code: row.code, name: row.name, modelName: row.modelName, baseUrl: row.baseUrl, status: row.status }
  } else {
    editing.value = null
    form.value = { code: '', name: '', modelName: '', baseUrl: '', status: 1 }
  }
  dialogVisible.value = true
}

async function onSave() {
  try {
    if (editing.value) {
      await updateModel({ id: editing.value.id, ...form.value })
    } else {
      await createModel(form.value)
    }
    ElMessage.success('保存成功')
    dialogVisible.value = false
    load()
  } catch {
    // 错误提示已统一处理
  }
}

async function setDefault(row) {
  await setDefaultModel(row.id)
  ElMessage.success('已设为默认模型')
  load()
}

async function onDelete(row) {
  try {
    await ElMessageBox.confirm(`确定删除模型「${row.name}」吗？`, '删除模型', {
      type: 'warning',
      confirmButtonText: '删除',
      cancelButtonText: '取消'
    })
    await deleteModel(row.id)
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
