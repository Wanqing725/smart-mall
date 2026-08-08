/**
 * 图片指令：懒加载 + 加载失败默认图
 * 用法：<img v-img :src="url" alt="" />
 */

const FALLBACK_IMAGE =
  'data:image/svg+xml;utf8,' +
  encodeURIComponent(
    '<svg xmlns="http://www.w3.org/2000/svg" width="200" height="200">' +
      '<rect width="100%" height="100%" fill="#f2f3f5"/>' +
      '<text x="50%" y="50%" fill="#c0c4cc" font-size="14" text-anchor="middle" dominant-baseline="middle">暂无图片</text>' +
      '</svg>'
  )

export default {
  mounted(el) {
    el.loading = 'lazy'
    el.addEventListener(
      'error',
      () => {
        el.src = FALLBACK_IMAGE
      },
      { once: true }
    )
  }
}
