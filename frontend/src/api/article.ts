import apiClient from './index'
import type {
  ArticleResponse,
  MultipleArticlesResponse,
  NewArticleRequest,
  UpdateArticleRequest,
  CommentResponse,
  MultipleCommentsResponse,
  NewCommentRequest
} from './types'

export const getArticles = async (params?: {
  tags?: string[]
  author?: string
  favorited?: string
  offset?: number
  limit?: number
}): Promise<MultipleArticlesResponse> => {
  return await apiClient.get('/articles', { params })
}

export const getFeed = async (params?: {
  offset?: number
  limit?: number
}): Promise<MultipleArticlesResponse> => {
  return await apiClient.get('/articles/feed', { params })
}

export const getArticle = async (slug: string): Promise<ArticleResponse> => {
  return await apiClient.get(`/articles/${slug}`)
}

export const createArticle = async (data: NewArticleRequest): Promise<ArticleResponse> => {
  return await apiClient.post('/articles', data)
}

export const updateArticle = async (slug: string, data: UpdateArticleRequest): Promise<ArticleResponse> => {
  return await apiClient.put(`/articles/${slug}`, data)
}

export const deleteArticle = async (slug: string): Promise<void> => {
  return await apiClient.delete(`/articles/${slug}`)
}

export const favoriteArticle = async (slug: string): Promise<ArticleResponse> => {
  return await apiClient.post(`/articles/${slug}/favorite`)
}

export const unfavoriteArticle = async (slug: string): Promise<ArticleResponse> => {
  return await apiClient.delete(`/articles/${slug}/favorite`)
}

export const getComments = async (slug: string): Promise<MultipleCommentsResponse> => {
  return await apiClient.get(`/articles/${slug}/comments`)
}

export const addComment = async (slug: string, data: NewCommentRequest): Promise<CommentResponse> => {
  return await apiClient.post(`/articles/${slug}/comments`, data)
}

export const deleteComment = async (slug: string, id: number): Promise<void> => {
  return await apiClient.delete(`/articles/${slug}/comments/${id}`)
}
