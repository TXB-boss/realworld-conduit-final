<template>
  <div class="settings-page">
    <div class="container page">
      <div class="row">
        <div class="col-md-6 offset-md-3 col-xs-12">
          <h1 class="text-xs-center">Your Settings</h1>
          
          <ul class="error-messages" v-if="errors.length">
            <li v-for="error in errors" :key="error">{{ error }}</li>
          </ul>
          
          <form @submit.prevent="submit">
            <fieldset class="form-group">
              <input
                class="form-control"
                type="text"
                placeholder="URL of profile picture"
                v-model="image"
              />
            </fieldset>
            <fieldset class="form-group">
              <input
                class="form-control form-control-lg"
                type="text"
                placeholder="Username"
                v-model="username"
              />
            </fieldset>
            <fieldset class="form-group">
              <textarea
                class="form-control form-control-lg"
                rows="8"
                placeholder="Short bio about you"
                v-model="bio"
              ></textarea>
            </fieldset>
            <fieldset class="form-group">
              <input
                class="form-control form-control-lg"
                type="email"
                placeholder="Email"
                v-model="email"
              />
            </fieldset>
            <fieldset class="form-group">
              <input
                class="form-control form-control-lg"
                type="password"
                placeholder="New Password"
                v-model="password"
              />
            </fieldset>
            <fieldset class="form-group">
              <input
                class="form-control form-control-lg"
                type="password"
                placeholder="Confirm New Password"
                v-model="passwordConfirm"
              />
            </fieldset>
            <button class="btn btn-lg btn-primary pull-xs-right" :disabled="isLoading">
              {{ isLoading ? 'Updating...' : 'Update Settings' }}
            </button>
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
import { ref, inject, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getCurrentUser, updateUser } from '@/api/user'
import type { User } from '@/api/types'

const router = useRouter()
const userState = inject<{
  updateUser: (user: User) => void
  logout: () => void
}>('userState')!

const image = ref('')
const username = ref('')
const bio = ref('')
const email = ref('')
const password = ref('')
const passwordConfirm = ref('')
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
    console.log('Settings loaded user:', user)
  } catch (err) {
    console.error('Failed to load user:', err)
  }
})

const submit = async () => {
  isLoading.value = true
  errors.value = []
  
  try {
    if (password.value && password.value !== passwordConfirm.value) {
      errors.value = ['Passwords do not match']
      isLoading.value = false
      return
    }
    
    const updateData: any = {
      username: username.value,
      bio: bio.value || null,
      email: email.value
    }
    
    // 处理头像 - 只有当用户输入了非空值时才更新，否则设为 null
    if (image.value && image.value.trim()) {
      updateData.image = image.value.trim()
    } else {
      updateData.image = null
    }
    
    if (password.value) {
      updateData.password = password.value
    }
    
    console.log('Updating user with data:', updateData)
    
    const response = await updateUser({ user: updateData })
    console.log('Update response:', response)
    
    userState.updateUser(response.user)
    console.log('User state updated, currentUser:', response.user)
    
    router.push('/')
  } catch (err: any) {
    console.error('Update error:', err)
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
  userState.logout()
  router.push('/')
}
</script>
