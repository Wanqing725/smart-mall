import request from './request'

/**
 * AI 会话接口
 */
export function getSessionList() {
  return request.get('/ai/session/list')
}

export function getSessionMessages(sessionId) {
  return request.get(`/ai/session/${sessionId}`)
}
