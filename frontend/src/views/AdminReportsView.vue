<template>
  <section class="page-section">
    <header class="flex flex-col gap-2 md:flex-row md:items-center md:justify-between">
      <div>
        <p class="text-sm uppercase tracking-[0.18em] text-slate-400">Admin</p>
        <h2 class="text-3xl font-semibold text-slate-900">后台周报管理</h2>
        <p class="text-sm text-slate-500">组合筛选条件并查看任意周报详情。</p>
      </div>
    </header>

    <div class="card-panel fade-card">
      <el-form
        ref="formRef"
        :model="query"
        :rules="rules"
        label-position="top"
        class="grid gap-4 md:grid-cols-5"
        @submit.prevent
      >
        <el-form-item label="成员 ID" prop="memberId">
          <el-input
            v-model="query.memberId"
            type="number"
            placeholder="可选"
            clearable
          />
        </el-form-item>
        <el-form-item label="开始日期" prop="startDate">
          <el-date-picker
            v-model="query.startDate"
            type="date"
            value-format="YYYY-MM-DD"
            placeholder="选择开始日期"
            class="w-full"
          />
        </el-form-item>
        <el-form-item label="结束日期" prop="endDate">
          <el-date-picker
            v-model="query.endDate"
            type="date"
            value-format="YYYY-MM-DD"
            placeholder="选择结束日期"
            class="w-full"
          />
        </el-form-item>
        <el-form-item label="关键词">
          <el-input
            v-model="query.keyword"
            placeholder="成员名或内容片段"
            clearable
          />
        </el-form-item>
        <el-form-item label="每页数量">
          <el-select v-model="size" @change="handleSizeChange">
            <el-option :value="10" label="10 条/页" />
            <el-option :value="20" label="20 条/页" />
            <el-option :value="50" label="50 条/页" />
          </el-select>
        </el-form-item>
        <el-form-item class="md:col-span-5">
          <div class="flex flex-wrap gap-3">
            <el-button type="primary" :loading="loading" @click="applyFilters">筛选</el-button>
            <el-button @click="resetFilters">重置条件</el-button>
          </div>
        </el-form-item>
      </el-form>
    </div>

    <DataStateWrapper :loading="loading" :error-message="errorMessage" @retry="loadReports">
      <div class="table-card overflow-x-auto">
        <el-table :data="reports" border stripe empty-text="暂无数据">
          <el-table-column prop="id" label="ID" width="80" />
          <el-table-column label="成员" min-width="180">
            <template #default="{ row }">
              {{ row.authorName }} (#{{ row.authorId }})
            </template>
          </el-table-column>
          <el-table-column label="周次" width="120">
            <template #default="{ row }">第 {{ row.weekCount }} 周</template>
          </el-table-column>
          <el-table-column prop="year" label="年份" width="120" />
          <el-table-column label="提交时间" min-width="180">
            <template #default="{ row }">
              <span class="text-slate-500">{{ formatDate(row.submittedAt) }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="summary" label="摘要" min-width="240" show-overflow-tooltip />
          <el-table-column label="操作" width="140" align="right">
            <template #default="{ row }">
              <el-button type="primary" text @click="openDetail(row.id)">查看详情</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </DataStateWrapper>

    <div class="flex flex-wrap items-center justify-between gap-3">
      <p class="text-sm text-slate-500">第 {{ page }} 页 · 共 {{ total }} 条</p>
      <el-pagination
        background
        layout="prev, pager, next"
        :current-page="page"
        :page-size="size"
        :total="total"
        @current-change="handlePageChange"
      />
    </div>

    <el-dialog v-model="detailDialogVisible" width="720px" destroy-on-close class="slide-up">
      <template #header>
        <div>
          <h3 class="text-xl font-semibold text-slate-900">周报详情</h3>
          <p class="text-sm text-slate-500">
            {{ detail?.authorName }} (#{{ detail?.authorId }}) · 第 {{ detail?.weekCount }} 周 ·
            {{ detail?.year }} · {{ formatDate(detail?.submittedAt) }}
          </p>
        </div>
      </template>
      <div v-if="detailError" class="text-sm text-rose-600">{{ detailError }}</div>
      <el-skeleton v-else-if="detailLoading" :rows="6" animated />
      <template v-else>
        <section class="space-y-2">
          <h4 class="text-sm font-medium text-slate-600">本周内容</h4>
          <pre class="whitespace-pre-wrap rounded-2xl bg-slate-50 px-4 py-3 text-sm text-slate-800">
{{ detail?.content }}          </pre>
        </section>
        <section class="space-y-2">
          <h4 class="text-sm font-medium text-slate-600">上周计划回溯</h4>
          <pre class="whitespace-pre-wrap rounded-2xl bg-slate-50 px-4 py-3 text-sm text-slate-800">
{{ detail?.lastContent }}          </pre>
        </section>
      </template>
      <template #footer>
        <el-button @click="detailDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </section>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import type { FormInstance, FormRules } from 'element-plus'
import { fetchAdminReportDetail, fetchAdminReports } from '@/api/report'
import type { AdminReportDetail, AdminReportItem } from '@/types/report'
import DataStateWrapper from '@/components/common/DataStateWrapper.vue'
import { feedback } from '@/composables/useFeedback'

const reports = ref<AdminReportItem[]>([])
const page = ref(1)
const size = ref(10)
const total = ref(0)
const detail = ref<AdminReportDetail | null>(null)
const detailDialogVisible = ref(false)
const detailLoading = ref(false)
const detailError = ref('')
const loading = ref(false)
const errorMessage = ref('')
const formRef = ref<FormInstance | null>(null)

const query = reactive({
  memberId: '',
  startDate: '',
  endDate: '',
  keyword: '',
})

const validateMemberId = (_rule: any, value: string, callback: (error?: Error) => void) => {
  if (!value) return callback()
  const member = Number(value)
  if (Number.isNaN(member) || member <= 0) {
    callback(new Error('成员 ID 需为正整数'))
  } else {
    callback()
  }
}

const validateDateRange = (_rule: any, _value: string, callback: (error?: Error) => void) => {
  if (query.startDate && query.endDate) {
    if (new Date(query.startDate).getTime() > new Date(query.endDate).getTime()) {
      callback(new Error('开始日期不能晚于结束日期'))
      return
    }
  }
  callback()
}

const rules: FormRules<typeof query> = {
  memberId: [{ validator: validateMemberId, trigger: 'change' }],
  startDate: [{ validator: validateDateRange, trigger: 'change' }],
  endDate: [{ validator: validateDateRange, trigger: 'change' }],
}

const ensureValidFilters = async () => {
  if (!formRef.value) return true
  try {
    await formRef.value.validate()
    return true
  } catch {
    return false
  }
}

const loadReports = async () => {
  loading.value = true
  errorMessage.value = ''
  try {
    const params: Record<string, any> = { page: page.value - 1, size: size.value }
    if (query.memberId) params.memberId = Number(query.memberId)
    if (query.startDate) params.startDate = query.startDate
    if (query.endDate) params.endDate = query.endDate
    if (query.keyword) params.keyword = query.keyword
    const response = await fetchAdminReports(params)
    reports.value = response.data.records
    total.value = response.data.total
  } catch (error) {
    const message = (error as Error).message || '加载失败'
    errorMessage.value = message
    feedback.error(message)
  } finally {
    loading.value = false
  }
}

const applyFilters = async () => {
  if (!(await ensureValidFilters())) return
  page.value = 1
  loadReports()
}

const resetFilters = () => {
  query.memberId = ''
  query.startDate = ''
  query.endDate = ''
  query.keyword = ''
  formRef.value?.resetFields()
  applyFilters()
}

const handlePageChange = async (val: number) => {
  if (!(await ensureValidFilters())) return
  page.value = val
  loadReports()
}

const handleSizeChange = async (val: number) => {
  if (!(await ensureValidFilters())) return
  size.value = val
  page.value = 1
  loadReports()
}

const formatDate = (value?: string) => {
  if (!value) return '--'
  return new Date(value).toLocaleString()
}

const openDetail = async (id: number) => {
  detail.value = null
  detailError.value = ''
  detailLoading.value = true
  detailDialogVisible.value = true
  try {
    const response = await fetchAdminReportDetail(id)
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
  loadReports()
})
</script>
