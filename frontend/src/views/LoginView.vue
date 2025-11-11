<template>
  <div class="login-layout">
    <el-card class="login-card slide-up" shadow="always">
      <template #header>
        <div class="text-center">
          <h1 class="text-2xl font-semibold text-slate-900">周报系统登录</h1>
          <p class="text-sm text-slate-500 mt-1">使用管理员或成员账号进入系统</p>
        </div>
      </template>
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top" @submit.prevent>
        <el-form-item label="账号" prop="account">
          <el-input v-model="form.account" placeholder="请输入账号" />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model="form.password" type="password" show-password placeholder="请输入密码" />
        </el-form-item>
        <el-form-item>
          <el-checkbox v-model="form.rememberMe">记住我</el-checkbox>
        </el-form-item>
        <el-alert
          v-if="errorMessage"
          :title="errorMessage"
          type="error"
          show-icon
          class="mb-3"
        />
        <el-button
          type="primary"
          size="large"
          class="w-full"
          :loading="auth.loading"
          @click="handleSubmit"
        >
          {{ auth.loading ? '登录中...' : '登录' }}
        </el-button>
      </el-form>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue'
import type { FormInstance, FormRules } from 'element-plus'
import { useRouter, useRoute } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const auth = useAuthStore()
const router = useRouter()
const route = useRoute()
const errorMessage = ref('')
const formRef = ref<FormInstance | null>(null)

const form = reactive({
  account: '',
  password: '',
  rememberMe: true,
})

const rules: FormRules<typeof form> = {
  account: [{ required: true, message: '请输入账号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
}

const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    errorMessage.value = ''
    try {
      await auth.login(form)
      const redirect = (route.query.redirect as string) || '/dashboard'
      router.push(redirect)
    } catch (error: any) {
      errorMessage.value = error.response?.data?.message || '登录失败，请稍后再试'
    }
  })
}
</script>

<style scoped>
.login-layout {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 24px;
  background: linear-gradient(135deg, #eef2ff, #e0e7ff);
}

.login-card {
  width: 100%;
  max-width: 420px;
}
</style>
