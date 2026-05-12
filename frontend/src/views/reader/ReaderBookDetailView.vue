<!--
  图书详情页面（读者端）
  @author      Moy
  @date        2026-04-22
  @story       Story5 - 图书信息管理（#70746255）
  @task        Task#70746378 - 图书详情展示
-->
<template>
  <div class="detail-page" v-loading="loading">
    <el-button class="back-btn" @click="goBack">返回</el-button>

    <el-card class="app-card detail-card" shadow="never" v-if="book">
      <div class="body">
        <img v-if="book.coverImage" :src="book.coverImage" :alt="book.title" class="cover" />
        <div v-else class="cover placeholder">{{ shortTitle(book.title) }}</div>

        <div class="info">
          <h1 class="title">{{ book.title }}</h1>
          <div class="meta-grid">
            <div><span class="label">作者</span><span>{{ book.author || '佚名' }}</span></div>
            <div><span class="label">ISBN</span><span>{{ book.isbn || '-' }}</span></div>
            <div><span class="label">出版社</span><span>{{ book.publisher || '-' }}</span></div>
            <div><span class="label">出版日期</span><span>{{ book.publishDate || '-' }}</span></div>
            <div><span class="label">分类</span><span>{{ categoryName }}</span></div>
            <div><span class="label">学科</span><span>{{ book.subject || '-' }}</span></div>
            <div><span class="label">书架位置</span><span>{{ book.shelfLocation || '-' }}</span></div>
            <div><span class="label">在馆可借</span><span>{{ book.availableQty }}/{{ book.totalQty }}</span></div>
          </div>

          <div class="desc-block">
            <div class="desc-title">图书详情</div>
            <div class="desc-content">{{ book.description || '暂无详情介绍。' }}</div>
          </div>

          <div class="actions">
            <el-button
              type="success"
              :disabled="book.availableQty <= 0 || book.status !== 'ENABLED'"
              :loading="borrowing"
              @click="borrow"
            >
              立即借阅
            </el-button>
            <el-tag :type="book.availableQty > 0 ? 'info' : 'danger'" effect="dark">
              {{ book.availableQty > 0 ? '可借阅' : '无库存' }}
            </el-tag>
          </div>
        </div>
      </div>
    </el-card>

    <el-empty v-else description="未找到图书信息" />
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { readerGet, readerPost } from '@/api/httpReader'

type Category = { id: number; name: string }
type Book = {
  id: number
  isbn?: string
  title: string
  author?: string
  publisher?: string
  publishDate?: string
  categoryId?: number
  subject?: string
  shelfLocation?: string
  totalQty: number
  availableQty: number
  status: string
  coverImage?: string
  description?: string
}

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const borrowing = ref(false)
const book = ref<Book | null>(null)
const categories = ref<Category[]>([])

const categoryName = computed(() => {
  if (!book.value?.categoryId) return '-'
  return categories.value.find((c) => c.id === book.value?.categoryId)?.name ?? '-'
})

async function loadBook() {
  const id = Number(route.params.id)
  if (!id) {
    book.value = null
    return
  }
  loading.value = true
  try {
    const [bookData, categoryData] = await Promise.all([
      readerGet<Book>(`/api/books/${id}`),
      readerGet<Category[]>('/api/categories/all'),
    ])
    book.value = bookData
    categories.value = categoryData
  } finally {
    loading.value = false
  }
}

async function borrow() {
  if (!book.value) return
  borrowing.value = true
  try {
    await readerPost<number>('/api/reader/borrow', { readerId: 0, bookId: book.value.id })
    ElMessage.success('借阅成功，可在“我的借阅”中查看')
    await loadBook()
  } catch {
    // 错误消息已由拦截器统一提示，这里避免冒泡导致控制台 unhandled
  } finally {
    borrowing.value = false
  }
}

function goBack() {
  router.back()
}

function shortTitle(title: string) {
  return title.slice(0, 2)
}

onMounted(loadBook)
</script>

<style scoped lang="scss">
.detail-page {
  display: grid;
  gap: 10px;
}
.back-btn {
  width: fit-content;
  border: 1px solid #d1d5db;
  background: #e5e7eb;
  color: #334155;
}
.back-btn:hover {
  background: #dbe1e8;
  border-color: #c7ced6;
  color: #1f2937;
}
.detail-card {
  padding: 2px;
}
.body {
  display: grid;
  grid-template-columns: 320px 1fr;
  gap: 20px;
}
.cover {
  width: 100%;
  border-radius: 14px;
  aspect-ratio: 3 / 4;
  object-fit: cover;
}
.placeholder {
  display: grid;
  place-items: center;
  background: linear-gradient(135deg, #bfdbfe, #86efac);
  color: #0f172a;
  font-size: 40px;
  font-weight: 900;
}
.info {
  min-width: 0;
}
.title {
  margin: 0;
  font-size: 30px;
  line-height: 1.2;
  color: #0f172a;
}
.meta-grid {
  margin-top: 14px;
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 10px;
}
.meta-grid > div {
  display: grid;
  grid-template-columns: 92px 1fr;
  gap: 8px;
  align-items: center;
  color: #334155;
}
.label {
  color: #64748b;
  font-size: 13px;
}
.desc-block {
  margin-top: 16px;
  padding: 12px 14px;
  border-radius: 12px;
  background: #f8fafc;
}
.desc-title {
  font-size: 14px;
  font-weight: 800;
  color: #0f172a;
}
.desc-content {
  margin-top: 8px;
  color: #334155;
  line-height: 1.7;
  white-space: pre-wrap;
}
.actions {
  margin-top: 18px;
  display: flex;
  align-items: center;
  gap: 10px;
}
@media (max-width: 1100px) {
  .body {
    grid-template-columns: 1fr;
  }
  .cover {
    max-width: 320px;
  }
}
@media (max-width: 680px) {
  .meta-grid {
    grid-template-columns: 1fr;
  }
}
</style>
