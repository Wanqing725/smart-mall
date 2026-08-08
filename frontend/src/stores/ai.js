import { defineStore } from 'pinia'
import { ref } from 'vue'
import { getSessionList, getSessionMessages } from '@/api/ai'

const AGENT_CHAT_URL = '/api/ai/agent/chat'

let seq = 0
function newId() {
  seq += 1
  return `msg-${Date.now()}-${seq}`
}

/**
 * AI 客服状态：会话列表、消息、SSE 流式、停止/重答/反馈
 */
export const useAiStore = defineStore('ai', () => {
  const sessions = ref([])
  const currentSessionId = ref('')
  const messages = ref([])
  const loadingSessions = ref(false)
  const loadingMessages = ref(false)
  const sending = ref(false)
  let controller = null

  async function fetchSessions() {
    loadingSessions.value = true
    try {
      const res = await getSessionList()
      sessions.value = res.data || []
    } catch {
      sessions.value = []
    } finally {
      loadingSessions.value = false
    }
  }

  async function openSession(sessionId) {
    if (sending.value) {
      stop()
    }
    currentSessionId.value = sessionId
    loadingMessages.value = true
    try {
      const res = await getSessionMessages(sessionId)
      messages.value = (res.data || []).map((message) => ({
        id: String(message.id),
        role: message.role === 1 ? 'user' : 'assistant',
        content: message.content || '',
        feedback: null,
        usage: null,
        error: '',
        streaming: false
      }))
    } catch {
      messages.value = []
    } finally {
      loadingMessages.value = false
    }
  }

  function newChat() {
    if (sending.value) {
      stop()
    }
    currentSessionId.value = ''
    messages.value = []
  }

  function findMessage(id) {
    return messages.value.find((message) => message.id === id)
  }

  function updateMessage(id, patch) {
    const message = findMessage(id)
    if (message) {
      Object.assign(message, patch)
    }
  }

  function appendContent(id, delta) {
    const message = findMessage(id)
    if (message) {
      message.content += delta
    }
  }

  function handleEvent(chunk, assistantId) {
    let event = 'message'
    let data = ''
    for (const line of chunk.split('\n')) {
      if (line.startsWith('event:')) {
        event = line.slice(6).trim()
      } else if (line.startsWith('data:')) {
        data = line.slice(5).trim()
      }
    }
    if (event === 'session' && data) {
      currentSessionId.value = data
    }
    if (event === 'message' && data) {
      appendContent(assistantId, data)
    }
    if (event === 'error' && data) {
      updateMessage(assistantId, { error: data, streaming: false })
    }
    if (event === 'done' && data) {
      try {
        const info = JSON.parse(data)
        updateMessage(assistantId, {
          usage: {
            prompt: info.promptTokens,
            completion: info.completionTokens,
            total: info.totalTokens
          }
        })
      } catch {
        // 忽略解析失败
      }
    }
  }

  /**
   * 发送消息：fetch + ReadableStream 解析 SSE（POST，不使用 EventSource）
   */
  async function send(text) {
    const content = String(text || '').trim()
    if (!content || sending.value) {
      return
    }
    messages.value.push({ id: newId(), role: 'user', content, feedback: null })
    const assistantId = newId()
    messages.value.push({
      id: assistantId,
      role: 'assistant',
      content: '',
      feedback: null,
      usage: null,
      error: '',
      streaming: true
    })
    sending.value = true
    controller = new AbortController()
    const token = localStorage.getItem('token')
    try {
      const response = await fetch(AGENT_CHAT_URL, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
          Accept: 'text/event-stream',
          Authorization: `Bearer ${token}`
        },
        body: JSON.stringify({
          message: content,
          sessionId: currentSessionId.value || undefined
        }),
        signal: controller.signal
      })
      if (!response.ok || !response.body) {
        throw new Error(`请求失败（${response.status}）`)
      }
      const reader = response.body.getReader()
      const decoder = new TextDecoder()
      let buffer = ''
      while (true) {
        const { done, value } = await reader.read()
        if (done) {
          break
        }
        buffer += decoder.decode(value, { stream: true })
        let index
        while ((index = buffer.indexOf('\n\n')) !== -1) {
          const chunk = buffer.slice(0, index)
          buffer = buffer.slice(index + 2)
          handleEvent(chunk, assistantId)
        }
      }
    } catch (error) {
      if (error.name !== 'AbortError') {
        updateMessage(assistantId, { error: error.message || '请求失败', streaming: false })
      }
    } finally {
      sending.value = false
      controller = null
      const message = findMessage(assistantId)
      if (message) {
        message.streaming = false
        if (!message.content && !message.error) {
          message.content = '（未生成内容）'
        }
      }
      fetchSessions()
    }
  }

  function stop() {
    if (controller) {
      controller.abort()
      controller = null
    }
  }

  async function regenerate() {
    const lastUser = [...messages.value].reverse().find((message) => message.role === 'user')
    if (!lastUser) {
      return
    }
    if (sending.value) {
      stop()
    }
    const lastIndex = messages.value.findIndex((message) => message.id === lastUser.id)
    messages.value = messages.value.slice(0, lastIndex + 1)
    await send(lastUser.content)
  }

  function setFeedback(id, type) {
    const message = findMessage(id)
    if (message && message.role === 'assistant' && !message.streaming) {
      message.feedback = message.feedback === type ? null : type
    }
  }

  return {
    sessions,
    currentSessionId,
    messages,
    loadingSessions,
    loadingMessages,
    sending,
    fetchSessions,
    openSession,
    newChat,
    send,
    stop,
    regenerate,
    setFeedback
  }
})
