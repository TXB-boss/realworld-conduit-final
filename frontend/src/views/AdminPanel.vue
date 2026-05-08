<template>
  <div class="admin-panel">
    <div class="container">
      <div class="admin-header">
        <h1>管理面板</h1>
        <button class="close-btn" @click="closePanel">×</button>
      </div>

      <div class="admin-content">
        <div class="section">
          <h2>批量创建</h2>
          <div class="form-group">
            <label>用户数量：</label>
            <input type="number" v-model.number="userCount" min="1" max="50" :disabled="isCreating" />
          </div>
          <div class="form-group">
            <label>每个用户的文章数：</label>
            <input type="number" v-model.number="articlesPerUser" min="0" max="20" :disabled="isCreating" />
          </div>
          <div class="form-group">
            <label>每篇文章的标签数：</label>
            <input type="number" v-model.number="tagsPerArticle" min="0" max="10" :disabled="isCreating" />
          </div>
          <button class="btn-primary" @click="handleBatchCreate" :disabled="isCreating">
            {{ isCreating ? '创建中...' : '创建' }}
          </button>
          
          <!-- 加载进度条 -->
          <div v-if="isCreating" class="progress-container">
            <div class="progress-bar">
              <div class="progress-fill" :style="{ width: progress + '%' }"></div>
            </div>
            <div class="progress-text">正在创建，预计 {{ estimatedTime }} 秒...</div>
          </div>
          
          <div v-if="createResult" class="result-message success">
            ✓ 成功创建 {{ createResult.createdUsers }} 个用户和 {{ createResult.createdArticles }} 篇文章！
          </div>
        </div>

        <div class="section">
          <div class="section-header">
            <h2>用户列表 ({{ users.length }})</h2>
            <button class="btn-secondary" @click="loadUsers" :disabled="isLoadingUsers">
              {{ isLoadingUsers ? '刷新中...' : '刷新' }}
            </button>
          </div>
          <div class="users-list">
            <div v-if="isLoadingUsers" class="loading-state">加载中...</div>
            <div v-else-if="users.length === 0" class="empty-state">暂无用户。</div>
            <div v-for="user in users" :key="user.id" class="user-card">
              <div class="user-info">
                <div class="username">{{ user.username }}</div>
                <div class="email">{{ user.email }}</div>
                <div class="password">密码：{{ user.password }}</div>
                <div class="article-count">{{ user.articleCount }} 篇文章</div>
              </div>
              <div class="user-actions">
                <button class="btn-login" @click="handleLoginAsUser(user)">登录</button>
                <button class="btn-delete" @click="handleDeleteUser(user)">删除</button>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, inject, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { batchCreate, getAllUsers, deleteUser, loginAsUser, type UserInfo } from '@/api/admin'
import type { User } from '@/api/types'

const router = useRouter()
const userState = inject<any>('userState')!

const userCount = ref(5)
const articlesPerUser = ref(3)
const tagsPerArticle = ref(2)
const isCreating = ref(false)
const isLoadingUsers = ref(false)
const createResult = ref<any>(null)
const users = ref<UserInfo[]>([])
const progress = ref(0)
let progressInterval: any = null

// 预估时间
const estimatedTime = computed(() => {
  const total = userCount.value * (1 + articlesPerUser.value)
  return Math.max(1, Math.ceil(total / 10))
})

const closePanel = () => {
  router.push('/')
}

const loadUsers = async () => {
  isLoadingUsers.value = true
  try {
    const response = await getAllUsers()
    users.value = response.users
  } catch (error) {
    console.error('加载用户失败:', error)
  } finally {
    isLoadingUsers.value = false
  }
}

const handleBatchCreate = async () => {
  isCreating.value = true
  createResult.value = null
  progress.value = 0
  
  // 模拟进度条动画
  progressInterval = setInterval(() => {
    if (progress.value < 90) {
      progress.value += Math.random() * 15
    }
  }, 300)
  
  try {
    const startTime = Date.now()
    const response = await batchCreate({
      userCount: userCount.value,
      articlesPerUser: articlesPerUser.value,
      tagsPerArticle: tagsPerArticle.value
    })
    
    const endTime = Date.now()
    console.log(`创建耗时: ${(endTime - startTime) / 1000}秒`)
    
    progress.value = 100
    createResult.value = response
    await loadUsers()
  } catch (error) {
    console.error('批量创建失败:', error)
  } finally {
    isCreating.value = false
    if (progressInterval) {
      clearInterval(progressInterval)
    }
    progress.value = 0
  }
}

const handleLoginAsUser = async (user: UserInfo) => {
  try {
    const response = await loginAsUser(user.id)
    const newUser: User = {
      email: response.email,
      token: response.token,
      username: response.username,
      bio: '',
      image: null
    }
    userState.login(newUser)
    router.push('/')
  } catch (error) {
    console.error('登录用户失败:', error)
  }
}

