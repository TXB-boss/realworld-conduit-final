import apiClient from './index'

export interface UserInfo {
  id: number
  username: string
  email: string
  password: string
  token: string
  articleCount: number
}

export interface BatchCreateRequest {
  userCount?: number
  articlesPerUser?: number
  tagsPerArticle?: number
}

export interface BatchCreateResponse {
  createdUsers: number
  createdArticles: number
  users: UserInfo[]
}

export interface UserListResponse {
  users: UserInfo[]
  total: number
}

export const batchCreate = async (data: BatchCreateRequest): Promise<BatchCreateResponse> => {
  return await apiClient.post('/admin/batch-create', data)
}

export const getAllUsers = async (): Promise<UserListResponse> => {
  return await apiClient.get('/admin/users')
}

export const deleteUser = async (userId: number): Promise<void> => {
  return await apiClient.delete(`/admin/users/${userId}`)
}

export const loginAsUser = async (userId: number): Promise<UserInfo> => {
  return await apiClient.post(`/admin/users/${userId}/login`)
}
