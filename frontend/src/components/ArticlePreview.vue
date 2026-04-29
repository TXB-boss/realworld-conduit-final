<template>
  <div class="article-preview">
    <div class="article-meta">
      <router-link :to="`/profile/${article.author.username}`">
        <img :src="article.author.image || defaultAvatar" />
      </router-link>
      <div class="info">
        <router-link class="author" :to="`/profile/${article.author.username}`">
          {{ article.author.username }}
        </router-link>
        <span class="date">{{ formatDate(article.createdAt) }}</span>
      </div>
      <button
        class="btn btn-sm pull-xs-right"
        :class="article.favorited ? 'btn-primary' : 'btn-outline-primary'"
        @click="toggleFavorite"
        :disabled="!isLoggedIn"
      >
        <i class="ion-heart"></i> {{ article.favoritesCount }}
      </button>
    </div>
    <router-link :to="`/article/${article.slug}`" class="preview-link">
      <h1>{{ article.title }}</h1>
      <p>{{ article.description }}</p>
      <span>Read more...</span>
      <ul class="tag-list">
        <li
          class="tag-default tag-pill tag-outline"
          v-for="tag in article.tagList"
          :key="tag"
        >
          {{ tag }}
        </li>
      </ul>
    </router-link>
  </div>
</template>

<script setup lang="ts">
import { inject } from 'vue'
import type { Article } from '@/api/types'

const props = defineProps<{
  article: Article
}>()

const emit = defineEmits<{
  favorite: [slug: string]
  unfavorite: [slug: string]
}>()

const userState = inject<{
  isLoggedIn: boolean
}>('userState')!

const isLoggedIn = userState.isLoggedIn
const defaultAvatar = 'https://static.productionready.io/images/smiley-cyrus.jpg'

const formatDate = (dateString: string) => {
  const date = new Date(dateString)
  return date.toLocaleDateString('en-US', {
    year: 'numeric',
    month: 'long',
    day: 'numeric'
  })
}

const toggleFavorite = () => {
  if (props.article.favorited) {
    emit('unfavorite', props.article.slug)
  } else {
    emit('favorite', props.article.slug)
  }
}
</script>
