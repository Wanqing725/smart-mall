<template>
  <div class="banner-wrap">
    <Loading v-if="bannerStore.loading" :rows="2" :min-height="320" />
    <ErrorRetry v-else-if="bannerStore.error" :message="bannerStore.error" @retry="bannerStore.fetchBanners(true)" />
    <Empty v-else-if="!bannerStore.list.length" description="暂无轮播图" />
    <el-carousel
      v-else
      height="320px"
      :interval="4000"
      arrow="hover"
      indicator-position="outside"
      class="banner"
    >
      <el-carousel-item v-for="banner in bannerStore.list" :key="banner.id">
        <div class="banner-item" @click="onClick(banner)">
          <img v-img :src="banner.imageUrl" :alt="banner.title || 'banner'" />
          <span v-if="banner.title" class="banner-title">{{ banner.title }}</span>
        </div>
      </el-carousel-item>
    </el-carousel>
  </div>
</template>

<script setup>
import { onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useBannerStore } from '@/stores/banner'
import Loading from '@/components/common/Loading.vue'
import Empty from '@/components/common/Empty.vue'
import ErrorRetry from '@/components/common/ErrorRetry.vue'

const router = useRouter()
const bannerStore = useBannerStore()

onMounted(() => {
  bannerStore.fetchBanners()
})

function onClick(banner) {
  if (!banner.linkUrl) {
    return
  }
  if (/^https?:\/\//.test(banner.linkUrl)) {
    window.open(banner.linkUrl, '_blank', 'noopener,noreferrer')
  } else {
    router.push(banner.linkUrl)
  }
}
</script>

<style scoped>
.banner-wrap {
  min-width: 0;
}

.banner {
  border-radius: var(--radius);
  overflow: hidden;
  box-shadow: var(--shadow-card);
}

.banner-item {
  position: relative;
  width: 100%;
  height: 100%;
  cursor: pointer;
  overflow: hidden;
}

.banner-item img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s;
}

.banner-item:hover img {
  transform: scale(1.03);
}

.banner-title {
  position: absolute;
  left: 16px;
  bottom: 16px;
  padding: 4px 12px;
  border-radius: 4px;
  background: rgba(0, 0, 0, 0.45);
  color: #fff;
  font-size: 14px;
}
</style>
