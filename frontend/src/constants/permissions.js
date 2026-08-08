/**
 * 权限码定义：按钮权限由该集合驱动。
 * 当前开发环境默认全部授予；接入后端权限数据后，可按管理员角色过滤。
 */
export const ALL_PERMISSIONS = [
  'product:create',
  'product:update',
  'product:delete',
  'category:create',
  'category:update',
  'category:delete',
  'brand:create',
  'brand:update',
  'brand:delete',
  'order:ship',
  'order:complete',
  'user:disable',
  'prompt:edit',
  'model:edit',
  'notice:edit',
  'banner:edit',
  'role:edit',
  'permission:edit',
  'admin:manage'
]
