export interface User {
  email: string
  token: string
  username: string
  bio: string | null
  image: string | null
}

export interface UserResponse {
  user: User
}

export interface LoginUser {
  email: string
  password: string
}

export interface LoginUserRequest {
  user: LoginUser
}

export interface NewUser {
  username: string
  email: string
  password: string
}

export interface NewUserRequest {
  user: NewUser
}

export interface UpdateUser {
  email?: string
  password?: string
  username?: string
  bio?: string | null
  image?: string | null
}

export interface UpdateUserRequest {
  user: UpdateUser
}

export interface GenericErrorModel {
  errors: {
    [key: string]: string[]
  }
}

export interface Profile {
  username: string
  bio: string | null
  image: string | null
  following: boolean
}

export interface ProfileResponse {
  profile: Profile
}

export interface Article {
  slug: string
  title: string
  description: string
  body: string
  tagList: string[]
  createdAt: string
  updatedAt: string
  favorited: boolean
  favoritesCount: number
  author: Profile
}

export interface ArticleResponse {
  article: Article
}

export interface MultipleArticlesResponse {
  articles: Article[]
  articlesCount: number
}

export interface NewArticle {
  title: string
  description: string
  body: string
  tagList?: string[]
}

export interface NewArticleRequest {
  article: NewArticle
}

export interface UpdateArticle {
  title?: string
  description?: string
  body?: string
  tagList?: string[]
}

export interface UpdateArticleRequest {
  article: UpdateArticle
}

export interface Comment {
  id: number
  createdAt: string
  updatedAt: string
  body: string
  author: Profile
}

export interface CommentResponse {
  comment: Comment
}

export interface MultipleCommentsResponse {
  comments: Comment[]
}

export interface NewComment {
  body: string
}

export interface NewCommentRequest {
  comment: NewComment
}

export interface TagsResponse {
  tags: string[]
}
