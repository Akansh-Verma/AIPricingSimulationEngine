import { api } from '../../lib/api'
import type { FileMetadata } from '../../types'

export async function uploadFile(file: File, fileType: string, month?: number, year?: number, uploadedBy?: string) {
  const formData = new FormData()
  formData.append('file', file)
  formData.append('fileType', fileType)
  if (month) formData.append('month', month.toString())
  if (year) formData.append('year', year.toString())
  if (uploadedBy) formData.append('uploadedBy', uploadedBy)

  const { data } = await api.post<FileMetadata>('/api/v1/files/upload', formData, {
    headers: { 'Content-Type': 'multipart/form-data' },
  })
  return data
}

export async function deleteFile(id: string) {
  await api.delete(`/api/v1/files/${id}`)
}
