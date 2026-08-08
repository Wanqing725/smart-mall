<template>
  <!-- eslint-disable-next-line vue/no-v-html -- markdown-it 已开启 html:false，内容会被转义 -->
  <div ref="contentRef" class="markdown-body" v-html="html"></div>
</template>

<script setup>
import { computed, nextTick, onMounted, ref, watch } from 'vue'
import MarkdownIt from 'markdown-it'
import hljs from 'highlight.js'
import 'highlight.js/styles/github.css'

const props = defineProps({
  content: {
    type: String,
    default: ''
  }
})

const contentRef = ref()

const md = new MarkdownIt({
  html: false,
  linkify: true,
  breaks: true,
  highlight(str, lang) {
    if (lang && hljs.getLanguage(lang)) {
      try {
        return `<pre class="hljs"><code>${hljs.highlight(str, { language: lang, ignoreIllegals: true }).value}</code></pre>`
      } catch {
        // 回退到转义
      }
    }
    return `<pre class="hljs"><code>${md.utils.escapeHtml(str)}</code></pre>`
  }
})

const defaultFence = md.renderer.rules.fence
md.renderer.rules.fence = (tokens, idx, options, env, slf) => {
  const token = tokens[idx]
  if (token.info.trim() === 'mermaid') {
    return `<div class="mermaid">${md.utils.escapeHtml(token.content)}</div>`
  }
  return defaultFence(tokens, idx, options, env, slf)
}

const html = computed(() => md.render(props.content || ''))

let mermaidPromise = null
let mermaidInitialized = false

watch(
  html,
  async () => {
    await nextTick()
    renderMermaid()
  }
)

onMounted(async () => {
  await nextTick()
  renderMermaid()
})

async function renderMermaid() {
  const nodes = contentRef.value?.querySelectorAll('.mermaid')
  if (!nodes || !nodes.length) {
    return
  }
  try {
    // Mermaid 按需加载，避免进入主包
    if (!mermaidPromise) {
      mermaidPromise = import('mermaid')
    }
    const mermaid = (await mermaidPromise).default
    if (!mermaidInitialized) {
      mermaid.initialize({
        startOnLoad: false,
        securityLevel: 'loose',
        theme: 'default',
        fontFamily: 'inherit'
      })
      mermaidInitialized = true
    }
    await mermaid.run({ nodes })
  } catch {
    // Mermaid 渲染失败不阻塞对话
  }
}
</script>

<style>
.markdown-body {
  line-height: 1.7;
  word-break: break-word;
  font-size: 14px;
}

.markdown-body p {
  margin: 8px 0;
}

.markdown-body pre {
  background: #f6f8fa;
  border-radius: 6px;
  padding: 12px;
  overflow-x: auto;
  margin: 8px 0;
}

.markdown-body code {
  font-family: Consolas, Monaco, 'Courier New', monospace;
  font-size: 13px;
}

.markdown-body :not(pre) > code {
  background: #f0f1f3;
  padding: 2px 5px;
  border-radius: 4px;
}

.markdown-body table {
  border-collapse: collapse;
  margin: 8px 0;
}

.markdown-body th,
.markdown-body td {
  border: 1px solid var(--color-border);
  padding: 6px 10px;
}

.markdown-body a {
  color: var(--color-primary);
}

.markdown-body ul,
.markdown-body ol {
  padding-left: 22px;
}

.markdown-body blockquote {
  border-left: 3px solid var(--color-border);
  padding-left: 12px;
  color: var(--color-text-secondary);
  margin: 8px 0;
}

.markdown-body .mermaid {
  text-align: center;
  margin: 12px 0;
}
</style>
