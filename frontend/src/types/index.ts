export type Role = 'ADMIN' | 'ANALYST'

export interface AuthResponse {
  accessToken: string
  refreshToken: string
  tokenType: string
  expiresIn: number
}

export interface LoginRequest {
  username: string
  password: string
}

export interface FileMetadata {
  id: string
  fileName: string
  type: string
  month?: number
  year?: number
  rowCount?: number
  status: string
  uploadedAt: string
  uploadedBy?: string
  errorMessage?: string
  validationSummary?: {
    errors?: string[]
    rowCount?: number
    status?: string
  }
}

export interface PageResponse<T> {
  content: T[]
  totalElements: number
  totalPages: number
  number: number
  size: number
}

export interface DeltaSummary {
  newRowCount: number
  changedRowCount: number
  removedRowCount: number
}

export interface PricingDelta {
  segmentId: string
  changeType: string
  field: string
  oldValue: string
  newValue: string
  percentChange?: number
  absoluteChange?: number
}

export interface ScenarioDelta {
  id: string
  baselineFileId: string
  currentFileId: string
  deltaSummary?: DeltaSummary
  topDeltaSegments?: PricingDelta[]
  deltas?: PricingDelta[]
  createdAt: string
  createdBy?: string
}

export interface HealthResponse {
  status: string
  database: string
  version: string
  environment: string
}
