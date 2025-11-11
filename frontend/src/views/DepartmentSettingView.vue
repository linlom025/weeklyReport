<template>
  <section class="page-section max-w-2xl">
    <el-card shadow="never">
      <template #header>
        <div>
          <h2 class="text-2xl font-semibold text-slate-900">部门配置</h2>
          <p class="text-sm text-slate-500">系统仅维护一个部门，可在此调整显示名称。</p>
        </div>
      </template>
      <el-form :model="form" :rules="rules" ref="formRef" label-width="96px" @submit.prevent>
        <el-form-item label="部门名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入部门名称" />
        </el-form-item>
        <div class="flex justify-end gap-3">
          <el-button :loading="saving" type="primary" @click="handleSubmit">
            {{ saving ? '保存中...' : '保存' }}
          </el-button>
        </div>
      </el-form>
    </el-card>
  </section>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import type { FormInstance, FormRules } from 'element-plus'
import { fetchDepartmentSetting, updateDepartmentSetting } from '@/api/admin'
import { feedback } from '@/composables/useFeedback'

const formRef = ref<FormInstance | null>(null)
const saving = ref(false)
const form = reactive({
  name: '',
})

const rules: FormRules<typeof form> = {
  name: [{ required: true, message: '请输入部门名称', trigger: 'blur' }],
}

const loadSetting = async () => {
  const response = await fetchDepartmentSetting()
  form.name = response.data.name
}

const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    saving.value = true
    try {
      await updateDepartmentSetting({ name: form.name })
      feedback.success('保存成功')
    } finally {
      saving.value = false
    }
  })
}

onMounted(() => {
  loadSetting()
})
</script>
