<template>
  <div class="admin-page">
    <div class="toolbar">
      <el-input v-model="username" placeholder="用户名" clearable style="width: 200px" />
      <el-select v-model="status" placeholder="状态" clearable style="width: 130px">
        <el-option label="成功" :value="1" />
        <el-option label="失败" :value="0" />
      </el-select>
      <el-button type="primary" @click="load(1)">查询</el-button>
    </div>
    <el-table :data="records" v-loading="loading" border>
      <el-table-column prop="username" label="用户名" width="140" />
      <el-table-column label="状态" width="90">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'danger'">
            {{ row.status === 1 ? '成功' : '失败' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="ip" label="IP" width="130" />
      <el-table-column prop="message" label="结果" min-width="160" />
      <el-table-column prop="userAgent" label="User-Agent" min-width="220" show-overflow-tooltip />
      <el-table-column prop="loginTime" label="时间" width="170" />
    </el-table>
    <Pagination :current-page="pageNum" :page-size="10" :total="total" @change="onPage" />
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { getLoginLogPage } from '@/api/admin'
import Pagination from '@/components/common/Pagination.vue'

const records = ref([])
const total = ref(0)
const pageNum = ref(1)
const loading = ref(false)
const username = ref('')
const status = ref(null)

onMounted(() => load(1))

async function load(page) {
  pageNum.value = page
  loading.value = true
  try {
    const res = await getLoginLogPage({
      pageNum: page,
      pageSize: 10,
      username: username.value || undefined,
      status: status.value ?? undefined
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
