<template>
  <div class="auth-page">
    <div class="container page">
      <div class="row">
        <div class="col-md-6 offset-md-3 col-xs-12">
          <h1 class="text-xs-center">Sign Up</h1>
          <p class="text-xs-center">
            <router-link to="/login">Have an account?</router-link>
          </p>
          
          <ul class="error-messages" v-if="errors.length">
            <li v-for="error in errors" :key="error">{{ error }}</li>
          </ul>
          
          <form @submit.prevent="submit">
            <fieldset class="form-group">
              <input
                class="form-control form-control-lg"
                type="text"
                placeholder="Username"
                v-model="username"
              />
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
                placeholder="Password"
                v-model="password"
              />
            </fieldset>
            <button class="btn btn-lg btn-primary pull-xs-right" :disabled="isLoading">
              {{ isLoading ? 'Signing up...' : 'Sign Up' }}
            </button>
          </form>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, inject } from 'vue'
import { useRouter } from 'vue-router'
import { register } from '@/api/user'
import type { User } from '@/api/types'

const router = useRouter()
const userState = inject<{
  login: (user: User) => void
}>('userState')!

const username = ref('')
const email = ref('')
const password = ref('')
const isLoading = ref(false)
const errors = ref<string[]>([])

const submit = async () => {
  isLoading.value = true
  errors.value = []
  
  try {
    const response = await register({
      user: {
        username: username.value,
        email: email.value,
        password: password.value
      }
    })
    
    userState.login(response.user)
    router.push('/')
  } catch (err: any) {
    if (err.response?.data?.errors) {
      const errorObj = err.response.data.errors
      errors.value = Object.keys(errorObj).flatMap(
        (key) => errorObj[key].map((msg: string) => `${key} ${msg}`)
      )
    } else {
      errors.value = ['An error occurred while signing up']
    }
  } finally {
    isLoading.value = false
  }
}
</script>
