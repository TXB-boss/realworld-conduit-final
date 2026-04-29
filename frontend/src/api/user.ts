import apiClient from './index'
import type {
  UserResponse,
  LoginUserRequest,
  NewUserRequest,
  UpdateUserRequest
} from './types'

export const login = async (data: LoginUserRequest): Promise<UserResponse> => {
  return await apiClient.post('/users/login', data)
}

export const register = async (data: NewUserRequest): Promise<UserResponse> => {
  return await apiClient.post('/users', data)
}

export const getCurrentUser = async (): Promise<UserResponse> => {
  return await apiClient.get('/user')
}

export const updateUser = async (data: UpdateUserRequest): Promise<UserResponse> => {
  return await apiClient.put('/user', data)
}
