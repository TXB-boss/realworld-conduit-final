<template>
  <div class="profile-page">
    <div class="user-info">
      <div class="container">
        <div class="row">
          <div class="col-xs-12 col-md-10 offset-md-1">
            <img :src="profile?.image || defaultAvatar" class="user-img" />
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
              @favorite="handleFavorite"
              @unfavorite="handleUnfavorite"
              @delete="handleDelete"
            />

            <ul class="pagination">
              <li
                class="page-item"
                v-for="page in totalPages"
                :key="page"
                :class="{ active: currentPage === page }"
              >
                <a class="page-link" href="#" @click.prevent="setPage(page)">
                  {{ page }}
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
import { getArticles, favoriteArticle, unfavoriteArticle, deleteArticle } from '@/api/article'
import { getProfile, followUser, unfollowUser } from '@/api/profile'
import type { Article, Profile, User } from '@/api/types'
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

const defaultAvatar = 'https://static.productionready.io/images/smiley-cyrus.jpg'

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

const handleFavorite = async (slug: string) => {
  try {
    const response = await favoriteArticle(slug)
    updateArticleInList(response.article)
  } catch (error) {
    console.error('Error favoriting article:', error)
  }
}

const handleUnfavorite = async (slug: string) => {
  try {
    const response = await unfavoriteArticle(slug)
    updateArticleInList(response.article)
  } catch (error) {
    console.error('Error unfavoriting article:', error)
  }
}

const updateArticleInList = (updatedArticle: Article) => {
  const index = articles.value.findIndex(a => a.slug === updatedArticle.slug)
  if (index !== -1) {
    articles.value[index] = updatedArticle
  }
}

const handleDelete = async (slug: string) => {
  try {
    await deleteArticle(slug)
    articles.value = articles.value.filter(a => a.slug !== slug)
    articlesCount.value--
  } catch (error) {
    console.error('Error deleting article:', error)
  }
}

const totalPages = computed(() => {
  return Math.ceil(articlesCount.value / limit)
})

onMounted(() => {
  loadProfile()
  loadArticles()
})
</script>
