<template>
  <div class="admin-page">
    <div class="toolbar">
      <el-input v-model="keyword" placeholder="用户名/昵称/手机号" clearable style="width: 240px" />
      <el-button type="primary" @click="load(1)">查询</el-button>
    </div>
    <el-table :data="records" v-loading="loading" border>
      <el-table-column prop="username" label="用户名" width="130" />
      <el-table-column prop="nickname" label="昵称" width="130" />
      <el-table-column prop="phone" label="手机号" width="130" />
      <el-table-column prop="email" label="邮箱" min-width="160" />
      <el-table-column label="状态" width="90">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'danger'">
            {{ row.status === 1 ? '正常' : '禁用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="注册时间" width="170" />
      <el-table-column label="操作" width="110">
        <template #default="{ row }">
          <el-button size="small" :type="row.status === 1 ? 'danger' : 'success'" @click="toggleStatus(row)">
            {{ row.status === 1 ? '禁用' : '启用' }}
          </el-button>
        </template>
      </el-table-column>
    </el-table>
    <Pagination :current-page="pageNum" :page-size="10" :total="total" @change="onPage" />
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import 'element-plus/es/components/message/style/css'
import { getUserPage, updateUserStatus } from '@/api/admin'
import Pagination from '@/components/common/Pagination.vue'

const records = ref([])
const total = ref(0)
const pageNum = ref(1)
const loading = ref(false)
const keyword = ref('')

onMounted(() => load(1))

async function load(page) {
  pageNum.value = page
  loading.value = true
  try {
    const res = await getUserPage({
      pageNum: page,
      pageSize: 10,
      keyword: keyword.value || undefined
    })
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

async function toggleStatus(row) {
  const target = row.status === 1 ? 0 : 1
  await updateUserStatus(row.id, target)
  ElMessage.success(target === 1 ? '已启用' : '已禁用')
  load(pageNum.value)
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
  display: flex;
  gap: 10px;
}
</style>
