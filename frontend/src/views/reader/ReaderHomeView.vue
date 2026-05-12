<template>
  <div class="reader-home">
    <section class="hero app-card">
      <div class="hero-left">
        <div class="hero-title">{{ greetingName }}，欢迎来到书架</div>
        <div class="hero-sub">推荐 · 搜索 · 借阅</div>
      </div>
      <el-button type="success" plain @click="$router.push('/reader/borrows')">查看借阅</el-button>
    </section>

    <el-card class="app-card" shadow="never">
      <template #header>
        <div class="sec-title">推荐好书</div>
      </template>
      <el-carousel height="240px" indicator-position="outside" v-if="featured.length">
        <el-carousel-item v-for="book in featured" :key="book.id">
          <div class="featured-item" @click="goDetail(book.id)">
            <img v-if="book.coverImage" :src="book.coverImage" :alt="book.title" class="featured-cover" />
            <div v-else class="featured-cover placeholder">{{ shortTitle(book.title) }}</div>
            <div class="featured-info">
              <div class="featured-name">{{ book.title }}</div>
              <div class="featured-meta">{{ book.author || '佚名' }}</div>
              <div class="featured-desc">{{ truncateText(book.description || '暂无详情', 100) }}</div>
            </div>
          </div>
        </el-carousel-item>
      </el-carousel>
      <el-empty v-else description="暂无可展示图书" />
    </el-card>

    <el-card class="app-card" shadow="never">
      <template #header>
        <div class="sec-title">快速筛选</div>
      </template>
      <div class="search-row">
        <el-input
          v-model="q.keyword"
          placeholder="搜索：书名、作者、ISBN"
          clearable
          @keyup.enter="onSearch"
        />
        <el-select v-model="q.categoryId" placeholder="分类" clearable>
          <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
        </el-select>
        <el-switch v-model="q.onlyAvailable" active-text="仅看可借" inline-prompt />
        <el-button type="success" @click="onSearch">搜索</el-button>
      </div>
    </el-card>

    <section class="books-grid-wrap">
      <div class="grid-header">
        <div class="sec-title">在馆书籍</div>
        <div class="hint">点击封面查看详情</div>
      </div>

      <el-skeleton :loading="loading" animated :count="5">
        <template #default>
          <div v-if="displayBooks.length" class="books-grid">
            <article class="book-card app-card" v-for="book in displayBooks" :key="book.id" @click="goDetail(book.id)">
              <img v-if="book.coverImage" :src="book.coverImage" :alt="book.title" class="book-cover" />
              <div v-else class="book-cover placeholder">{{ shortTitle(book.title) }}</div>
              <div class="book-name" :title="book.title">{{ truncateText(book.title, 12) }}</div>
              <div class="book-extra" :title="book.author || '佚名'">{{ truncateText(book.author || '佚名', 10) }}</div>
            </article>
          </div>
          <el-empty v-else description="没有符合条件的图书" />
        </template>
      </el-skeleton>

      <div class="pager">
        <el-pagination
          layout="total, prev, pager, next, sizes"
          :total="total"
          v-model:current-page="q.page"
          v-model:page-size="q.pageSize"
          @change="load"
        />
      </div>
    </section>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { useReaderAuthStore } from '@/stores/readerAuth'
import { readerGet } from '@/api/httpReader'

type Category = { id: number; name: string }
type Book = {
  id: number
  title: string
  author?: string
  publisher?: string
  description?: string
  coverImage?: string
  availableQty: number
  status: string
}

const rAuth = useReaderAuthStore()
const router = useRouter()
const loading = ref(false)
const total = ref(0)
const rows = ref<Book[]>([])
const categories = ref<Category[]>([])

const greetingName = computed(() => rAuth.name || rAuth.cardNo || '读者')

const q = reactive({
  keyword: '',
  categoryId: undefined as number | undefined,
  subject: '',
  onlyAvailable: true,
  page: 1,
  pageSize: 20,
})

const featured = computed(() => rows.value.slice(0, 5))
const displayBooks = computed(() => {
  if (!q.onlyAvailable) return rows.value
  return rows.value.filter((b) => b.status === 'ENABLED' && b.availableQty > 0)
})

async function load() {
  loading.value = true
  try {
    const res = await readerGet<{ total: number; items: Book[] }>('/api/books', {
      keyword: q.keyword,
      categoryId: q.categoryId,
      subject: q.subject,
      status: 'ENABLED',
      page: q.page,
      pageSize: q.pageSize,
    })
    rows.value = res.items
    total.value = res.total
  } finally {
    loading.value = false
  }
}