const handleDeleteUser = async (user: UserInfo) => {
  if (!confirm(`确定要删除用户 "${user.username}" 吗？`)) {
    return
  }
  try {
    await deleteUser(user.id)
    await loadUsers()
  } catch (error) {
    console.error('删除用户失败:', error)
  }
}

onMounted(() => {
  loadUsers()
})
</script>

<style scoped>
.admin-panel {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.8);
  z-index: 9999;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px;
}

.container {
  background: white;
  border-radius: 12px;
  max-width: 900px;
  width: 100%;
  max-height: 90vh;
  overflow-y: auto;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
}

.admin-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 30px;
  border-bottom: 1px solid #eee;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border-radius: 12px 12px 0 0;
}

.admin-header h1 {
  margin: 0;
  font-size: 24px;
  font-weight: 600;
}

.close-btn {
  background: rgba(255, 255, 255, 0.2);
  border: none;
  color: white;
  font-size: 28px;
  cursor: pointer;
  width: 36px;
  height: 36px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: background 0.2s;
}

.close-btn:hover {
  background: rgba(255, 255, 255, 0.3);
}

.admin-content {
  padding: 30px;
}

.section {
  margin-bottom: 40px;
}

.section:last-child {
  margin-bottom: 0;
}

.section h2 {
  margin: 0 0 20px 0;
  font-size: 20px;
  color: #333;
  font-weight: 600;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.section-header h2 {
  margin: 0;
}

.form-group {
  margin-bottom: 20px;
}

.form-group label {
  display: block;
  margin-bottom: 8px;
  font-weight: 500;
  color: #555;
}

.form-group input {
  width: 100%;
  max-width: 200px;
  padding: 10px 14px;
  border: 2px solid #e0e0e0;
  border-radius: 8px;
  font-size: 16px;
  transition: border-color 0.2s;
}

.form-group input:focus {
  outline: none;
  border-color: #667eea;
}

.form-group input:disabled {
  background-color: #f5f5f5;
  cursor: not-allowed;
}

.btn-primary {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border: none;
  padding: 12px 32px;
  border-radius: 8px;
  font-size: 16px;
  font-weight: 600;
  cursor: pointer;
  transition: transform 0.2s, box-shadow 0.2s;
}

.btn-primary:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.4);
}

.btn-primary:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.btn-secondary {
  background: #f0f0f0;
  color: #333;
  border: none;
  padding: 8px 16px;
  border-radius: 6px;
  font-size: 14px;
  cursor: pointer;
  transition: background 0.2s;
}

.btn-secondary:hover {
  background: #e0e0e0;
}

.btn-secondary:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

/* 进度条样式 */
.progress-container {
  margin-top: 20px;
}

.progress-bar {
  width: 100%;
  max-width: 400px;
  height: 8px;
  background-color: #e0e0e0;
  border-radius: 4px;
  overflow: hidden;
  margin-bottom: 8px;
}

.progress-fill {
  height: 100%;
  background: linear-gradient(90deg, #667eea 0%, #764ba2 100%);
  border-radius: 4px;
  transition: width 0.3s ease;
}

.progress-text {
  font-size: 14px;
  color: #666;
}

.result-message {
  margin-top: 20px;
  padding: 16px;
  border-radius: 8px;
  font-weight: 500;
  animation: fadeIn 0.3s ease;
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(-10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.result-message.success {
  background: #d4edda;
  color: #155724;
  border: 1px solid #c3e6cb;
}

.users-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 16px;
}

.user-card {
  background: #f8f9fa;
  border: 1px solid #e9ecef;
  border-radius: 10px;
  padding: 20px;
  display: flex;
  flex-direction: column;
  gap: 12px;
  transition: box-shadow 0.2s, transform 0.2s;
}

.user-card:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  transform: translateY(-2px);
}

.user-info {
  flex: 1;
}

.username {
  font-size: 18px;
  font-weight: 600;
  color: #333;
  margin-bottom: 4px;
}

.email {
  font-size: 14px;
  color: #666;
  margin-bottom: 4px;
}

.password {
  font-size: 13px;
  color: #888;
  font-family: monospace;
  margin-bottom: 4px;
}

.article-count {
  font-size: 13px;
  color: #667eea;
  font-weight: 500;
}

.user-actions {
  display: flex;
  gap: 8px;
}

.btn-login {
  flex: 1;
  background: #28a745;
  color: white;
  border: none;
  padding: 8px 12px;
  border-radius: 6px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: background 0.2s;
}

.btn-login:hover {
  background: #218838;
}

.btn-delete {
  flex: 1;
  background: #dc3545;
  color: white;
  border: none;
  padding: 8px 12px;
  border-radius: 6px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: background 0.2s;
}

.btn-delete:hover {
  background: #c82333;
}

.loading-state,
.empty-state {
  text-align: center;
  padding: 40px;
  color: #888;
  font-size: 16px;
}

.loading-state {
  animation: pulse 1.5s ease-in-out infinite;
}

@keyframes pulse {
  0%, 100% {
    opacity: 1;
  }
  50% {
    opacity: 0.5;
  }
}
</style>
