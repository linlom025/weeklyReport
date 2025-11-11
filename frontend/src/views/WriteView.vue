<template>
  <section class="page-section mx-auto max-w-6xl">
    <header class="flex flex-col gap-2 md:flex-row md:items-center md:justify-between">
      <div>
        <p class="text-sm uppercase tracking-[0.2em] text-slate-400">Weekly Report</p>
        <h2 class="text-3xl font-semibold text-slate-900">本周周报</h2>
        <p class="text-sm text-slate-500">
          {{ weekInfo ? `第 ${weekInfo.weekCount} 周 · ${weekInfo.year}` : '正在获取周次信息' }}
        </p>
      </div>
      <div class="flex flex-wrap gap-3">
        <button type="button" class="ghost-button" @click="loadCurrent" :disabled="loading">
          {{ loading ? '刷新中…' : '刷新当前' }}
        </button>
        <button type="button" class="ghost-button" @click="loadLast" :disabled="loading">
          {{ loading ? '获取中…' : '引用上周' }}
        </button>
      </div>
    </header>

    <div class="grid gap-6 lg:grid-cols-[320px,1fr]">
      <aside class="card-panel flex flex-col gap-5">
        <div class="flex items-center justify-between">
          <div>
            <p class="text-sm text-slate-500">当前周次</p>
            <p class="mt-1 text-3xl font-semibold text-slate-900">
              {{ weekInfo ? `第 ${weekInfo.weekCount} 周` : '--' }}
            </p>
          </div>
          <span class="soft-badge bg-slate-100 text-slate-600">
            {{ weekInfo ? weekInfo.year : '--' }}
          </span>
        </div>
        <dl class="space-y-2 text-sm text-slate-500">
          <div class="flex items-center justify-between">
            <dt>最新同步</dt>
            <dd class="font-medium text-slate-900">{{ formatDate(lastSyncedAt) }}</dd>
          </div>
          <div class="flex items-center justify-between">
            <dt>操作状态</dt>
            <dd :class="submitting ? 'text-amber-600' : 'text-emerald-600'">
              {{ submitting ? '提交中…' : '可编辑' }}
            </dd>
          </div>
        </dl>
        <div class="rounded-2xl border border-dashed border-slate-200 p-4">
          <p class="text-sm font-medium text-slate-600">推荐结构</p>
          <div class="mt-3 flex flex-wrap gap-2 text-xs">
            <span
              v-for="section in sectionTemplate"
              :key="section"
              class="soft-badge bg-slate-100 text-slate-600"
            >
              {{ section }}
            </span>
          </div>
        </div>
        <ul class="space-y-2 rounded-2xl bg-slate-50 p-4 text-sm text-slate-600">
          <li v-for="tip in writingTips" :key="tip" class="flex items-start gap-2">
            <span class="mt-1 size-1.5 rounded-full bg-primary"></span>
            <span>{{ tip }}</span>
          </li>
        </ul>
      </aside>

      <form class="card-panel space-y-6" @submit.prevent="handleSubmit">
        <div class="space-y-2">
          <label class="text-sm font-medium text-slate-600" for="current-content">本周内容</label>
          <el-input
            id="current-content"
            v-model="form.content"
            type="textarea"
            :autosize="{ minRows: 12 }"
            maxlength="4000"
            placeholder="围绕本周计划、成果、问题与下周计划撰写周报。"
            show-word-limit
          />
        </div>
        <div class="space-y-2">
          <label class="text-sm font-medium text-slate-600" for="last-content">上周计划回溯</label>
          <el-input
            id="last-content"
            v-model="form.lastContent"
            type="textarea"
            :autosize="{ minRows: 6 }"
            maxlength="2000"
            placeholder="记录上周计划的完成情况或遗留问题。"
            show-word-limit
          />
        </div>
        <div
          v-if="errorMessage"
          class="rounded-xl border border-rose-200 bg-rose-50 px-4 py-3 text-sm text-rose-700"
        >
          {{ errorMessage }}
        </div>
        <div
          v-if="successMessage"
          class="rounded-xl border border-emerald-200 bg-emerald-50 px-4 py-3 text-sm text-emerald-700"
        >
          {{ successMessage }}
        </div>
        <div class="flex flex-wrap gap-3">
          <el-button
            type="primary"
            class="flex-1"
            size="large"
            :loading="submitting"
            @click="handleSubmit"
          >
            {{ submitting ? '提交中…' : '提交周报' }}
          </el-button>
          <el-button
            class="flex-1"
            size="large"
            :disabled="loading || submitting"
            @click="loadCurrent"
          >
            重置为草稿
          </el-button>
        </div>
      </form>
    </div>

    <el-dialog v-model="confirmVisible" width="420px" destroy-on-close class="slide-up">
      <template #header>
        <h3 class="text-xl font-semibold text-slate-900">检测到本周已有周报</h3>
      </template>
      <p class="text-sm text-slate-500">
        {{ confirmMessage || '覆盖后将以最新内容为准，历史列表仍可查看旧版本。' }}
      </p>
      <template #footer>
        <div class="flex flex-wrap gap-3">
          <el-button class="flex-1" @click="closeConfirm">取消</el-button>
          <el-button type="danger" class="flex-1" @click="confirmOverwriteSubmit">确认覆盖</el-button>
        </div>
      </template>
    </el-dialog>
  </section>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { fetchCurrentReport, fetchLastReport, submitReport } from '@/api/report'
