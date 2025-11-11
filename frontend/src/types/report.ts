export interface ReportDetail {
  id: number | null
  content: string
  lastContent: string
  weekCount: number
  year: number
  submitted: boolean
  createdAt?: string
  updatedAt?: string
  authorName?: string
}

export interface ReportForm {
  content: string
  lastContent: string
  overwrite?: boolean
}

export interface ReportSummary {
  id: number
  weekCount: number
  year: number
  submittedAt: string
  contentPreview: string
}

export interface HistoryQuery {
  page?: number
  size?: number
  startDate?: string
  endDate?: string
}

export interface DepartmentReport {
  id: number
  authorId: number
  authorName: string
  weekCount: number
  year: number
  submittedAt: string
  contentPreview: string
}

export interface DepartmentQuery {
  memberName?: string
  startDate?: string
  endDate?: string
  page?: number
  size?: number
}

export interface DepartmentStats {
  weekCount: number
  year: number
  submitted: Array<{
    userId: number
    username: string
    weekCount: number
    year: number
    submittedAt: string
    summary: string
  }>
  pending: Array<{
    userId: number
    username: string
    weekCount: number
    year: number
  }>
}

export interface AdminReportItem {
  id: number
  authorId: number
  authorName: string
  weekCount: number
  year: number
  submittedAt: string
  summary: string
}

export interface AdminReportDetail {
  id: number
  authorId: number
  authorName: string
  weekCount: number
  year: number
  submittedAt: string
  content: string
  lastContent: string
}
