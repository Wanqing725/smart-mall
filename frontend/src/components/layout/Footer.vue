<template>
  <footer class="footer">
    <div class="container">
      <div class="footer-links">
        <div v-for="group in linkGroups" :key="group.title" class="footer-group">
          <h4 class="group-title">{{ group.title }}</h4>
          <ul class="group-list">
            <li v-for="link in group.links" :key="link.text">
              <a :href="link.href" target="_blank" rel="noopener noreferrer">{{ link.text }}</a>
            </li>
          </ul>
        </div>
      </div>
      <div class="footer-bottom">
        <p>© 2026 smart-mall 商城 版权所有</p>
        <p>增值电信业务经营许可证：浙B2-20260000 ｜ 浙ICP备2026000000号-1</p>
        <p>客服邮箱：service@smart-mall.example.com ｜ 客服电话：400-000-0000</p>
      </div>
    </div>
  </footer>
</template>

<script setup>
const linkGroups = [
  {
    title: '购物指南',
    links: [
      { text: '购物流程', href: 'https://www.example.com/guide' },
      { text: '会员介绍', href: 'https://www.example.com/vip' },
      { text: '常见问题', href: 'https://www.example.com/faq' }
    ]
  },
  {
    title: '配送方式',
    links: [
      { text: '上门自提', href: 'https://www.example.com/pickup' },
      { text: '配送范围', href: 'https://www.example.com/delivery' },
      { text: '运费标准', href: 'https://www.example.com/freight' }
    ]
  },
  {
    title: '支付方式',
    links: [
      { text: '在线支付', href: 'https://www.example.com/pay' },
      { text: '货到付款', href: 'https://www.example.com/cod' }
    ]
  },
  {
    title: '售后服务',
    links: [
      { text: '售后政策', href: 'https://www.example.com/aftersale' },
      { text: '价格保护', href: 'https://www.example.com/price' },
      { text: '退款说明', href: 'https://www.example.com/refund' }
    ]
  }
]
</script>

<style scoped>
.footer {
  margin-top: 40px;
  background: var(--color-card);
  border-top: 1px solid var(--color-border);
}

.footer-links {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 24px;
  padding: 32px 0;
}

.group-title {
  font-size: 14px;
  margin-bottom: 12px;
  color: var(--color-text);
}

.group-list {
  list-style: none;
}

.group-list li {
  margin-bottom: 8px;
}

.group-list a {
  color: var(--color-text-secondary);
  font-size: 13px;
}

.group-list a:hover {
  color: var(--color-primary);
}

.footer-bottom {
  border-top: 1px solid var(--color-border);
  padding: 16px 0;
  text-align: center;
  color: var(--color-text-muted);
  font-size: 12px;
  line-height: 1.8;
}

@media (max-width: 768px) {
  .footer-links {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>