import type { ReportForm } from '@/types/report'

const router = useRouter()
const loading = ref(false)
const submitting = ref(false)
const weekInfo = ref<{ weekCount: number; year: number } | null>(null)
const lastSyncedAt = ref<string | null>(null)
const form = reactive<ReportForm>({
  content: '',
  lastContent: '',
})
const errorMessage = ref('')
const successMessage = ref('')
const confirmVisible = ref(false)
const confirmMessage = ref('')

const writingTips = [
  '围绕「上周计划 / 本周成果 / 问题 / 下周计划」结构撰写，便于阅读。',
  '提交后可再次覆盖，本周数据以最后一次提交为准。',
]
const sectionTemplate = ['上周计划', '计划外事项', '问题与风险', '未解决事项', '下周计划']

const loadCurrent = async () => {
  loading.value = true
  errorMessage.value = ''
  successMessage.value = ''
  try {
    const response = await fetchCurrentReport()
    form.content = response.data.content || ''
    form.lastContent = response.data.lastContent || ''
    weekInfo.value = {
      weekCount: response.data.weekCount,
      year: response.data.year,
    }
    lastSyncedAt.value = response.data.updatedAt || response.data.createdAt || null
  } catch (error) {
    errorMessage.value = extractErrorMessage(error, '加载当前周报失败')
  } finally {
    loading.value = false
  }
}

const loadLast = async () => {
  loading.value = true
  errorMessage.value = ''
  successMessage.value = ''
  try {
    const response = await fetchLastReport()
    if (!response.data.submitted) {
      errorMessage.value = '暂无上周内容'
    } else {
      form.lastContent = response.data.content || ''
      successMessage.value = '已引用上周内容，可继续编辑。'
    }
  } catch (error) {
    errorMessage.value = extractErrorMessage(error, '加载上周周报失败')
  } finally {
    loading.value = false
  }
}

const handleSubmit = async () => {
  errorMessage.value = ''
  successMessage.value = ''
  if (!form.content.trim()) {
    errorMessage.value = '请填写本周内容'
    return
  }
  await doSubmit(false)
}

const doSubmit = async (overwrite: boolean) => {
  submitting.value = true
  try {
    await submitReport({ ...form, overwrite })
    successMessage.value = overwrite ? '已覆盖本周周报' : '提交成功，即将跳转到历史记录'
    setTimeout(() => {
      router.push('/history')
    }, 800)
  } catch (error) {
    const message = extractErrorMessage(error, '提交失败')
    if (!overwrite && message.includes('确认覆盖')) {
      openConfirm(message)
      return
    }
    errorMessage.value = message
  } finally {
    submitting.value = false
  }
}

const openConfirm = (message: string) => {
  confirmMessage.value = message
  confirmVisible.value = true
}

const closeConfirm = () => {
  confirmVisible.value = false
}

const confirmOverwriteSubmit = async () => {
  closeConfirm()
  await doSubmit(true)
}

const formatDate = (value?: string | null) => {
  if (!value) return '--'
  return new Date(value).toLocaleString()
}

const extractErrorMessage = (error: unknown, fallback: string) => {
  const maybeAxios = error as { response?: { data?: { message?: string } } }
  return maybeAxios?.response?.data?.message || (error as Error)?.message || fallback
}

onMounted(() => {
  loadCurrent()
})
</script>
