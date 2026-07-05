import { api } from '../../lib/api'
import type { FileMetadata, HealthResponse, PageResponse, ScenarioDelta } from '../../types'

export async function getFiles(page = 0, size = 6): Promise<PageResponse<FileMetadata>> {
  const { data } = await api.get<PageResponse<FileMetadata>>(`/api/v1/files?page=${page}&size=${size}`)
  return data
}

export async function getHealth(): Promise<HealthResponse> {
  const { data } = await api.get<HealthResponse>('/actuator/health')
  return { ...data, database: 'PostgreSQL', version: 'v1.0.0', environment: 'Production' }
}

export async function createComparison(baselineFileId: string, currentFileId: string): Promise<ScenarioDelta> {
  const { data } = await api.post<ScenarioDelta>('/api/v1/scenarios/compare', {
    baselineFileId,
    currentFileId,
  })
  return data
}

export async function getScenario(id: string): Promise<ScenarioDelta> {
  const { data } = await api.get<ScenarioDelta>(`/api/v1/scenarios/${id}`)
  return data
}

export async function getScenarioDeltas(id: string) {
  const { data } = await api.get(`/api/v1/scenarios/${id}/delta`)
  return data
}
