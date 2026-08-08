/**
 * 图片压缩工具：压缩并转 WebP（浏览器支持时）
 *
 * @param {File|Blob} file 原始文件
 * @param {Object} options { maxSize, quality }
 * @returns {Promise<Blob>} 压缩后的 Blob
 */
export async function compressImage(file, { maxSize = 800, quality = 0.85 } = {}) {
  if (!file || !file.type?.startsWith('image/')) {
    return file
  }
  try {
    const bitmap = await createImageBitmap(file)
    const scale = Math.min(1, maxSize / Math.max(bitmap.width, bitmap.height))
    const canvas = document.createElement('canvas')
    canvas.width = Math.round(bitmap.width * scale)
    canvas.height = Math.round(bitmap.height * scale)
    const context = canvas.getContext('2d')
    context.drawImage(bitmap, 0, 0, canvas.width, canvas.height)
    bitmap.close()
    const supportsWebp = canvas.toDataURL('image/webp').startsWith('data:image/webp')
    const format = supportsWebp ? 'image/webp' : 'image/jpeg'
    const blob = await new Promise((resolve) => canvas.toBlob(resolve, format, quality))
    return blob || file
  } catch {
    return file
  }
}
