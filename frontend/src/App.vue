<template>
  <div class="app">
    <Header v-if="!route.meta.hideLayout" />
    <main class="app-main">
      <router-view v-slot="{ Component }">
        <keep-alive :include="['ProductList']">
          <component :is="Component" />
        </keep-alive>
      </router-view>
    </main>
    <Footer v-if="!route.meta.hideLayout" />
    <AiFloatButton v-if="!route.meta.hideLayout && route.path !== '/ai'" />
  </div>
</template>

<script setup>
import { useRoute } from 'vue-router'
import Header from '@/components/layout/Header.vue'
import Footer from '@/components/layout/Footer.vue'
import AiFloatButton from '@/components/ai/AiFloatButton.vue'

const route = useRoute()
</script>

<style scoped>
.app {
  display: flex;
  flex-direction: column;
  min-height: 100vh;
}

.app-main {
  flex: 1;
}
</style>
