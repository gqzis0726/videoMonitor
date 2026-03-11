import axios from 'axios'

export type VideoStatus = 'UPLOADED' | 'ANALYZING' | 'ANALYZED' | 'FAILED'

export type VideoDto = {
  id: string
  originalFilename: string
  contentType: string
  sizeBytes: number
  createdAt: string
  status: VideoStatus
  errorMessage?: string | null
}

export type VideoAnalysisDto = {
  videoId: string
  analyzedAt: string
  algorithm: string
  resultJson: string
}

export const api = axios.create({
  baseURL: '',
  withCredentials: true,
})

export async function uploadVideo(file: File): Promise<VideoDto> {
  const fd = new FormData()
  fd.append('file', file)
  const { data } = await api.post<VideoDto>('/api/videos', fd, {
    headers: { 'Content-Type': 'multipart/form-data' },
  })
  return data
}

export async function listVideos(): Promise<VideoDto[]> {
  const { data } = await api.get<VideoDto[]>('/api/videos')
  return data
}

export async function getVideo(id: string): Promise<VideoDto> {
  const { data } = await api.get<VideoDto>(`/api/videos/${id}`)
  return data
}

export async function analyzeVideo(id: string): Promise<void> {
  await api.post(`/api/videos/${id}/analyze`)
}

export async function getAnalysis(id: string): Promise<VideoAnalysisDto> {
  const { data } = await api.get<VideoAnalysisDto>(`/api/videos/${id}/analysis`)
  return data
}

export function videoFileUrl(id: string): string {
  return `/api/videos/${id}/file`
}

