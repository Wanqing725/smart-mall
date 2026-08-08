<template>
  <div class="admin-login">
    <div class="login-card">
      <h1 class="login-title">smart-mall 管理后台</h1>
      <p class="login-subtitle">管理员登录</p>
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" placeholder="管理员账号" />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model="form.password" type="password" show-password placeholder="管理员密码" />
        </el-form-item>
        <el-button type="primary" class="login-btn" :loading="submitting" @click="onSubmit">
          登 录
        </el-button>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import 'element-plus/es/components/message/style/css'
import { adminLogin } from '@/api/admin'
import { useAdminStore } from '@/stores/admin'

const router = useRouter()
const adminStore = useAdminStore()
const formRef = ref()
const submitting = ref(false)

const form = reactive({ username: '', password: '' })
const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

async function onSubmit() {
  await formRef.value.validate()
  submitting.value = true
  try {
    const res = await adminLogin({ username: form.username, password: form.password })
    adminStore.setLogin(res.data)
    ElMessage.success('登录成功')
    router.push('/admin/dashboard')
  } catch {
    // 错误提示已统一处理
  } finally {
    submitting.value = false
  }
}
</script>

<style scoped>
.admin-login {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #1d1e20, #2b1c12);
}

.login-card {
  width: 380px;
  background: var(--color-card);
  border-radius: 12px;
  box-shadow: var(--shadow-card);
  padding: 40px 32px;
}

.login-title {
  font-size: 22px;
  text-align: center;
}

.login-subtitle {
  text-align: center;
  color: var(--color-text-muted);
  margin: 8px 0 24px;
}

.login-btn {
  width: 100%;
}
</style>
