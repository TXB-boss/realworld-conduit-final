<template>
  <div class="home-page">
    <div class="banner">
      <div class="container">
        <h1 class="logo-font">conduit</h1>
        <p>A place to share your knowledge.</p>
      </div>
    </div>

    <div class="container page">
      <div class="row">
        <div class="col-md-9">
          <div class="feed-toggle">
            <ul class="nav nav-pills outline-active">
              <li class="nav-item">
                <a
                  class="nav-link"
                  :class="{ active: feedType === 'feed' }"
                  href="#"
                  @click.prevent="setFeedType('feed')"
                  v-if="isLoggedIn"
                >
                  Your Feed
                </a>
              </li>
              <li class="nav-item">
                <a
                  class="nav-link"
                  :class="{ active: feedType === 'global' }"
                  href="#"
                  @click.prevent="setFeedType('global')"
                >
                  Global Feed
                </a>
              </li>
              <li class="nav-item" v-if="selectedTag">
                <span class="nav-link active">
                  #{{ selectedTag }}
                </span>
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

        <div class="col-md-3">
          <div class="sidebar">
            <p>Popular Tags</p>

            <div class="tag-list" v-if="tags.length > 0">
              <a
                href="#"
                class="tag-pill tag-default"
                v-for="tag in tags"
                :key="tag"
                @click.prevent="selectTag(tag)"
              >
                {{ tag }}
              </a>
            </div>

            <div v-else>Loading tags...</div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, inject, computed } from 'vue'
import { getArticles, getFeed, favoriteArticle, unfavoriteArticle, deleteArticle } from '@/api/article'
import { getTags } from '@/api/tag'
import type { Article } from '@/api/types'
import ArticlePreview from '@/components/ArticlePreview.vue'

const articles = ref<Article[]>([])
const articlesCount = ref(0)
const tags = ref<string[]>([])
const isLoading = ref(false)
const feedType = ref<'global' | 'feed'>('global')
const selectedTag = ref<string | null>(null)
const currentPage = ref(1)
const limit = 10

const userState = inject<any>('userState')!

const isLoggedIn = userState.isLoggedIn

const loadArticles = async () => {
  isLoading.value = true
  try {
    const offset = (currentPage.value - 1) * limit
    let response

    if (feedType.value === 'feed' && isLoggedIn.value) {
      response = await getFeed({ offset, limit })
    } else {
      response = await getArticles({
        tag: selectedTag.value || undefined,
        offset,
        limit
      })
    }

    articles.value = response.articles
    articlesCount.value = response.articlesCount
  } catch (error) {
    console.error('Error loading articles:', error)
  } finally {
    isLoading.value = false
  }
}

const loadTags = async () => {
  try {
    const response = await getTags()
    tags.value = response.tags
  } catch (error) {
    console.error('Error loading tags:', error)
  }
}

const setFeedType = (type: 'global' | 'feed') => {
  feedType.value = type
  selectedTag.value = null
  currentPage.value = 1
  loadArticles()
}

const selectTag = (tag: string) => {
  selectedTag.value = tag
  feedType.value = 'global'
  currentPage.value = 1
  loadArticles()
}

const setPage = (page: number) => {
  currentPage.value = page
  loadArticles()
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
  loadArticles()
  loadTags()
})
</script>
