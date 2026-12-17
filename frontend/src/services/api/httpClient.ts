import { ApiError, type BasicCredentials, type HttpRequestOptions } from '@/types/api'

export type FetchLike = (input: RequestInfo | URL, init?: RequestInit) => Promise<Response>

interface HttpClientOptions {
  baseUrl: string
  fetchImpl?: FetchLike
}

export class HttpClient {
  private credentials: BasicCredentials | null = null
  private readonly baseUrl: string
  private readonly fetchImpl: FetchLike

  constructor(options: HttpClientOptions) {
    this.baseUrl = options.baseUrl.replace(/\/$/, '')
    this.fetchImpl = options.fetchImpl ?? fetch
  }

  setCredentials(credentials: BasicCredentials | null): void {
    this.credentials = credentials
  }

  async request<T>(path: string, options: HttpRequestOptions = {}): Promise<T> {
    const method = options.method ?? 'GET'
    const headers = new Headers({ Accept: 'application/json' })
    const isMutation = method !== 'GET'

    if (isMutation) {
      headers.set('Content-Type', 'application/json')
      headers.set('X-Requested-With', 'REST-Client')
    }

    const credentials = options.credentials ?? this.credentials
    if (credentials) {
      headers.set('Authorization', `Basic ${encodeBasicCredentials(credentials)}`)
    }

    const response = await this.fetchImpl(`${this.baseUrl}${path}`, {
      method,
      headers,
      body: options.body === undefined ? undefined : JSON.stringify(options.body),
    })

    const payload = await readPayload(response)
    if (!response.ok) {
      const message = getErrorMessage(payload) ?? (response.statusText || `Request failed with status ${response.status}`)
      throw new ApiError(response.status, message, payload)
    }

    return payload as T
  }
}

function encodeBasicCredentials(credentials: BasicCredentials): string {
  const value = `${credentials.username}:${credentials.password}`
  return btoa(value)
}

async function readPayload(response: Response): Promise<unknown> {
  if (response.status === 204) {
    return undefined
  }

  const contentType = response.headers.get('content-type') ?? ''
  if (contentType.includes('application/json')) {
    return response.json()
  }

  const text = await response.text()
  return text || undefined
}

function getErrorMessage(payload: unknown): string | undefined {
  if (typeof payload === 'object' && payload !== null && 'message' in payload) {
    const message = payload.message
    return typeof message === 'string' ? message : undefined
  }
  return typeof payload === 'string' ? payload : undefined
}
