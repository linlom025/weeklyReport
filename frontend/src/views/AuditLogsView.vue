<template>
  <section class="page-section">
    <header class="flex flex-col gap-2 md:flex-row md:items-center md:justify-between">
      <div>
        <p class="text-sm uppercase tracking-[0.18em] text-slate-400">Audit</p>
        <h2 class="text-3xl font-semibold text-slate-900">审计日志</h2>
        <p class="text-sm text-slate-500">记录所有关键操作，支持多条件筛选。</p>
      </div>
    </header>

    <div class="card-panel fade-card">
      <el-form
        ref="formRef"
        :model="filters"
        :rules="rules"
        label-position="top"
        class="grid gap-4 md:grid-cols-5"
        @submit.prevent
      >
        <el-form-item label="操作者账号">
          <el-input v-model="filters.actorAccount" placeholder="模糊匹配" clearable />
        </el-form-item>
        <el-form-item label="动作">
          <el-input v-model="filters.action" placeholder="如 LOGIN" clearable />
        </el-form-item>
        <el-form-item label="开始日期" prop="startDate">
          <el-date-picker
            v-model="filters.startDate"
            type="date"
            value-format="YYYY-MM-DD"
            placeholder="选择日期"
            class="w-full"
          />
        </el-form-item>
        <el-form-item label="结束日期" prop="endDate">
          <el-date-picker
            v-model="filters.endDate"
            type="date"
            value-format="YYYY-MM-DD"
            placeholder="选择日期"
            class="w-full"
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
            <el-button @click="resetFilters">重置</el-button>
          </div>
        </el-form-item>
      </el-form>
    </div>

    <DataStateWrapper :loading="loading" :error-message="errorMessage" @retry="loadLogs">
      <div class="table-card overflow-x-auto">
        <el-table :data="logs" border stripe empty-text="暂无日志">
          <el-table-column label="时间" min-width="200">
            <template #default="{ row }">
              <div class="font-medium text-slate-900">{{ formatDate(row.createdAt) }}</div>
              <p class="text-xs text-slate-400">{{ relativeTime(row.createdAt) }}</p>
            </template>
          </el-table-column>
          <el-table-column prop="actorAccount" label="操作者" min-width="160" />
          <el-table-column label="角色" width="120">
            <template #default="{ row }">
              <el-tag type="info">{{ row.actorRole }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="动作" width="140">
            <template #default="{ row }">
              <el-tag type="primary">{{ row.action }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="target" label="目标" min-width="160" show-overflow-tooltip />
          <el-table-column prop="detail" label="详情" min-width="200" show-overflow-tooltip />
        </el-table>
      </div>
    </DataStateWrapper>

    <div class="flex flex-wrap items-center justify-between gap-3">
      <p class="text-sm text-slate-500">共 {{ total }} 条日志</p>
      <el-pagination
        background
        layout="prev, pager, next"
        :current-page="page"
        :page-size="size"
        :total="total"
        @current-change="handlePageChange"
      />
    </div>
  </section>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import type { FormInstance, FormRules } from 'element-plus'
import DataStateWrapper from '@/components/common/DataStateWrapper.vue'
import { fetchAuditLogs } from '@/api/admin'
import type { AuditLog } from '@/types/admin'
import { feedback } from '@/composables/useFeedback'

const logs = ref<AuditLog[]>([])
const total = ref(0)
const page = ref(1)
const size = ref(10)
const loading = ref(false)
const errorMessage = ref('')
const formRef = ref<FormInstance | null>(null)

const filters = reactive({
  actorAccount: '',
  action: '',
  startDate: '',
  endDate: '',
})

const validateDateRange = (_rule: any, _value: string, callback: (error?: Error) => void) => {
  if (filters.startDate && filters.endDate) {
    if (new Date(filters.startDate).getTime() > new Date(filters.endDate).getTime()) {
      callback(new Error('开始日期不能晚于结束日期'))
      return
    }
  }
  callback()
}

const rules: FormRules<typeof filters> = {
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

const loadLogs = async () => {
  loading.value = true
  errorMessage.value = ''
  try {
    const response = await fetchAuditLogs({
      page: page.value - 1,
      size: size.value,
      actorAccount: filters.actorAccount || undefined,
      action: filters.action || undefined,
      startDate: filters.startDate || undefined,
      endDate: filters.endDate || undefined,
    })
    logs.value = response.data.records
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
  loadLogs()
}

const resetFilters = () => {
  filters.actorAccount = ''
  filters.action = ''
  filters.startDate = ''
  filters.endDate = ''
  formRef.value?.resetFields()
  applyFilters()
}

const handlePageChange = async (val: number) => {
  if (!(await ensureValidFilters())) return
  page.value = val
  loadLogs()
}

const handleSizeChange = async (val: number) => {
  if (!(await ensureValidFilters())) return
  size.value = val
  page.value = 1
  loadLogs()
}

const formatDate = (value: string) => new Date(value).toLocaleString()

const relativeTime = (value: string) => {
  const diff = Date.now() - new Date(value).getTime()
  if (diff < 60 * 1000) return '刚刚'
  if (diff < 60 * 60 * 1000) return `${Math.floor(diff / (60 * 1000))} 分钟前`
  if (diff < 24 * 60 * 60 * 1000) return `${Math.floor(diff / (60 * 60 * 1000))} 小时前`
  return `${Math.floor(diff / (24 * 60 * 60 * 1000))} 天前`
}

onMounted(() => {
  loadLogs()
})
</script>
