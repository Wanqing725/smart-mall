<template>
  <div class="gallery">
    <div class="gallery-main">
      <img v-img :src="activeImage" :alt="name" class="gallery-img" />
      <button v-if="imageList.length > 1" class="arrow arrow-left" @click="prev">
        <el-icon><ArrowLeft /></el-icon>
      </button>
      <button v-if="imageList.length > 1" class="arrow arrow-right" @click="next">
        <el-icon><ArrowRight /></el-icon>
      </button>
    </div>
    <div v-if="imageList.length > 1" class="gallery-thumbs">
      <img
        v-for="(image, index) in imageList"
        :key="index"
        v-img
        :src="image"
        class="thumb"
        :class="{ active: index === activeIndex }"
        @click="setActive(index)"
      />
    </div>
  </div>
</template>

<script setup>
import { computed, ref, watch } from 'vue'
import { ArrowLeft, ArrowRight } from '@element-plus/icons-vue'

const props = defineProps({
  images: {
    type: Array,
    default: () => []
  },
  mainImage: {
    type: String,
    default: ''
  },
  name: {
    type: String,
    default: ''
  }
})

const activeIndex = ref(0)

const imageList = computed(() => {
  const urls = props.images
    .map((image) => image.imageUrl)
    .filter(Boolean)
  if (props.mainImage && !urls.includes(props.mainImage)) {
    urls.unshift(props.mainImage)
  }
  return urls.length ? urls : [props.mainImage]
})

const activeImage = computed(() => imageList.value[activeIndex.value] || '')

watch(
  () => imageList.value.length,
  () => {
    activeIndex.value = 0
  }
)

function setActive(index) {
  activeIndex.value = index
}

function prev() {
  activeIndex.value = (activeIndex.value - 1 + imageList.value.length) % imageList.value.length
}

function next() {
  activeIndex.value = (activeIndex.value + 1) % imageList.value.length
}
</script>

<style scoped>
.gallery {
  width: 100%;
}

.gallery-main {
  position: relative;
  aspect-ratio: 1;
  border-radius: var(--radius);
  overflow: hidden;
  background: var(--color-bg);
}

.gallery-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.arrow {
  position: absolute;
  top: 50%;
  transform: translateY(-50%);
  width: 36px;
  height: 52px;
  display: flex;
  align-items: center;
  justify-content: center;
  border: none;
  background: rgba(0, 0, 0, 0.25);
  color: #fff;
  cursor: pointer;
  opacity: 0;
  transition: opacity 0.2s;
}

.gallery-main:hover .arrow {
  opacity: 1;
}

.arrow-left {
  left: 0;
  border-radius: 0 6px 6px 0;
}

.arrow-right {
  right: 0;
  border-radius: 6px 0 0 6px;
}

.gallery-thumbs {
  display: flex;
  gap: 8px;
  margin-top: 12px;
  flex-wrap: wrap;
}

.thumb {
  width: 64px;
  height: 64px;
  object-fit: cover;
  border-radius: 6px;
  cursor: pointer;
  border: 2px solid transparent;
}

.thumb.active {
  border-color: var(--color-primary);
}
</style>
