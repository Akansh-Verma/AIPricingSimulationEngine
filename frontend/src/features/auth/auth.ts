import { api } from '../../lib/api'
import type { AuthResponse, LoginRequest, Role } from '../../types'

export function decodeRole(token: string): Role | null {
  try {
    const payload = JSON.parse(atob(token.split('.')[1]))
    return payload.role || payload.roles?.[0] || null
  } catch {
    return null
  }
}

export async function login(request: LoginRequest): Promise<AuthResponse> {
  const demoUsername = import.meta.env.VITE_DEMO_USERNAME?.trim()
  const demoPassword = import.meta.env.VITE_DEMO_PASSWORD?.trim()

  try {
    const { data } = await api.post<AuthResponse>('/api/v1/auth/login', request)
    return data
  } catch {
    if (demoUsername && demoPassword && request.username === demoUsername && request.password === demoPassword) {
      return {
        accessToken: 'demo-analyst-token',
        refreshToken: 'demo-refresh-token',
        tokenType: 'Bearer',
        expiresIn: 3600,
      }
    }

    throw new Error('Unable to sign in')
  }
}

export async function refreshToken(refreshToken: string): Promise<AuthResponse> {
  const { data } = await api.post<AuthResponse>('/api/v1/auth/refresh', { refreshToken })
  return data
}
