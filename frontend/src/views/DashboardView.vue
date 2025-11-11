<template>
  <section class="page-section">
    <header class="flex flex-col gap-2">
      <p class="text-sm uppercase tracking-[0.18em] text-slate-400">Dashboard</p>
      <h2 class="text-3xl font-semibold text-slate-900">
        欢迎回来，{{ auth.currentUser?.username || '成员' }}
      </h2>
      <p class="text-base text-slate-500">
        关注 {{ auth.currentUser?.departmentName || '本部门' }} 的最新提交进展与提醒信息。
      </p>
    </header>

    <DataStateWrapper :loading="loading" :error-message="errorMessage" @retry="loadSummary">
      <div class="grid gap-4 lg:grid-cols-3">
        <el-card
          shadow="hover"
          :class="isSubmitted ? 'border-emerald-200 bg-emerald-50/70' : 'border-rose-200 bg-red-50/60'"
          class="border fade-card"
        >
          <template #header>
            <div class="flex items-center justify-between">
              <span class="text-slate-500 text-sm">本周状态</span>
              <el-tag :type="isSubmitted ? 'success' : 'danger'">{{ weekLabel }}</el-tag>
            </div>
          </template>
          <p class="text-4xl font-semibold text-slate-900">
            {{ isSubmitted ? '已提交' : '未提交' }}
          </p>
          <p class="mt-3 text-sm text-slate-500">
            {{ isSubmitted ? '如需调整可重新编辑并覆盖。' : '请尽快完成提交，保持统计完整。' }}
          </p>
          <el-button
            v-if="!isSubmitted"
            type="primary"
            class="mt-4"
            @click="goTo('/write')"
          >
            立即填写
          </el-button>
        </el-card>

        <el-card shadow="hover" class="fade-card">
          <template #header>
            <div class="flex items-center justify-between">
              <span class="text-slate-500 text-sm">最近一次提交</span>
              <el-button text type="primary" @click="goTo('/history')">查看历史</el-button>
            </div>
          </template>
          <div v-if="latestReport">
            <p class="text-2xl font-semibold text-slate-900">
              第 {{ latestReport.weekCount }} 周 · {{ latestReport.year }}
            </p>
            <p class="text-sm text-slate-500 mt-2">
              提交时间：{{ formatDate(latestReport.submittedAt) }}
            </p>
            <p class="mt-3 text-sm text-slate-600">
              {{ latestReport.contentPreview }}
            </p>
          </div>
          <el-empty v-else class="py-6" description="暂无历史记录" />
        </el-card>

        <el-card shadow="hover" class="fade-card bg-slate-50 text-slate-800">
          <template #header>
            <span class="text-sm uppercase tracking-[0.18em] text-slate-500">提醒</span>
          </template>
          <ul class="space-y-3">
            <li
              v-for="(item, index) in reminders"
              :key="index"
              class="flex items-start gap-2 text-sm leading-relaxed"
            >
              <span class="mt-1 size-1.5 rounded-full bg-primary"></span>
              <span>{{ item }}</span>
            </li>
          </ul>
        </el-card>
      </div>

      <el-card shadow="never" class="card-panel mt-4">
        <template #header>
          <div class="flex flex-col gap-2 md:flex-row md:items-center md:justify-between">
            <div>
              <h3 class="section-heading">最近提交</h3>
              <p class="text-sm text-slate-500">按时间倒序展示最近几次记录，点击条目可查看详情。</p>
            </div>
            <el-button text type="primary" @click="loadSummary">刷新</el-button>
          </div>
        </template>
        <el-timeline v-if="recentReports.length">
          <el-timeline-item
            v-for="item in recentReports"
            :key="item.id"
            :timestamp="formatDate(item.submittedAt)"
            placement="top"
            type="primary"
            class="cursor-pointer"
            @click="openDetail(item)"
          >
            <p class="font-medium text-slate-900">
              第 {{ item.weekCount }} 周 · {{ item.year }}
            </p>
            <p class="text-sm text-slate-500">
              {{ item.contentPreview }}
            </p>
          </el-timeline-item>
        </el-timeline>
        <el-empty v-else description="暂无记录" />
      </el-card>

      <el-dialog v-model="detailDialogVisible" width="640px" destroy-on-close class="slide-up">
        <template #header>
          <div>
            <h3 class="text-xl font-semibold text-slate-900">周报详情</h3>
            <p class="text-sm text-slate-500">
              第 {{ detail?.weekCount || selectedSummary?.weekCount || '--' }} 周 ·
              {{ detail?.year || selectedSummary?.year || '--' }} ·
              {{ formatDate(selectedSummary?.submittedAt) }}
            </p>
          </div>
        </template>
        <div v-if="detailError" class="text-sm text-rose-600">{{ detailError }}</div>
        <el-skeleton v-else-if="detailLoading" :rows="4" animated />
        <template v-else>
          <section class="space-y-2">
            <h4 class="text-sm font-medium text-slate-600">本周内容</h4>
            <pre class="whitespace-pre-wrap rounded-2xl bg-slate-50 px-4 py-3 text-sm text-slate-800">
{{ detail?.content }}            </pre>
          </section>
          <section class="space-y-2">
            <h4 class="text-sm font-medium text-slate-600">上周计划回溯</h4>
            <pre class="whitespace-pre-wrap rounded-2xl bg-slate-50 px-4 py-3 text-sm text-slate-800">
{{ detail?.lastContent }}            </pre>
          </section>
        </template>
        <template #footer>
          <el-button @click="detailDialogVisible = false">关闭</el-button>
        </template>
      </el-dialog>
    </DataStateWrapper>
  </section>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { fetchCurrentReport, fetchHistory, fetchReportDetail } from '@/api/report'
