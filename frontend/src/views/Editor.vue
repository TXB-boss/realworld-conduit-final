<template>
  <div class="editor-page">
    <div class="container page">
      <div class="row">
        <div class="col-md-10 offset-md-1 col-xs-12">
          <ul class="error-messages" v-if="errors.length > 0">
            <li v-for="(error, index) in errors" :key="index">{{ error }}</li>
          </ul>

          <form @submit.prevent="submitArticle">
            <fieldset>
              <fieldset class="form-group">
                <input
                  type="text"
                  class="form-control form-control-lg"
                  placeholder="Article Title"
                  v-model="article.title"
                />
              </fieldset>
              <fieldset class="form-group">
                <input
                  type="text"
                  class="form-control"
                  placeholder="What's this article about?"
                  v-model="article.description"
                />
              </fieldset>
              <fieldset class="form-group">
                <textarea
                  class="form-control"
                  rows="8"
                  placeholder="Write your article (in markdown)"
                  v-model="article.body"
                ></textarea>
              </fieldset>
              <fieldset class="form-group">
                <input
                  type="text"
                  class="form-control"
                  placeholder="Enter tags"
                  v-model="tagInput"
                  @keydown.enter.prevent="addTag"
                />
                <div class="tag-list">
                  <span class="tag-pill tag-default" v-for="(tag, index) in article.tagList" :key="index">
                    <i class="ion-close-round" @click="removeTag(index)"></i>
                    {{ tag }}
                  </span>
                </div>
              </fieldset>
              <button
                class="btn btn-lg btn-primary pull-xs-right"
                type="submit"
                :disabled="isLoading"
              >
                {{ isLoading ? 'Publishing...' : slug ? 'Update Article' : 'Publish Article' }}
              </button>
            </fieldset>
          </form>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { getArticle, createArticle, updateArticle } from '@/api/article'
import type { NewArticle, UpdateArticle } from '@/api/types'

const router = useRouter()
const route = useRoute()
const slug = computed(() => route.params.slug as string)

const article = ref<{
  title: string
  description: string
  body: string
  tagList: string[]
}>({
  title: '',
  description: '',
  body: '',
  tagList: []
})

const tagInput = ref('')
const isLoading = ref(false)
const errors = ref<string[]>([])

const addTag = () => {
  const tag = tagInput.value.trim()
  if (tag && !article.value.tagList.includes(tag)) {
    article.value.tagList.push(tag)
    tagInput.value = ''
  }
}

const removeTag = (index: number) => {
  article.value.tagList.splice(index, 1)
}

const submitArticle = async () => {
  isLoading.value = true
  errors.value = []

  try {
    let response

    if (slug.value) {
      const updateData: UpdateArticle = {
        title: article.value.title,
        description: article.value.description,
        body: article.value.body,
        tagList: article.value.tagList
      }
      response = await updateArticle(slug.value, { article: updateData })
    } else {
      const newArticle: NewArticle = {
        title: article.value.title,
        description: article.value.description,
        body: article.value.body,
        tagList: article.value.tagList
      }
      response = await createArticle({ article: newArticle })
    }

    router.push(`/article/${response.article.slug}`)
  } catch (err: any) {
    if (err.response?.data?.errors) {
      const errorObj = err.response.data.errors
      errors.value = Object.keys(errorObj).flatMap(
        (key) => errorObj[key].map((msg: string) => `${key} ${msg}`)
      )
    } else {
      errors.value = ['An error occurred while publishing the article']
    }
  } finally {
    isLoading.value = false
  }
}

onMounted(async () => {
  if (slug.value) {
    try {
      const response = await getArticle(slug.value)
      article.value = {
        title: response.article.title,
        description: response.article.description,
        body: response.article.body,
        tagList: response.article.tagList
      }
    } catch (error) {
      console.error('Error loading article:', error)
      router.push('/')
    }
  }
})
</script>
