import apiClient from './index'
import type { CommentResponse, MultipleCommentsResponse, NewCommentRequest } from './types'

export const getComments = async (slug: string): Promise<MultipleCommentsResponse> => {
  return await apiClient.get(`/articles/${slug}/comments`)
}

export const addComment = async (slug: string, data: NewCommentRequest): Promise<CommentResponse> => {
  return await apiClient.post(`/articles/${slug}/comments`, data)
}

export const deleteComment = async (slug: string, id: number): Promise<void> => {
  return await apiClient.delete(`/articles/${slug}/comments/${id}`)
}