import type { ReportDetail, ReportSummary } from '@/types/report'
import DataStateWrapper from '@/components/common/DataStateWrapper.vue'
import { useAuthStore } from '@/stores/auth'
import { feedback } from '@/composables/useFeedback'


const auth = useAuthStore()
const router = useRouter()
const currentReport = ref<ReportDetail | null>(null)
const historyRecords = ref<ReportSummary[]>([])
const loading = ref(false)
const errorMessage = ref('')
const detailDialogVisible = ref(false)
const detail = ref<ReportDetail | null>(null)
const detailLoading = ref(false)
const detailError = ref('')
const selectedSummary = ref<ReportSummary | null>(null)

const isSubmitted = computed(() => Boolean(currentReport.value?.submitted))
const latestReport = computed(() => historyRecords.value[0] || null)
const recentReports = computed(() => historyRecords.value)

const weekLabel = computed(() => {
  if (!currentReport.value) return '--'
  return `第 ${currentReport.value.weekCount} 周 · ${currentReport.value.year}`
})

const reminders = computed(() => {
  const items: string[] = []
  if (!isSubmitted.value) {
    items.push('本周尚未提交，完成后可自动同步至后台统计。')
  } else {
    items.push('本周已完成提交，如需调整可重新编辑并覆盖。')
  }
  if (!historyRecords.value.length) {
    items.push('暂无历史记录，完成首次提交即可解锁时间线。')
  } else {
    const latest = historyRecords.value[0]!
    items.push(`最近提交发生在 ${formatDate(latest.submittedAt)}。`)
  }
  if (auth.currentUser?.role === 'MANAGER') {
    items.push('经理可通过部门列表与统计页面跟进成员完成度。')
  }
  return items
})


const loadSummary = async () => {
  loading.value = true
  errorMessage.value = ''
  try {
    const [currentRes, historyRes] = await Promise.all([
      fetchCurrentReport(),
      fetchHistory({ page: 0, size: 5 }),
    ])
    currentReport.value = currentRes.data
    historyRecords.value = historyRes.data.records
  } catch (error) {
    const message = (error as Error).message || '加载失败'
    errorMessage.value = message
    feedback.error(message)
  } finally {
    loading.value = false
  }
}

const goTo = (route: string) => {
  router.push(route)
}

const formatDate = (value?: string) => {
  if (!value) return '--'
  return new Date(value).toLocaleString()
}

const openDetail = async (summary: ReportSummary) => {
  selectedSummary.value = summary
  detail.value = null
  detailError.value = ''
  detailLoading.value = true
  detailDialogVisible.value = true
  try {
    const response = await fetchReportDetail(summary.id)
    detail.value = response.data
  } catch (error) {
    const message = (error as Error).message || '加载详情失败'
    detailError.value = message
    feedback.error(message)
  } finally {
    detailLoading.value = false
  }
}

onMounted(() => {
  loadSummary()
})
</script>
