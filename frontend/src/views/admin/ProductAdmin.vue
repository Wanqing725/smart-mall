<template>
  <div class="admin-page">
    <div class="toolbar">
      <el-input v-model="keyword" placeholder="商品名称" clearable style="width: 220px" />
      <el-select v-model="status" placeholder="状态" clearable style="width: 140px">
        <el-option label="上架" :value="1" />
        <el-option label="下架" :value="0" />
      </el-select>
      <el-button type="primary" @click="load(1)">查询</el-button>
      <el-button type="success" @click="openDialog()">新增商品</el-button>
    </div>

    <el-table :data="records" v-loading="loading" border>
      <el-table-column label="图片" width="70">
        <template #default="{ row }">
          <img v-img :src="row.mainImage" class="table-image" />
        </template>
      </el-table-column>
      <el-table-column prop="name" label="商品名称" min-width="160" />
      <el-table-column prop="categoryName" label="分类" width="100" />
      <el-table-column prop="minPrice" label="最低价" width="90" />
      <el-table-column prop="sales" label="销量" width="80" />
      <el-table-column label="状态" width="90">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'info'">
            {{ row.status === 1 ? '上架' : '下架' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="{ row }">
          <el-button size="small" type="primary" @click="toggleStatus(row)">
            {{ row.status === 1 ? '下架' : '上架' }}
          </el-button>
          <el-button size="small" @click="openDialog(row)">编辑</el-button>
          <el-button size="small" type="danger" @click="onDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <Pagination :current-page="pageNum" :page-size="pageSize" :total="total" @change="onPage" />

    <el-dialog v-model="dialogVisible" :title="editing ? '编辑商品' : '新增商品'" width="640px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="名称">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="副标题">
          <el-input v-model="form.subtitle" />
        </el-form-item>
        <el-form-item label="主图">
          <el-input v-model="form.mainImage" placeholder="图片 URL" />
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="form.categoryId" style="width: 100%">
            <el-option v-for="category in flatCategories" :key="category.id" :label="category.name" :value="category.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="SKU 列表">
          <div v-for="(sku, index) in form.skus" :key="index" class="sku-row">
            <el-input v-model="sku.skuCode" placeholder="编码" style="width: 120px" />
            <el-input v-model="sku.name" placeholder="名称" style="width: 140px" />
            <el-input-number v-model="sku.price" :min="0" :precision="2" :controls="false" placeholder="价格" />
            <el-input-number v-model="sku.stock" :min="0" :controls="false" placeholder="库存" />
            <el-button text type="danger" @click="form.skus.splice(index, 1)">删除</el-button>
          </div>
          <el-button size="small" @click="form.skus.push({ skuCode: '', name: '', price: 0, stock: 0 })">
            添加 SKU
          </el-button>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="onSave">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import 'element-plus/es/components/message/style/css'
import 'element-plus/es/components/message-box/style/css'
import { createProduct, deleteProduct, getAdminProductPage, updateProductStatus } from '@/api/admin'
import { getCategoryTree } from '@/api/category'
import Pagination from '@/components/common/Pagination.vue'

const records = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const loading = ref(false)
const keyword = ref('')
const status = ref(null)
const flatCategories = ref([])
const dialogVisible = ref(false)
const saving = ref(false)
const editing = ref(null)
const form = ref({ name: '', subtitle: '', mainImage: '', categoryId: null, skus: [] })

onMounted(async () => {
  load(1)
  try {
    const res = await getCategoryTree()
    flatCategories.value = flatten(res.data || [])
  } catch {
    flatCategories.value = []
  }
})

function flatten(nodes, depth = 0) {
  const result = []
  nodes.forEach((node) => {
    result.push({ id: node.id, name: `${'　'.repeat(depth)}${node.name}` })
    if (node.children?.length) {
      result.push(...flatten(node.children, depth + 1))
    }
  })
  return result
}

async function load(page) {
  pageNum.value = page
  loading.value = true
  try {
    const res = await getAdminProductPage({
      pageNum: page,
      pageSize: pageSize.value,
      keyword: keyword.value || undefined,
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

function onPage({ page, size }) {
  pageSize.value = size
  load(page)
}

function openDialog(row) {
  if (row) {
    editing.value = row
    form.value = {
      name: row.name,
      subtitle: row.subtitle || '',
      mainImage: row.mainImage || '',
      categoryId: row.categoryId,
      skus: []
    }
  } else {
    editing.value = null
    form.value = { name: '', subtitle: '', mainImage: '', categoryId: null, skus: [] }
  }
  dialogVisible.value = true
}

async function onSave() {
  saving.value = true
  try {
    await createProduct(form.value)
    ElMessage.success('保存成功')
    dialogVisible.value = false
    load(pageNum.value)
  } catch {
    // 错误提示已统一处理
  } finally {
    saving.value = false
  }
}

async function toggleStatus(row) {
  const target = row.status === 1 ? 0 : 1
  await updateProductStatus(row.id, target)
  ElMessage.success(target === 1 ? '已上架' : '已下架')
  load(pageNum.value)
}

async function onDelete(row) {
  try {
    await ElMessageBox.confirm(`确定删除「${row.name}」吗？`, '删除商品', {
      type: 'warning',
      confirmButtonText: '删除',
      cancelButtonText: '取消'
    })
    await deleteProduct(row.id)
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
  display: flex;
  gap: 10px;
  margin-bottom: 16px;
}

.table-image {
  width: 48px;
  height: 48px;
  border-radius: 6px;
  object-fit: cover;
  background: var(--color-bg);
}

.sku-row {
  display: flex;
  gap: 8px;
  margin-bottom: 8px;
  align-items: center;
}
</style>
