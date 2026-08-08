<template>
  <div class="specification">
    <h2 class="spec-title">商品参数</h2>
    <el-table :data="specItems" border size="small">
      <el-table-column prop="name" label="参数" width="160" />
      <el-table-column prop="value" label="值" />
    </el-table>
  </div>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  product: {
    type: Object,
    required: true
  },
  selectedSku: {
    type: Object,
    default: null
  }
})

const specItems = computed(() => {
  const items = [
    { name: '商品名称', value: props.product.name },
    { name: '分类', value: props.product.categoryName || '-' },
    { name: '品牌', value: props.product.brandName || '-' },
    { name: '销量', value: props.product.sales != null ? `${props.product.sales}` : '-' },
    { name: '上架时间', value: props.product.createTime || '-' }
  ]
  if (props.selectedSku?.specs) {
    try {
      const specs = JSON.parse(props.selectedSku.specs)
      Object.entries(specs).forEach(([key, value]) => {
        items.push({ name: key, value })
      })
    } catch {
      items.push({ name: '规格', value: props.selectedSku.specs })
    }
  }
  return items
})
</script>

<style scoped>
.specification {
  margin-top: 24px;
  background: var(--color-card);
  border-radius: var(--radius);
  padding: 20px;
  box-shadow: var(--shadow-card);
}

.spec-title {
  font-size: 17px;
  margin-bottom: 14px;
}
</style>
