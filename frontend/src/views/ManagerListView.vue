<template>
  <section class="page-section">
    <header class="flex flex-col gap-2 md:flex-row md:items-center md:justify-between">
      <div>
        <p class="text-sm uppercase tracking-[0.18em] text-slate-400">Department</p>
        <h2 class="text-3xl font-semibold text-slate-900">部门周报列表</h2>
        <p class="text-sm text-slate-500">筛选成员与时间范围，快速定位关键信息。</p>
      </div>
    </header>

    <div class="card-panel fade-card">
      <el-form
        ref="formRef"
        :model="filters"
        :rules="rules"
        label-position="top"
        class="grid gap-4 md:grid-cols-4"
        @submit.prevent
      >
        <el-form-item label="成员名称（可选）" prop="memberName">
          <el-input v-model="filters.memberName" placeholder="输入成员名称" clearable />
        </el-form-item>
        <el-form-item label="开始日期" prop="startDate">
          <el-date-picker
            v-model="filters.startDate"
            type="date"
            value-format="YYYY-MM-DD"
            placeholder="选择开始日期"
            class="w-full"
          />
        </el-form-item>
        <el-form-item label="结束日期" prop="endDate">
          <el-date-picker
            v-model="filters.endDate"
            type="date"
            value-format="YYYY-MM-DD"
            placeholder="选择结束日期"
            class="w-full"
          />
        </el-form-item>
        <el-form-item class="flex items-end">
          <div class="flex w-full gap-3">
            <el-button type="primary" class="flex-1" :loading="loading" @click="applyFilters">
              筛选
            </el-button>
            <el-button class="flex-1" @click="resetFilters">重置</el-button>
          </div>
        </el-form-item>
      </el-form>
    </div>

    <DataStateWrapper :loading="loading" :error-message="errorMessage" @retry="loadReports">
      <div class="table-card">
        <el-table :data="records" border stripe empty-text="暂无记录">
          <el-table-column label="成员" min-width="180">
            <template #default="{ row }">
              <div class="font-medium text-slate-900">
                {{ row.authorName }} (#{{ row.authorId }})
              </div>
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
          <el-table-column prop="contentPreview" label="摘要" min-width="260" show-overflow-tooltip />
          <el-table-column label="操作" width="120" align="right">
            <template #default="{ row }">
              <el-button type="primary" text @click="openDetail(row.id)">查看</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </DataStateWrapper>

    <div class="flex flex-wrap items-center justify-between gap-3">
      <p class="text-sm text-slate-500">共 {{ total }} 条记录</p>
      <el-pagination
        background
        layout="prev, pager, next"
        :current-page="page"
        :page-size="size"
        :total="total"
        @current-change="handlePageChange"
      />
    </div>

    <el-dialog v-model="detailDialogVisible" width="640px" destroy-on-close class="slide-up">
      <template #header>
        <div>
          <h3 class="text-xl font-semibold text-slate-900">周报详情</h3>
          <p class="text-sm text-slate-500">
            {{ detail?.authorName || '成员' }} · 第 {{ detail?.weekCount }} 周 · {{ detail?.year }}
          </p>
        </div>
      </template>
      <div v-if="detailError" class="text-sm text-rose-600">{{ detailError }}</div>
      <el-skeleton v-else-if="detailLoading" :rows="4" animated />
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
import { fetchDepartmentReports, fetchReportDetail } from '@/api/report'
import type { DepartmentReport, ReportDetail } from '@/types/report'
import DataStateWrapper from '@/components/common/DataStateWrapper.vue'
import { feedback } from '@/composables/useFeedback'

const records = ref<DepartmentReport[]>([])
const total = ref(0)
const page = ref(1)
const size = ref(10)
const loading = ref(false)
const errorMessage = ref('')
const detail = ref<ReportDetail | null>(null)
const detailDialogVisible = ref(false)
const detailLoading = ref(false)
const detailError = ref('')
const formRef = ref<FormInstance | null>(null)

const filters = reactive({
  memberName: '',
  startDate: '',
  endDate: '',
})

const validateDateRange = (_rule: any, _value: string, callback: (error?: Error) => void) => {
  if (filters.startDate && filters.endDate) {
    const start = new Date(filters.startDate).getTime()
    const end = new Date(filters.endDate).getTime()
    if (start > end) {
      callback(new Error('开始日期不能晚于结束日期'))
      return
    }
  }
  callback()
}

const validateMemberName = (_rule: any, value: string, callback: (error?: Error) => void) => {
  if (!value) return callback()
  if (!value.trim()) {
    callback(new Error('成员名称不能为空白'))
    return
  }
  callback()
}

const rules: FormRules<typeof filters> = {
  memberName: [{ validator: validateMemberName, trigger: 'change' }],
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

const formatDate = (value: string) => {
  if (!value) {
    return '--'
  }
  return new Date(value).toLocaleString()
}

const loadReports = async () => {
  loading.value = true
  errorMessage.value = ''
  try {
    const params: Record<string, any> = {
      page: page.value - 1,
      size: size.value,
    }
    const memberName = filters.memberName?.trim()
    if (memberName) {
      params.memberName = memberName
    }
    if (filters.startDate) params.startDate = filters.startDate
    if (filters.endDate) params.endDate = filters.endDate
    const response = await fetchDepartmentReports(params)
    records.value = response.data.records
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
  filters.memberName = ''
  filters.startDate = ''
  filters.endDate = ''
  formRef.value?.resetFields()
  applyFilters()
}

const handlePageChange = async (val: number) => {
  if (!(await ensureValidFilters())) return
  page.value = val
  loadReports()
}

const openDetail = async (id: number) => {
  detail.value = null
  detailError.value = ''
  detailLoading.value = true
  detailDialogVisible.value = true
  try {
    const response = await fetchReportDetail(id)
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
