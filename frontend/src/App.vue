<template>
  <div id="app">
    <nav class="navbar navbar-light">
      <div class="container">
        <router-link class="navbar-brand" to="/" @click="handleBrandClick">Conduit</router-link>
        <ul class="nav navbar-nav pull-xs-right">
          <li class="nav-item">
            <router-link class="nav-link" to="/">Home</router-link>
          </li>
          <template v-if="isLoggedIn">
            <li class="nav-item">
              <router-link class="nav-link" to="/editor">
                <i class="ion-compose"></i>&nbsp;New Article
              </router-link>
            </li>
            <li class="nav-item">
              <router-link class="nav-link" to="/settings">
                <i class="ion-gear-a"></i>&nbsp;Settings
              </router-link>
            </li>
            <li class="nav-item">
              <router-link class="nav-link" :to="`/profile/${currentUser?.username}`">
                <img :src="getUserAvatar()" class="user-pic" alt="user" />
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
    <footer class="footer">
      <div class="container">
        <span class="project-name">Conduit</span>
        <span class="separator">·</span>
        <span class="footer-info">©2026年</span>
        <span class="separator">·</span>
        <span class="footer-info">汤小波</span>
        <span class="separator">·</span>
        <span class="footer-info">23计科三班</span>
        <span class="separator">·</span>
        <span class="footer-info">Java Web项目实训</span>
      </div>
    </footer>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, provide } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { getCurrentUser } from '@/api/user'
import type { User } from '@/api/types'

const router = useRouter()
const route = useRoute()

const defaultAvatar = '/default-avatar.svg'

const getUserAvatar = () => {
  const image = currentUser.value?.image
  if (!image || image.trim() === '' || image === '/default-avatar.svg') {
    return defaultAvatar
  }
  return image
}

// 直接在 App.vue 中管理状态
const currentUser = ref<User | null>(null)
const isLoggedIn = ref(!!localStorage.getItem('token'))

// 隐藏入口相关
let clickCount = 0
let lastClickTime = 0
const CLICK_THRESHOLD = 3
const TIME_WINDOW = 1000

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
    console.log('updateUser called with:', user)
    localStorage.setItem('token', user.token)
    localStorage.setItem('user', JSON.stringify(user))
    currentUser.value = user
    console.log('currentUser updated:', currentUser.value)
  }
})

const handleBrandClick = (e: Event) => {
  e.preventDefault()
  const now = Date.now()
  
  if (now - lastClickTime > TIME_WINDOW) {
    clickCount = 0
  }
  
  clickCount++
  lastClickTime = now
  
  if (clickCount >= CLICK_THRESHOLD) {
    clickCount = 0
    if (route.path === '/admin') {
      router.push('/')
    } else {
      router.push('/admin')
    }
  } else {
    router.push('/')
  }
}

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

.footer {
  padding: 1rem 0;
  text-align: center;
  color: #999;
  font-size: 0.875rem;
  background: #fff;
  border-top: 1px solid rgba(0,0,0,.1);
}

.footer .container {
  display: flex;
  flex-wrap: wrap;
  justify-content: center;
  align-items: center;
  gap: 0.75rem;
}

.footer .project-name {
  font-weight: bold;
  color: #5cb85c;
  font-size: 1rem;
}

.footer .separator {
  color: #ccc;
}

.footer .footer-info {
  color: #999;
}
</style>
