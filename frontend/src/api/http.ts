import { useAuthStore } from '../stores/auth'

export class HttpError extends Error {
  status: number
  code: string

  constructor(status: number, code: string, message: string) {
    super(message)
    this.status = status
    this.code = code
  }
}

export async function api<T>(path: string, init: RequestInit = {}, retry = true): Promise<T> {
  const auth = useAuthStore()
  const headers = new Headers(init.headers)
  if (auth.token && !headers.has('Authorization') && !(init.body instanceof FormData)) {
    headers.set('Authorization', `Bearer ${auth.token}`)
  } else if (auth.token && !headers.has('Authorization')) {
    headers.set('Authorization', `Bearer ${auth.token}`)
  }
  if (init.body && !(init.body instanceof FormData) && !headers.has('Content-Type')) {
    headers.set('Content-Type', 'application/json')
  }
  const response = await fetch(path, { ...init, headers, credentials: 'include' })
  if (response.status === 401 && retry && auth.token) {
    auth.clear()
    return api<T>(path, init, false)
  }
  if (!response.ok) {
    let message = '请求失败'
    let code = 'ERROR'
    try {
      const body = await response.json()
      message = body.msg || body.message || message
      code = body.code == null ? code : String(body.code)
    } catch {
      message = response.status === 502 || response.status === 504 ? '暂时无法连接服务器' : (response.statusText || message)
    }
    throw new HttpError(response.status, code, message)
  }
  if (response.status === 204) {
    return undefined as T
  }
  const text = await response.text()
  if (!text) {
    return undefined as T
  }
  const body = JSON.parse(text)
  if (body && typeof body === 'object' && 'data' in body && 'msg' in body && 'code' in body) {
    return (body.data ?? undefined) as T
  }
  return body as T
}
