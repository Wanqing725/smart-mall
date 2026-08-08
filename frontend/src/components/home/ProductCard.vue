<template>
  <div class="product-card" @click="goDetail">
    <div class="card-image">
      <img v-img :src="product.mainImage" :alt="product.name" loading="lazy" />
      <div class="card-tags">
        <span v-if="product.isNew === 1" class="tag tag-new">新品</span>
        <span v-if="product.isHot === 1" class="tag tag-hot">热卖</span>
        <span v-if="product.isRecommend === 1" class="tag tag-rec">推荐</span>
      </div>
    </div>
    <div class="card-body">
      <h3 class="card-name ellipsis-2">{{ product.name }}</h3>
      <p v-if="product.subtitle" class="card-subtitle ellipsis">{{ product.subtitle }}</p>
      <div class="card-footer">
        <div class="card-price-col">
          <span class="card-price">
            <i>¥</i>{{ formatPrice(product.minPrice) }}
          </span>
          <span v-if="product.sales" class="card-sales">销量 {{ product.sales }}</span>
        </div>
        <el-button
          circle
          size="small"
          :type="favorite ? 'danger' : 'default'"
          :icon="StarFilled"
          class="favorite-btn"
          @click.stop="toggleFavorite"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { StarFilled } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import 'element-plus/es/components/message/style/css'
import { useUserStore } from '@/stores/user'
import { addFavorite, removeFavoriteByProduct } from '@/api/product'

const props = defineProps({
  product: {
    type: Object,
    required: true
  }
})

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const favorite = ref(false)

function formatPrice(price) {
  return price == null ? '--' : Number(price).toFixed(2)
}

function goDetail() {
  router.push(`/product/${props.product.id}`)
}

async function toggleFavorite() {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    router.push({ path: '/login', query: { redirect: route.fullPath } })
    return
  }
  try {
    if (favorite.value) {
      await removeFavoriteByProduct(props.product.id)
      favorite.value = false
      ElMessage.success('已取消收藏')
    } else {
      await addFavorite(props.product.id)
      favorite.value = true
      ElMessage.success('收藏成功')
    }
  } catch {
    // 错误提示已由拦截器统一处理
  }
}
</script>

<style scoped>
.product-card {
  background: var(--color-card);
  border-radius: var(--radius);
  box-shadow: var(--shadow-card);
  overflow: hidden;
  cursor: pointer;
  transition: transform 0.2s, box-shadow 0.2s;
}

.product-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.1);
}

.card-image {
  position: relative;
  aspect-ratio: 1;
  overflow: hidden;
  background: var(--color-bg);
}

.card-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s;
}

.product-card:hover .card-image img {
  transform: scale(1.05);
}

.card-tags {
  position: absolute;
  top: 8px;
  left: 8px;
  display: flex;
  gap: 4px;
}

.tag {
  padding: 2px 6px;
  border-radius: 4px;
  font-size: 11px;
  color: #fff;
}

.tag-new {
  background: var(--color-primary);
}

.tag-hot {
  background: var(--color-danger);
}

.tag-rec {
  background: var(--color-warning);
}

.card-body {
  padding: 12px;
}

.card-name {
  font-size: 14px;
  line-height: 1.4;
  min-height: 39px;
  color: var(--color-text);
}

.card-subtitle {
  margin-top: 6px;
  font-size: 12px;
  color: var(--color-text-muted);
}

.card-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 10px;
}

.card-price {
  color: var(--color-primary);
  font-size: 18px;
  font-weight: 600;
}

.card-price i {
  font-style: normal;
  font-size: 12px;
}

.card-price-col {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.card-sales {
  font-size: 12px;
  color: var(--color-text-muted);
}

.favorite-btn {
  --el-button-bg-color: var(--color-primary-light);
}
</style>
