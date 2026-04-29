<template>
  <div class="auth-page">
    <div class="container page">
      <div class="row">
        <div class="col-md-6 offset-md-3 col-xs-12">
          <h1 class="text-xs-center">Sign Up</h1>
          <p class="text-xs-center">
            <router-link to="/login">Have an account?</router-link>
          </p>

          <ul v-if="errors.length" class="error-messages">
            <li v-for="error in errors" :key="error">{{ error }}</li>
          </ul>

          <form @submit.prevent="submit">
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
                placeholder="Password"
                required
                minlength="8"
              />
            </fieldset>
            <button
              :disabled="isLoading"
              type="submit"
              class="btn btn-lg btn-primary pull-xs-right"
            >
              Sign Up
            </button>
          </form>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { register } from '@/api/user'

const router = useRouter()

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
      errors.value = ['An error occurred while signing up']
    }
  } finally {
    isLoading.value = false
  }
}
</script>

<style scoped>
.auth-page {
  padding: 3rem 0;
}

.error-messages {
  color: #b85c5c;
}
</style>
