<template>
  <div class="admin-page">
    <div class="toolbar">
      <el-select v-model="status" placeholder="状态" clearable style="width: 140px">
        <el-option label="待支付" :value="0" />
        <el-option label="待发货" :value="1" />
        <el-option label="已发货" :value="2" />
        <el-option label="已完成" :value="3" />
        <el-option label="已取消" :value="4" />
        <el-option label="已关闭" :value="5" />
      </el-select>
      <el-button type="primary" @click="load(1)">查询</el-button>
    </div>

    <el-table :data="records" v-loading="loading" border>
      <el-table-column prop="orderNo" label="订单号" min-width="190" />
      <el-table-column prop="statusDesc" label="状态" width="90" />
      <el-table-column prop="payAmount" label="实付" width="100" />
      <el-table-column prop="createTime" label="创建时间" width="170" />
      <el-table-column label="操作" width="180" fixed="right">
        <template #default="{ row }">
          <el-button size="small" @click="showDetail(row.orderNo)">详情</el-button>
          <el-button v-if="row.status === 1" size="small" type="primary" @click="ship(row)">发货</el-button>
          <el-button v-if="row.status === 2" size="small" type="success" @click="complete(row)">完成</el-button>
        </template>
      </el-table-column>
    </el-table>
    <Pagination :current-page="pageNum" :page-size="10" :total="total" @change="onPage" />

    <el-dialog v-model="detailVisible" title="订单详情" width="620px">
      <div v-if="detail">
        <el-descriptions :column="2" border size="small">
          <el-descriptions-item label="订单号">{{ detail.orderNo }}</el-descriptions-item>
          <el-descriptions-item label="状态">{{ detail.statusDesc }}</el-descriptions-item>
          <el-descriptions-item label="收货人">{{ detail.receiverName }} {{ detail.receiverPhone }}</el-descriptions-item>
          <el-descriptions-item label="地址">{{ detail.receiverAddress }}</el-descriptions-item>
          <el-descriptions-item label="商品总额">¥{{ Number(detail.totalAmount).toFixed(2) }}</el-descriptions-item>
          <el-descriptions-item label="实付">¥{{ Number(detail.payAmount).toFixed(2) }}</el-descriptions-item>
        </el-descriptions>
        <el-table :data="detail.items" border size="small" style="margin-top: 12px">
          <el-table-column prop="productName" label="商品" min-width="160" />
          <el-table-column prop="skuName" label="SKU" width="140" />
          <el-table-column prop="price" label="单价" width="90" />
          <el-table-column prop="quantity" label="数量" width="70" />
        </el-table>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import 'element-plus/es/components/message/style/css'
import { completeOrder, getAdminOrderDetail, getAdminOrderPage, shipOrder } from '@/api/admin'
import Pagination from '@/components/common/Pagination.vue'

const records = ref([])
const total = ref(0)
const pageNum = ref(1)
const loading = ref(false)
const status = ref(null)
const detailVisible = ref(false)
const detail = ref(null)

onMounted(() => load(1))

async function load(page) {
  pageNum.value = page
  loading.value = true
  try {
    const res = await getAdminOrderPage({
      pageNum: page,
      pageSize: 10,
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

async function showDetail(orderNo) {
  const res = await getAdminOrderDetail(orderNo)
  detail.value = res.data
  detailVisible.value = true
}

async function ship(row) {
  await shipOrder(row.orderNo)
  ElMessage.success('已发货')
  load(pageNum.value)
}

async function complete(row) {
  await completeOrder(row.orderNo)
  ElMessage.success('订单已完成')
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
