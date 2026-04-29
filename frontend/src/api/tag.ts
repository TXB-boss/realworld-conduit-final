import apiClient from './index'
import type { TagsResponse } from './types'

export const getTags = async (): Promise<TagsResponse> => {
  return await apiClient.get('/tags')
}
