<template>
  <div class="settings-page">
    <div class="container page">
      <div class="row">
        <div class="col-md-6 offset-md-3 col-xs-12">
          <h1 class="text-xs-center">Your Settings</h1>

          <ul v-if="errors.length" class="error-messages">
            <li v-for="error in errors" :key="error">{{ error }}</li>
          </ul>

          <form @submit.prevent="submit">
            <fieldset>
              <fieldset class="form-group">
                <input
                  v-model="image"
                  type="text"
                  class="form-control"
                  placeholder="URL of profile picture"
                />
              </fieldset>
              <fieldset class="form-group">
                <input
                  v-model="username"
                  type="text"
                  class="form-control form-control-lg"
                  placeholder="Username"
                  required
                />
              </fieldset>
              <fieldset class="form-group">
                <textarea
                  v-model="bio"
                  class="form-control form-control-lg"
                  rows="8"
                  placeholder="Short bio about you"
                ></textarea>
              </fieldset>
              <fieldset class="form-group">
                <input
                  v-model="email"
                  type="email"
                  class="form-control form-control-lg"
                  placeholder="Email"
                  required
                />
              </fieldset>
              <fieldset class="form-group">
                <input
                  v-model="password"
                  type="password"
                  class="form-control form-control-lg"
                  placeholder="New Password (leave blank to keep current)"
                />
              </fieldset>
              <button
                :disabled="isLoading"
                type="submit"
                class="btn btn-lg btn-primary pull-xs-right"
              >
                Update Settings
              </button>
            </fieldset>
          </form>

          <hr />

          <button class="btn btn-outline-danger" @click="logout">
            Or click here to logout.
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getCurrentUser, updateUser } from '@/api/user'
import type { User } from '@/api/types'

const router = useRouter()

const image = ref('')
const username = ref('')
const bio = ref('')
const email = ref('')
const password = ref('')
const isLoading = ref(false)
const errors = ref<string[]>([])

onMounted(async () => {
  try {
    const response = await getCurrentUser()
    const user = response.user
    image.value = user.image || ''
    username.value = user.username
    bio.value = user.bio || ''
    email.value = user.email
  } catch (err) {
    console.error('Failed to load user:', err)
  }
})

const submit = async () => {
  isLoading.value = true
  errors.value = []
  
  try {
    const updateData: any = {
      image: image.value || null,
      username: username.value,
      bio: bio.value || null,
      email: email.value
    }
    
    if (password.value) {
      updateData.password = password.value
    }
    
    const response = await updateUser({ user: updateData })
    
    localStorage.setItem('token', response.user.token)
    localStorage.setItem('user', JSON.stringify(response.user))
    router.push('/')
  } catch (err: any) {
    if (err.response?.data?.errors) {
      const errorObj = err.response.data.errors
      errors.value = Object.keys(errorObj).flatMap(
        (key) => errorObj[key].map((msg: string) => `${key} ${msg}`)
      )
    } else {
      errors.value = ['An error occurred while updating settings']
    }
  } finally {
    isLoading.value = false
  }
}

const logout = () => {
  localStorage.removeItem('token')
  localStorage.removeItem('user')
  router.push('/')
}
</script>

<style scoped>
.settings-page {
  padding: 3rem 0;
}

.error-messages {
  color: #b85c5c;
}
</style>
