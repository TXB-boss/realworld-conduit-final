<template>
  <div class="home-page">
    <div class="banner">
      <div class="container">
        <h1 class="logo-font">Conduit</h1>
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
                  :class="{ active: activeTab === 'your-feed' }"
                  href="#"
                  @click.prevent="setActiveTab('your-feed')"
                  v-if="isLoggedIn"
                >
                  Your Feed
                </a>
              </li>
              <li class="nav-item">
                <a
                  class="nav-link"
                  :class="{ active: activeTab === 'global-feed' }"
                  href="#"
                  @click.prevent="setActiveTab('global-feed')"
                >
                  Global Feed
                </a>
              </li>
              <li class="nav-item" v-for="tag in selectedTags" :key="tag">
                <span
                  class="nav-link selected-tag"
                  :class="{ active: activeTab === `tag-${tag}` }"
                  @click.prevent="setActiveTab(`tag-${tag}`)"
                >
                  #{{ tag }}
                  <button class="remove-tag-btn" @click.prevent.stop="removeTag(tag)">×</button>
                </span>
              </li>
            </ul>
          </div>

          <div class="feed-content">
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
const activeTab = ref<string>('global-feed') // 'your-feed' | 'global-feed' | 'tag-xxx'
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

    if (activeTab.value === 'your-feed' && isLoggedIn.value) {
      response = await getFeed({ offset, limit })
    } else if (activeTab.value.startsWith('tag-')) {
      const tag = activeTab.value.replace('tag-', '')
      response = await getArticles({
        tags: [tag],
        offset,
        limit
      })
    } else {
      // global-feed
      response = await getArticles({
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

const setActiveTab = (tab: string) => {
  activeTab.value = tab
  currentPage.value = 1
  loadArticles()
}

const toggleTag = (tag: string) => {
  const index = selectedTags.value.indexOf(tag)
  if (index > -1) {
    // 如果标签已选中，就取消选中并切换到 global-feed
    selectedTags.value.splice(index, 1)
    if (activeTab.value === `tag-${tag}`) {
      activeTab.value = 'global-feed'
    }
  } else {
    // 添加标签并切换到该标签的 tab
    selectedTags.value.push(tag)
    activeTab.value = `tag-${tag}`
  }
  currentPage.value = 1
  loadArticles()
}

const removeTag = (tag: string) => {
  const index = selectedTags.value.indexOf(tag)
  if (index > -1) {
    selectedTags.value.splice(index, 1)
    // 如果正在看这个标签，就切换到 global-feed
    if (activeTab.value === `tag-${tag}`) {
      activeTab.value = 'global-feed'
    }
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

.feed-content {
  min-height: 400px;
}
</style>
