<template>
  <div class="article-page">
    <div class="banner">
      <div class="container">
        <h1>{{ article?.title }}</h1>

        <div class="article-meta">
          <router-link :to="`/profile/${article?.author.username}`">
            <img :src="article?.author.image || defaultAvatar" />
          </router-link>
          <div class="info">
            <router-link class="author" :to="`/profile/${article?.author.username}`">
              {{ article?.author.username }}
            </router-link>
            <span class="date">{{ formatDate(article?.createdAt || '') }}</span>
          </div>
          <template v-if="canModify">
            <router-link
              class="btn btn-sm btn-outline-secondary"
              :to="`/editor/${article?.slug}`"
            >
              <i class="ion-edit"></i> Edit Article
            </router-link>
            &nbsp;
            <button class="btn btn-sm btn-outline-danger" @click="handleDelete">
              <i class="ion-trash-a"></i> Delete Article
            </button>
          </template>
          <template v-else>
            <button
              class="btn btn-sm"
              :class="article?.favorited ? 'btn-primary' : 'btn-outline-primary'"
              @click="toggleFavorite"
              :disabled="!isLoggedIn"
            >
              <i class="ion-heart"></i>
              {{ article?.favorited ? ' Unfavorite Article' : ' Favorite Article' }}
              <span class="counter">({{ article?.favoritesCount }})</span>
            </button>
          </template>
        </div>
      </div>
    </div>

    <div class="container page">
      <div class="row article-content">
        <div class="col-md-12">
          <div v-if="article" v-html="article.body"></div>
          <ul class="tag-list" v-if="article">
            <li
              class="tag-default tag-pill tag-outline"
              v-for="tag in article.tagList"
              :key="tag"
            >
              {{ tag }}
            </li>
          </ul>
        </div>
      </div>

      <hr />

      <div class="article-actions">
        <div class="article-meta">
          <router-link :to="`/profile/${article?.author.username}`">
            <img :src="article?.author.image || defaultAvatar" />
          </router-link>
          <div class="info">
            <router-link class="author" :to="`/profile/${article?.author.username}`">
              {{ article?.author.username }}
            </router-link>
            <span class="date">{{ formatDate(article?.createdAt || '') }}</span>
          </div>
          <template v-if="canModify">
            <router-link
              class="btn btn-sm btn-outline-secondary"
              :to="`/editor/${article?.slug}`"
            >
              <i class="ion-edit"></i> Edit Article
            </router-link>
            &nbsp;
            <button class="btn btn-sm btn-outline-danger" @click="handleDelete">
              <i class="ion-trash-a"></i> Delete Article
            </button>
          </template>
          <template v-else>
            <button
              class="btn btn-sm"
              :class="article?.favorited ? 'btn-primary' : 'btn-outline-primary'"
              @click="toggleFavorite"
              :disabled="!isLoggedIn"
            >
              <i class="ion-heart"></i>
              {{ article?.favorited ? ' Unfavorite Article' : ' Favorite Article' }}
              <span class="counter">({{ article?.favoritesCount }})</span>
            </button>
          </template>
        </div>
      </div>

      <div class="row">
        <div class="col-xs-12 col-md-8 offset-md-2">
          <form class="card comment-form" v-if="isLoggedIn" @submit.prevent="addComment">
            <div class="card-block">
              <textarea
                class="form-control"
                placeholder="Write a comment..."
                v-model="commentBody"
                rows="3"
              ></textarea>
            </div>
            <div class="card-footer">
              <img
                :src="currentUser?.image || defaultAvatar"
                class="comment-author-img"
              />
              <button class="btn btn-sm btn-primary" type="submit">
                Post Comment
              </button>
            </div>
          </form>

          <div v-if="comments.length > 0">
            <div class="card" v-for="comment in comments" :key="comment.id">
              <div class="card-block">
                <p class="card-text">{{ comment.body }}</p>
              </div>
              <div class="card-footer">
                <router-link
                  :to="`/profile/${comment.author.username}`"
                  class="comment-author"
                >
                  <img
                    :src="comment.author.image || defaultAvatar"
                    class="comment-author-img"
                  />
                </router-link>
                &nbsp;
                <router-link
                  :to="`/profile/${comment.author.username}`"
                  class="comment-author"
                >
                  {{ comment.author.username }}
                </router-link>
                <span class="date-posted">{{ formatDate(comment.createdAt) }}</span>
                <span class="mod-options" v-if="isCurrentUserAuthor(comment)">
                  <i class="ion-trash-a" @click="deleteComment(comment.id)"></i>
                </span>
              </div>
            </div>
          </div>

          <div v-else-if="!isLoggedIn">
            <p>
              <router-link to="/login">Sign in</router-link> or
              <router-link to="/register">sign up</router-link> to add comments on this article.
            </p>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, inject, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import {
  getArticle,
  deleteArticle,
  favoriteArticle,
  unfavoriteArticle,
  getComments,
  addComment as addCommentApi,
  deleteComment as deleteCommentApi
} from '@/api/article'
import type { Article, Comment, User } from '@/api/types'

const router = useRouter()
const route = useRoute()

const article = ref<Article | null>(null)
const comments = ref<Comment[]>([])
const commentBody = ref('')

const userState = inject<{
  isLoggedIn: boolean
  currentUser: User | null
}>('userState')!

const isLoggedIn = userState.isLoggedIn
const currentUser = computed(() => userState.currentUser)

const defaultAvatar = 'https://static.productionready.io/images/smiley-cyrus.jpg'

const canModify = computed(() => {
  return isLoggedIn && article.value?.author.username === currentUser.value?.username
})

const formatDate = (dateString: string) => {
  const date = new Date(dateString)
  return date.toLocaleDateString('en-US', {
    year: 'numeric',
    month: 'long',
    day: 'numeric'
  })
}

const isCurrentUserAuthor = (comment: Comment) => {
  return isLoggedIn && comment.author.username === currentUser.value?.username
}

const loadArticle = async () => {
  try {
    const slug = route.params.slug as string
    const response = await getArticle(slug)
    article.value = response.article
  } catch (error) {
    console.error('Error loading article:', error)
    router.push('/')
  }
}

const loadComments = async () => {
  try {
    const slug = route.params.slug as string
    const response = await getComments(slug)
    comments.value = response.comments
  } catch (error) {
    console.error('Error loading comments:', error)
  }
}

const handleDelete = async () => {
  if (!article.value) return
  if (!confirm('Are you sure you want to delete this article?')) return

  try {
    await deleteArticle(article.value.slug)
    router.push('/')
  } catch (error) {
    console.error('Error deleting article:', error)
  }
}

const toggleFavorite = async () => {
  if (!article.value || !isLoggedIn) return

  try {
    let response
    if (article.value.favorited) {
      response = await unfavoriteArticle(article.value.slug)
    } else {
      response = await favoriteArticle(article.value.slug)
    }
    article.value = response.article
  } catch (error) {
    console.error('Error toggling favorite:', error)
  }
}

const addComment = async () => {
  if (!article.value || !commentBody.value.trim()) return

  try {
    const response = await addCommentApi(article.value.slug, {
      comment: { body: commentBody.value }
    })
    comments.value.push(response.comment)
    commentBody.value = ''
  } catch (error) {
    console.error('Error adding comment:', error)
  }
}

const deleteComment = async (commentId: number) => {
  if (!article.value) return

  try {
    await deleteCommentApi(article.value.slug, commentId)
    comments.value = comments.value.filter(c => c.id !== commentId)
  } catch (error) {
    console.error('Error deleting comment:', error)
  }
}

onMounted(() => {
  loadArticle()
  loadComments()
})
</script>
