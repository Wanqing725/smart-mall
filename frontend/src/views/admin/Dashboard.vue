<template>
  <div class="dashboard">
    <div class="stat-grid">
      <div v-for="card in cards" :key="card.label" class="stat-card">
        <p class="stat-label">{{ card.label }}</p>
        <p class="stat-value">{{ card.value }}</p>
      </div>
    </div>

    <div class="chart-grid">
      <div class="panel">
        <h3 class="panel-title">近 7 日订单趋势</h3>
        <div ref="chartRef" class="chart"></div>
      </div>
      <div class="panel">
        <h3 class="panel-title">热门商品</h3>
        <div v-if="!dashboard?.hotProducts?.length" class="empty">暂无数据</div>
        <div v-else class="hot-list">
          <div v-for="(product, index) in dashboard.hotProducts" :key="product.id" class="hot-item">
            <span class="hot-rank">{{ index + 1 }}</span>
            <img v-img :src="product.mainImage" class="hot-image" />
            <span class="hot-name ellipsis">{{ product.name }}</span>
            <span class="hot-sales">销量 {{ product.sales }}</span>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, ref } from 'vue'
import * as echarts from 'echarts'
import { getDashboard, getStatsTrend } from '@/api/admin'

const dashboard = ref(null)
const chartRef = ref()
let chart = null

const cards = computed(() => [
  { label: '今日订单', value: dashboard.value?.todayOrders ?? '-' },
  { label: '今日销售额', value: `¥${Number(dashboard.value?.todaySales || 0).toFixed(2)}` },
  { label: '活跃用户', value: dashboard.value?.activeUsers ?? '-' },
  { label: 'AI 调用次数', value: dashboard.value?.aiCalls ?? '-' },
  { label: 'Token 消耗', value: dashboard.value?.tokenUsage ?? '-' }
])

onMounted(async () => {
  try {
    const res = await getDashboard()
    dashboard.value = res.data
  } catch {
    dashboard.value = null
  }
  initChart()
})

async function initChart() {
  try {
    const res = await getStatsTrend(7)
    const trend = res.data || []
    chart = echarts.init(chartRef.value)
    chart.setOption({
      tooltip: { trigger: 'axis' },
      grid: { left: 40, right: 20, top: 30, bottom: 30 },
      xAxis: { type: 'category', data: trend.map((item) => item.day) },
      yAxis: { type: 'value' },
      series: [
        {
          name: '订单数',
          type: 'line',
          smooth: true,
          areaStyle: { opacity: 0.15 },
          data: trend.map((item) => item.orderCount)
        }
      ]
    })
  } catch {
    // 趋势加载失败不影响页面
  }
}

function handleResize() {
  chart?.resize()
}

onMounted(() => {
  window.addEventListener('resize', handleResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  chart?.dispose()
})
</script>

<style scoped>
.stat-grid {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 14px;
  margin-bottom: 16px;
}

.stat-card {
  background: var(--color-card);
  border-radius: var(--radius);
  box-shadow: var(--shadow-card);
  padding: 18px;
}

.stat-label {
  color: var(--color-text-muted);
  font-size: 13px;
}

.stat-value {
  margin-top: 10px;
  font-size: 24px;
  font-weight: 700;
  color: var(--color-primary);
}

.chart-grid {
  display: grid;
  grid-template-columns: 1.4fr 1fr;
  gap: 16px;
}

.panel {
  background: var(--color-card);
  border-radius: var(--radius);
  box-shadow: var(--shadow-card);
  padding: 20px;
}

.panel-title {
  font-size: 15px;
  margin-bottom: 14px;
}

.chart {
  height: 320px;
}

.empty {
  text-align: center;
  color: var(--color-text-muted);
  padding: 40px 0;
}

.hot-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 8px 0;
}

.hot-rank {
  width: 22px;
  height: 22px;
  border-radius: 4px;
  background: var(--color-bg);
  color: var(--color-text-secondary);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  font-weight: 600;
}

.hot-image {
  width: 40px;
  height: 40px;
  border-radius: 6px;
  object-fit: cover;
  background: var(--color-bg);
}

.hot-name {
  flex: 1;
  min-width: 0;
  font-size: 13px;
}

.hot-sales {
  font-size: 12px;
  color: var(--color-text-muted);
}

@media (max-width: 992px) {
  .stat-grid {
    grid-template-columns: repeat(2, 1fr);
  }

  .chart-grid {
    grid-template-columns: 1fr;
  }
}
</style>