async function loadCategories() {
  categories.value = await readerGet<Category[]>('/api/categories/all')
}

function onSearch() {
  q.page = 1
  load()
}

function goDetail(id: number) {
  router.push(`/reader/books/${id}`)
}

function shortTitle(title: string) {
  return title.slice(0, 2)
}

function truncateText(text: string, maxLen: number) {
  return text.length > maxLen ? text.slice(0, maxLen) + '...' : text
}

onMounted(async () => {
  await loadCategories()
  await load()
})
</script>

<style scoped lang="scss">
.reader-home {
  display: grid;
  gap: 12px;
}
.hero {
  background: linear-gradient(105deg, #0f172a, #0b3b2f);
  border: none;
  color: #ecfeff;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding: 16px;
}
.hero-left {
  flex: 1;
}
.hero-title {
  font-size: 18px;
  font-weight: 900;
}
.hero-sub {
  margin-top: 4px;
  font-size: 13px;
  color: rgba(236, 254, 255, 0.75);
}
.sec-title {
  font-size: 15px;
  font-weight: 900;
  color: #0f172a;
}
.featured-item {
  height: 100%;
  display: grid;
  grid-template-columns: 160px 1fr;
  gap: 14px;
  cursor: pointer;
  align-items: stretch;
  padding: 8px;
}
.featured-cover {
  width: 100%;
  height: 100%;
  object-fit: cover;
  border-radius: 10px;
}
.featured-info {
  border-radius: 10px;
  padding: 12px;
  background: linear-gradient(180deg, #f8fafc, #eef2ff);
  display: flex;
  flex-direction: column;
  justify-content: flex-start;
  gap: 6px;
}
.featured-name {
  font-size: 18px;
  font-weight: 900;
  color: #111827;
  line-height: 1.2;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}
.featured-meta {
  font-size: 12px;
  color: #475569;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.featured-desc {
  font-size: 12px;
  color: #334155;
  line-height: 1.5;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}
.search-row {
  display: grid;
  grid-template-columns: 2fr 1fr auto auto;
  gap: 10px;
  align-items: center;
}
.books-grid-wrap {
  background: linear-gradient(180deg, #ffffff, #f8fafc);
  border-radius: 12px;
  padding: 12px;
}
.grid-header {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  margin-bottom: 10px;
  gap: 10px;
}
.hint {
  color: #64748b;
  font-size: 12px;
  white-space: nowrap;
}
.books-grid {
  display: grid;
  grid-template-columns: repeat(5, minmax(0, 1fr));
  gap: 12px;
}
.book-card {
  cursor: pointer;
  border: 1px solid #e2e8f0;
  transition: transform 0.2s ease, box-shadow 0.2s ease;
  padding: 0;
  overflow: hidden;
}
.book-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 20px rgba(2, 8, 23, 0.08);
}
.book-cover {
  width: 100%;
  aspect-ratio: 3 / 4;
  object-fit: cover;
}
.placeholder {
  display: grid;
  place-items: center;
  background: linear-gradient(135deg, #bfdbfe, #86efac);
  color: #0f172a;
  font-size: 28px;
  font-weight: 900;
}
.book-name {
  padding: 8px 10px 4px;
  font-weight: 700;
  color: #0f172a;
  font-size: 13px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  line-height: 1.3;
}
.book-extra {
  padding: 0 10px 8px;
  color: #64748b;
  font-size: 11px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.pager {
  display: flex;
  justify-content: flex-end;
  margin-top: 12px;
}
@media (max-width: 1360px) {
  .books-grid {
    grid-template-columns: repeat(4, minmax(0, 1fr));
  }
}
@media (max-width: 1100px) {
  .featured-item {
    grid-template-columns: 1fr;
  }
  .search-row {
    grid-template-columns: 1fr;
  }
  .books-grid {
    grid-template-columns: repeat(3, minmax(0, 1fr));
  }
}
@media (max-width: 760px) {
  .hero {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }
  .hero-title {
    font-size: 16px;
  }
  .books-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}
@media (max-width: 520px) {
  .books-grid {
    grid-template-columns: 1fr;
  }
  .search-row {
    grid-template-columns: 1fr;
  }
}
</style>

