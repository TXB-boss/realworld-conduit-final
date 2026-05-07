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
                  :class="{ active: feedType === 'global' && selectedTags.length === 0 }"
                  href="#"
                  @click.prevent="setFeedType('global')"
                >
                  Global Feed
                </a>
              </li>
              <li class="nav-item" v-for="tag in selectedTags" :key="tag">
                <span class="nav-link active selected-tag">
                  #{{ tag }}
                  <button class="remove-tag-btn" @click.prevent="removeTag(tag)">×</button>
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
                :class="{ 'tag-selected': selectedTags.includes(tag) }"
                @click.prevent="toggleTag(tag)"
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
import { getArticles, getFeed } from '@/api/article'
import { getTags } from '@/api/tag'
import type { Article } from '@/api/types'
import ArticlePreview from '@/components/ArticlePreview.vue'

const articles = ref<Article[]>([])
const articlesCount = ref(0)
const tags = ref<string[]>([])
const isLoading = ref(false)
const feedType = ref<'global' | 'feed'>('global')
const selectedTags = ref<string[]>([])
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
        tags: selectedTags.value.length > 0 ? selectedTags.value : undefined,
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
  selectedTags.value = []
  currentPage.value = 1
  loadArticles()
}

const toggleTag = (tag: string) => {
  const index = selectedTags.value.indexOf(tag)
  if (index > -1) {
    selectedTags.value.splice(index, 1)
  } else {
    selectedTags.value.push(tag)
  }
  feedType.value = 'global'
  currentPage.value = 1
  loadArticles()
}

const removeTag = (tag: string) => {
  const index = selectedTags.value.indexOf(tag)
  if (index > -1) {
    selectedTags.value.splice(index, 1)
  }
  currentPage.value = 1
  loadArticles()
}

const setPage = (page: number) => {
  currentPage.value = page
  loadArticles()
}

const totalPages = computed(() => {
  return Math.ceil(articlesCount.value / limit)
})

onMounted(() => {
  loadArticles()
  loadTags()
})
</script>

<style scoped>
.selected-tag {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  position: relative;
  padding: 8px 28px 8px 16px;
  min-width: auto;
}

.remove-tag-btn {
  position: absolute;
  top: 4px;
  right: 4px;
  background: none;
  border: none;
  color: #999;
  font-size: 14px;
  line-height: 1;
  cursor: pointer;
  padding: 2px 4px;
  border-radius: 50%;
  font-weight: bold;
  z-index: 10;
}

.remove-tag-btn:hover {
  color: #ff4444;
}

.tag-selected {
  background-color: #5cb85c !important;
  color: white !important;
}

.tag-list a {
  transition: all 0.2s ease;
}

.tag-list a:hover {
  opacity: 0.8;
}
</style>
