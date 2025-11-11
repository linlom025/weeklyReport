import http from '@/api/http'
import type { ApiResult, PageResult } from '@/types/common'
import type {
  AdminReportDetail,
  AdminReportItem,
  DepartmentQuery,
  DepartmentReport,
  DepartmentStats,
  HistoryQuery,
  ReportDetail,
  ReportForm,
  ReportSummary,
} from '@/types/report'

export async function fetchCurrentReport() {
  const { data } = await http.get<ApiResult<ReportDetail>>('/api/reports/current')
  return data
}

export async function fetchLastReport() {
  const { data } = await http.get<ApiResult<ReportDetail>>('/api/reports/last')
  return data
}

export async function submitReport(payload: ReportForm) {
  const { data } = await http.post<ApiResult<ReportDetail>>('/api/reports', payload)
  return data
}

export async function fetchHistory(params: HistoryQuery) {
  const { data } = await http.get<ApiResult<PageResult<ReportSummary>>>(
    '/api/reports/history',
    { params },
  )
  return data
}

export async function fetchDepartmentReports(params: DepartmentQuery) {
  const { data } = await http.get<ApiResult<PageResult<DepartmentReport>>>(
    '/api/reports/department',
    { params },
  )
  return data
}

export async function fetchDepartmentStats(params?: { weekDate?: string }) {
  const { data } = await http.get<ApiResult<DepartmentStats>>('/api/reports/statistics', {
    params,
  })
  return data
}

export async function fetchAdminReports(params: {
  page?: number
  size?: number
  memberId?: number
  startDate?: string
  endDate?: string
  keyword?: string
}) {
  const { data } = await http.get<ApiResult<PageResult<AdminReportItem>>>('/api/admin/reports', {
    params,
  })
  return data
}

export async function fetchAdminReportDetail(reportId: number) {
  const { data } = await http.get<ApiResult<AdminReportDetail>>(`/api/admin/reports/${reportId}`)
  return data
}

export async function fetchReportDetail(reportId: number) {
  const { data } = await http.get<ApiResult<ReportDetail>>(`/api/reports/${reportId}`)
  return data
}
