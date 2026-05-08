<template>
  <div class="profile-page">
    <div class="user-info">
      <div class="container">
        <div class="row">
          <div class="col-xs-12 col-md-10 offset-md-1">
            <img :src="getUserAvatar(profile?.image)" class="user-img" />
            <h4>{{ profile?.username }}</h4>
            <p>{{ profile?.bio }}</p>
            <template v-if="canModify">
              <router-link class="btn btn-sm btn-outline-secondary action-btn" to="/settings">
                <i class="ion-gear-a"></i> Edit Profile Settings
              </router-link>
            </template>
            <template v-else>
              <button
                class="btn btn-sm action-btn"
                :class="profile?.following ? 'btn-secondary' : 'btn-outline-secondary'"
                @click="toggleFollow"
                :disabled="!isLoggedIn"
              >
                <i class="ion-plus-round"></i>
                {{ profile?.following ? ' Unfollow' : ' Follow' }} {{ profile?.username }}
              </button>
            </template>
          </div>
        </div>
      </div>
    </div>

    <div class="container">
      <div class="row">
        <div class="col-xs-12 col-md-10 offset-md-1">
          <div class="articles-toggle">
            <ul class="nav nav-pills outline-active">
              <li class="nav-item">
                <a
                  class="nav-link"
                  :class="{ active: feedType === 'my' }"
                  href="#"
                  @click.prevent="setFeedType('my')"
                >
                  My Articles
                </a>
              </li>
              <li class="nav-item">
                <a
                  class="nav-link"
                  :class="{ active: feedType === 'favorited' }"
                  href="#"
                  @click.prevent="setFeedType('favorited')"
                >
                  Favorited Articles
                </a>
              </li>
            </ul>
          </div>

          <div v-if="isLoading">Loading articles...</div>

          <div v-else-if="articles.length > 0">
            <article-preview
              v-for="article in articles"
              :key="article.slug"
              :article="article"
            />

            <ul class="pagination">
              <li
                class="page-item"
                :class="{ disabled: currentPage === 1 }"
              >
                <a class="page-link" href="#" @click.prevent="setPage(currentPage - 1)">
                  ←
                </a>
              </li>
              <li
                v-for="(page, index) in displayPages"
                :key="index"
                class="page-item"
                :class="{ active: page === currentPage, disabled: page === '...' }"
              >
                <a 
                  class="page-link" 
                  href="#" 
                  v-if="page !== '...'" 
                  @click.prevent="typeof page === 'number' && setPage(page)"
                >
                  {{ page }}
                </a>
                <span class="page-link" v-else>...</span>
              </li>
              <li
                class="page-item"
                :class="{ disabled: currentPage === totalPages }"
              >
                <a class="page-link" href="#" @click.prevent="setPage(currentPage + 1)">
                  →
                </a>
              </li>
            </ul>
          </div>

          <div v-else>No articles are here... yet.</div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, inject, computed } from 'vue'
import { useRoute } from 'vue-router'
import { getArticles } from '@/api/article'
import { getProfile, followUser, unfollowUser } from '@/api/profile'
import type { Article, Profile } from '@/api/types'
import ArticlePreview from '@/components/ArticlePreview.vue'

const route = useRoute()

const profile = ref<Profile | null>(null)
const articles = ref<Article[]>([])
const articlesCount = ref(0)
const isLoading = ref(false)
const feedType = ref<'my' | 'favorited'>('my')
const currentPage = ref(1)
const limit = 10

const userState = inject<any>('userState')!

const isLoggedIn = userState.isLoggedIn
const currentUser = userState.currentUser

const defaultAvatar = '/default-avatar.svg'

const getUserAvatar = (image: string | undefined | null) => {
  if (!image || image.trim() === '' || image === '/default-avatar.svg') {
    return defaultAvatar
  }
  return image
}

const canModify = computed(() => {
  return isLoggedIn.value && profile.value?.username === currentUser.value?.username
})

const loadProfile = async () => {
  try {
    const username = route.params.username as string
    const response = await getProfile(username)
    profile.value = response.profile
  } catch (error) {
    console.error('Error loading profile:', error)
  }
}

const loadArticles = async () => {
  isLoading.value = true
  try {
    const username = route.params.username as string
    const offset = (currentPage.value - 1) * limit
    
    const params: any = { offset, limit }
    if (feedType.value === 'my') {
      params.author = username
    } else {
      params.favorited = username
    }

    const response = await getArticles(params)
    articles.value = response.articles
    articlesCount.value = response.articlesCount
  } catch (error) {
    console.error('Error loading articles:', error)
  } finally {
    isLoading.value = false
  }
}

const setFeedType = (type: 'my' | 'favorited') => {
  feedType.value = type
  currentPage.value = 1
  loadArticles()
}

const setPage = (page: number) => {
  currentPage.value = page
  loadArticles()
}

const toggleFollow = async () => {
  if (!profile.value || !isLoggedIn.value) return

  try {
    let response
    if (profile.value.following) {
      response = await unfollowUser(profile.value.username)
    } else {
      response = await followUser(profile.value.username)
    }
    profile.value = response.profile
  } catch (error) {
    console.error('Error toggling follow:', error)
  }
}

const totalPages = computed(() => {
  return Math.ceil(articlesCount.value / limit)
})

const displayPages = computed(() => {
  const pages: (number | string)[] = []
  const total = totalPages.value
  const current = currentPage.value
  const maxVisible = 5

  if (total <= maxVisible + 2) {
    for (let i = 1; i <= total; i++) {
      pages.push(i)
    }
  } else {
    if (current <= 4) {
      for (let i = 1; i <= 5; i++) {
        pages.push(i)
      }
      pages.push('...')
      pages.push(total)
    } else if (current >= total - 3) {
      pages.push(1)
      pages.push('...')
      for (let i = total - 4; i <= total; i++) {
        pages.push(i)
      }
    } else {
      pages.push(1)
      pages.push('...')
      for (let i = current - 1; i <= current + 1; i++) {
        pages.push(i)
      }
      pages.push('...')
      pages.push(total)
    }
  }

  return pages
})

onMounted(() => {
  loadProfile()
  loadArticles()
})
</script>
