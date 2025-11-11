<template>
  <section class="page-section">
    <header class="flex flex-col gap-2 md:flex-row md:items-center md:justify-between">
      <div>
        <p class="text-sm uppercase tracking-[0.18em] text-slate-400">Statistics</p>
        <h2 class="text-3xl font-semibold text-slate-900">部门统计</h2>
        <p class="text-sm text-slate-500">
          第 {{ stats?.weekCount || '--' }} 周 · {{ stats?.year || '--' }}，掌握团队提交进度。
        </p>
      </div>
      <div class="flex flex-wrap gap-3">
        <el-date-picker
          v-model="weekDate"
          type="date"
          value-format="YYYY-MM-DD"
          placeholder="指定日期（可选）"
        />
        <el-button :loading="loading" @click="loadStats">查询</el-button>
      </div>
    </header>

    <DataStateWrapper :loading="loading" :error-message="errorMessage" @retry="loadStats">
      <div class="grid gap-4 md:grid-cols-2">
        <el-card shadow="hover">
          <template #header>
            <div class="flex items-center justify-between">
              <span class="text-slate-500 text-sm">已提交</span>
              <el-tag type="success">{{ stats?.submitted.length || 0 }} 人</el-tag>
            </div>
          </template>
          <el-statistic
            :value="stats?.submitted.length || 0"
            class="text-4xl font-semibold text-emerald-600"
          />
          <p class="mt-3 text-sm text-slate-500">完成提交的成员数量</p>
        </el-card>
        <el-card shadow="hover">
          <template #header>
            <div class="flex items-center justify-between">
              <span class="text-slate-500 text-sm">未提交</span>
              <el-tag type="danger">{{ stats?.pending.length || 0 }} 人</el-tag>
            </div>
          </template>
          <el-statistic
            :value="stats?.pending.length || 0"
            class="text-4xl font-semibold text-rose-600"
          />
          <p class="mt-3 text-sm text-slate-500">仍需催促的成员数量</p>
        </el-card>
      </div>

      <div class="grid gap-4 lg:grid-cols-2">
        <el-card shadow="never">
          <template #header>
            <div class="flex items-center justify-between">
              <span class="section-heading">已提交成员</span>
            </div>
          </template>
          <el-timeline v-if="stats && stats.submitted.length" class="max-h-[420px] overflow-y-auto">
            <el-timeline-item
              v-for="item in stats.submitted"
              :key="item.userId"
              :timestamp="formatDate(item.submittedAt)"
              type="success"
            >
              <p class="font-medium text-slate-900">
                {{ item.username }} (#{{ item.userId }}) · 第 {{ item.weekCount }} 周
              </p>
              <p class="text-sm text-slate-600">{{ item.summary }}</p>
            </el-timeline-item>
          </el-timeline>
          <el-empty v-else description="暂无数据" />
        </el-card>

        <el-card shadow="never">
          <template #header>
            <div class="flex items-center justify-between">
              <span class="section-heading">未提交成员</span>
            </div>
          </template>
          <div v-if="stats && stats.pending.length" class="space-y-3 max-h-[420px] overflow-y-auto">
            <el-card
              v-for="item in stats.pending"
              :key="item.userId"
              class="bg-rose-50/70 border border-rose-100"
              shadow="never"
            >
              <div class="flex items-center justify-between">
                <div>
                  <p class="font-medium text-slate-900">
                    {{ item.username }} (#{{ item.userId }}) · 第 {{ item.weekCount }} 周
                  </p>
                  <p class="text-xs text-slate-500">尚未提交，请线下跟进。</p>
                </div>
                <el-tag type="danger">待催促</el-tag>
              </div>
            </el-card>
          </div>
          <el-empty v-else description="全部完成 🎉" />
        </el-card>
      </div>
    </DataStateWrapper>
  </section>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { fetchDepartmentStats } from '@/api/report'
import type { DepartmentStats } from '@/types/report'
import DataStateWrapper from '@/components/common/DataStateWrapper.vue'
import { feedback } from '@/composables/useFeedback'

const stats = ref<DepartmentStats | null>(null)
const weekDate = ref('')
const loading = ref(false)
const errorMessage = ref('')

const formatDate = (value: string) => {
  if (!value) return '--'
  return new Date(value).toLocaleString()
}

const loadStats = async () => {
  loading.value = true
  errorMessage.value = ''
  try {
    const params = weekDate.value ? { weekDate: weekDate.value } : undefined
    const response = await fetchDepartmentStats(params)
    stats.value = response.data
  } catch (error) {
    const message = (error as Error).message || '加载失败'
    errorMessage.value = message
    feedback.error(message)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadStats()
})
</script>
