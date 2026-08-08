<template>
  <div ref="wrapRef" class="search-bar">
    <div class="search-box">
      <el-autocomplete
        v-model="input"
        :fetch-suggestions="fetchSuggestions"
        placeholder="搜索商品，如：手机、耳机"
        clearable
        class="search-input"
        :trigger-on-focus="false"
        @select="onSelect"
        @keyup.enter="onSearch"
        @focus="openPanel = true"
      >
        <template #prefix>
          <el-icon><Search /></el-icon>
        </template>
        <template #default="{ item }">
          <div class="suggest-item">{{ item.value }}</div>
        </template>
      </el-autocomplete>
      <el-button type="primary" class="search-btn" @click="onSearch">搜索</el-button>
    </div>

    <transition name="fade">
      <div v-if="openPanel && !input" class="search-panel">
        <div v-if="hotWords.length" class="panel-block">
          <h4 class="panel-title">热门搜索</h4>
          <div class="words">
            <span
              v-for="word in hotWords"
              :key="word"
              class="word"
              @click="searchWord(word)"
            >
              {{ word }}
            </span>
          </div>
        </div>
        <div v-if="searchStore.history.length" class="panel-block">
          <h4 class="panel-title">
            搜索历史
            <el-link type="primary" :underline="false" @click="searchStore.clearHistory()">
              清空
            </el-link>
          </h4>
          <div class="words">
            <span
              v-for="word in searchStore.history"
              :key="word"
              class="word word-history"
              @click="searchWord(word)"
            >
              {{ word }}
            </span>
          </div>
        </div>
        <div v-if="!hotWords.length && !searchStore.history.length" class="panel-block">
          <p class="panel-empty">输入关键词搜索商品</p>
        </div>
      </div>
    </transition>
  </div>
</template>

<script setup>
import { onBeforeUnmount, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { Search } from '@element-plus/icons-vue'
import { searchProducts } from '@/api/search'
import { useSearchStore } from '@/stores/search'

const router = useRouter()
const searchStore = useSearchStore()

const input = ref('')
const hotWords = ref([])
const openPanel = ref(false)
const wrapRef = ref()
let debounceTimer = null

onMounted(() => {
  document.addEventListener('click', onClickOutside)
  loadHotWords()
})

onBeforeUnmount(() => {
  document.removeEventListener('click', onClickOutside)
  clearTimeout(debounceTimer)
})

function onClickOutside(event) {
  if (wrapRef.value && !wrapRef.value.contains(event.target)) {
    openPanel.value = false
  }
}

async function loadHotWords() {
  try {
    const res = await searchProducts({ isHot: 1, pageNum: 1, pageSize: 8 })
    hotWords.value = [...new Set((res.data?.records || []).map((p) => p.name))].slice(0, 8)
  } catch {
    hotWords.value = []
  }
}

/**
 * 300ms 防抖搜索建议：从真实商品名中联想
 */
function fetchSuggestions(query, callback) {
  clearTimeout(debounceTimer)
  debounceTimer = setTimeout(async () => {
    if (!query.trim()) {
      callback([])
      return
    }
    try {
      const res = await searchProducts({ keyword: query.trim(), pageNum: 1, pageSize: 5 })
      const names = [...new Set((res.data?.records || []).map((p) => p.name))]
      callback(names.map((name) => ({ value: name })))
    } catch {
      callback([])
    }
  }, 300)
}

function onSelect(item) {
  searchWord(item.value)
}

function onSearch() {
  searchWord(input.value)
}

function searchWord(word) {
  const text = String(word || '').trim()
  if (!text) {
    return
  }
  input.value = text
  searchStore.addHistory(text)
  openPanel.value = false
  router.push({ path: '/product', query: { keyword: text } })
}
</script>

<style scoped>
.search-bar {
  position: relative;
  flex: 1;
  max-width: 480px;
  min-width: 200px;
}

.search-box {
  display: flex;
}

.search-input {
  flex: 1;
}

.search-btn {
  border-top-left-radius: 0;
  border-bottom-left-radius: 0;
}

.search-panel {
  position: absolute;
  top: calc(100% + 6px);
  left: 0;
  right: 0;
  background: var(--color-card);
  border-radius: var(--radius);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
  padding: 12px;
  z-index: 200;
}

.panel-block + .panel-block {
  margin-top: 12px;
  border-top: 1px dashed var(--color-border);
  padding-top: 12px;
}

.panel-title {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 13px;
  color: var(--color-text-muted);
  margin-bottom: 8px;
}

.words {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.word {
  padding: 4px 10px;
  border-radius: 4px;
  background: var(--color-bg);
  color: var(--color-text-secondary);
  font-size: 13px;
  cursor: pointer;
}

.word:hover {
  color: var(--color-primary);
  background: var(--color-primary-light);
}

.word-history {
  background: var(--color-card);
  border: 1px solid var(--color-border);
}

.panel-empty {
  color: var(--color-text-muted);
  font-size: 13px;
  text-align: center;
  padding: 8px 0;
}

.suggest-item {
  font-size: 13px;
  padding: 2px 0;
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.15s;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>
