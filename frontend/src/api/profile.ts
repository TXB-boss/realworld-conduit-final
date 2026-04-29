import apiClient from './index'
import type { ProfileResponse } from './types'

export const getProfile = async (username: string): Promise<ProfileResponse> => {
  return await apiClient.get(`/profiles/${username}`)
}

export const followUser = async (username: string): Promise<ProfileResponse> => {
  return await apiClient.post(`/profiles/${username}/follow`)
}

export const unfollowUser = async (username: string): Promise<ProfileResponse> => {
  return await apiClient.delete(`/profiles/${username}/follow`)
}
