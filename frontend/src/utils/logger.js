/**
 * 统一前端日志：支持按级别输出，可通过 localStorage.logLevel 控制（debug/info/warn/error）
 */
const LEVELS = { debug: 0, info: 1, warn: 2, error: 3 }
const currentLevel = LEVELS[localStorage.getItem('logLevel') || 'info'] ?? LEVELS.info

function log(level, ...args) {
  if (LEVELS[level] < currentLevel) return
  const method = level === 'debug' ? 'debug' : level
  console[method](`[smart-mall:${level}]`, ...args)
}

export const logger = {
  debug: (...args) => log('debug', ...args),
  info: (...args) => log('info', ...args),
  warn: (...args) => log('warn', ...args),
  error: (...args) => log('error', ...args)
}
