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
