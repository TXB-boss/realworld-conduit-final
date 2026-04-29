import apiClient from './index'
import type { ArticleResponse } from './types'

export const favoriteArticle = async (slug: string): Promise<ArticleResponse> => {
  return await apiClient.post(`/articles/${slug}/favorite`)
}

export const unfavoriteArticle = async (slug: string): Promise<ArticleResponse> => {
  return await apiClient.delete(`/articles/${slug}/favorite`)
}
