<template>
  <el-dialog
    :model-value="modelValue"
    :title="address ? '编辑地址' : '新增地址'"
    width="520px"
    @update:model-value="emit('update:modelValue', $event)"
  >
    <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
      <el-form-item label="收货人" prop="receiverName">
        <el-input v-model="form.receiverName" placeholder="收货人姓名" />
      </el-form-item>
      <el-form-item label="手机号" prop="receiverPhone">
        <el-input v-model="form.receiverPhone" placeholder="收货人手机号" maxlength="11" />
      </el-form-item>
      <el-form-item label="省/市/区" required>
        <div class="region-row">
          <el-input v-model="form.province" placeholder="省" />
          <el-input v-model="form.city" placeholder="市" />
          <el-input v-model="form.district" placeholder="区/县" />
        </div>
      </el-form-item>
      <el-form-item label="详细地址" prop="detailAddress">
        <el-input v-model="form.detailAddress" placeholder="街道、门牌号等" />
      </el-form-item>
      <el-form-item label="标签">
        <el-input v-model="form.tag" placeholder="家 / 公司" maxlength="16" />
      </el-form-item>
      <el-form-item label="设为默认">
        <el-switch v-model="isDefault" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="emit('update:modelValue', false)">取消</el-button>
      <el-button type="primary" :loading="submitting" @click="onSubmit">保存</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { reactive, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import 'element-plus/es/components/message/style/css'
import { addAddress, updateAddress } from '@/api/user'

const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false
  },
  address: {
    type: Object,
    default: null
  }
})

const emit = defineEmits(['update:modelValue', 'saved'])
const formRef = ref()
const submitting = ref(false)

const form = reactive({
  receiverName: '',
  receiverPhone: '',
  province: '',
  city: '',
  district: '',
  detailAddress: '',
  tag: ''
})
const isDefault = ref(false)

const rules = {
  receiverName: [{ required: true, message: '请输入收货人姓名', trigger: 'blur' }],
  receiverPhone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }
  ],
  detailAddress: [{ required: true, message: '请输入详细地址', trigger: 'blur' }]
}

watch(
  () => props.modelValue,
  (visible) => {
    if (visible) {
      if (props.address) {
        form.receiverName = props.address.receiverName || ''
        form.receiverPhone = props.address.receiverPhone || ''
        form.province = props.address.province || ''
        form.city = props.address.city || ''
        form.district = props.address.district || ''
        form.detailAddress = props.address.detailAddress || ''
        form.tag = props.address.tag || ''
        isDefault.value = props.address.isDefault === 1
      } else {
        Object.assign(form, {
          receiverName: '',
          receiverPhone: '',
          province: '',
          city: '',
          district: '',
          detailAddress: '',
          tag: ''
        })
        isDefault.value = false
      }
    }
  }
)

async function onSubmit() {
  await formRef.value.validate()
  submitting.value = true
  try {
    const payload = {
      ...form,
      isDefault: isDefault.value ? 1 : 0
    }
    if (props.address) {
      await updateAddress({ id: props.address.id, ...payload })
    } else {
      await addAddress(payload)
    }
    ElMessage.success('保存成功')
    emit('update:modelValue', false)
    emit('saved')
  } catch {
    // 错误提示已统一处理
  } finally {
    submitting.value = false
  }
}
</script>

<style scoped>
.region-row {
  display: flex;
  gap: 8px;
  width: 100%;
}
</style>
