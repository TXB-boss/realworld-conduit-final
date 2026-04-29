<template>
  <div id="app">
    <nav class="navbar navbar-light">
      <div class="container">
        <router-link class="navbar-brand" to="/">conduit</router-link>
        <ul class="nav navbar-nav pull-xs-right">
          <li class="nav-item">
            <router-link class="nav-link" to="/">Home</router-link>
          </li>
          <template v-if="isLoggedIn">
            <li class="nav-item">
              <router-link class="nav-link" to="/editor">
                <i class="ion-compose"></i>&nbsp;New Post
              </router-link>
            </li>
            <li class="nav-item">
              <router-link class="nav-link" to="/settings">
                <i class="ion-gear-a"></i>&nbsp;Settings
              </router-link>
            </li>
            <li class="nav-item">
              <router-link class="nav-link" :to="`/profile/${currentUser?.username}`">
                <img v-if="currentUser?.image" :src="currentUser.image" class="user-pic" alt="user" />
                {{ currentUser?.username }}
              </router-link>
            </li>
          </template>
          <template v-else>
            <li class="nav-item">
              <router-link class="nav-link" to="/login">Sign in</router-link>
            </li>
            <li class="nav-item">
              <router-link class="nav-link" to="/register">Sign up</router-link>
            </li>
          </template>
        </ul>
      </div>
    </nav>
    <router-view></router-view>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, provide } from 'vue'
import { getCurrentUser } from '@/api/user'
import type { User } from '@/api/types'

// 直接在 App.vue 中管理状态
const currentUser = ref<User | null>(null)
const isLoggedIn = ref(!!localStorage.getItem('token'))

// 提供状态给子组件
provide('userState', {
  currentUser,
  isLoggedIn,
  login: (user: User) => {
    localStorage.setItem('token', user.token)
    localStorage.setItem('user', JSON.stringify(user))
    currentUser.value = user
    isLoggedIn.value = true
  },
  logout: () => {
    localStorage.removeItem('token')
    localStorage.removeItem('user')
    currentUser.value = null
    isLoggedIn.value = false
  },
  updateUser: (user: User) => {
    localStorage.setItem('token', user.token)
    localStorage.setItem('user', JSON.stringify(user))
    currentUser.value = user
  }
})

onMounted(async () => {
  const savedUser = localStorage.getItem('user')
  if (savedUser) {
    try {
      currentUser.value = JSON.parse(savedUser)
      isLoggedIn.value = true
    } catch (e) {
      console.error('Failed to parse saved user:', e)
    }
  }
  
  if (isLoggedIn.value && !currentUser.value) {
    try {
      const response = await getCurrentUser()
      currentUser.value = response.user
      localStorage.setItem('user', JSON.stringify(response.user))
    } catch (e) {
      localStorage.removeItem('token')
      localStorage.removeItem('user')
      currentUser.value = null
      isLoggedIn.value = false
    }
  }
})
</script>

<style>
.user-pic {
  width: 26px;
  height: 26px;
  border-radius: 50%;
  margin-right: 5px;
  display: inline-block;
  vertical-align: middle;
}
</style>
