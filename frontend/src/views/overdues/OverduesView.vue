<template>
  <el-card class="app-card" shadow="never">
    <template #header>
      <div class="hdr">
        <div class="title">逾期图书管理</div>
        <div class="actions">
          <el-input
            v-model="q.keyword"
            placeholder="读者证号/姓名/书名"
            clearable
            style="width: 260px"
            @change="load"
          />
          <el-button type="primary" @click="load">查询</el-button>
        </div>
      </div>
    </template>

    <el-table :data="rows" border>
      <el-table-column prop="readerCardNo" label="证号" width="140" />
      <el-table-column prop="readerName" label="读者姓名" width="140" />
      <el-table-column prop="bookTitle" label="书名" min-width="220" />
      <el-table-column prop="borrowTime" label="借出时间" min-width="180" />
      <el-table-column prop="dueTime" label="应还时间" min-width="180" />
      <el-table-column prop="overdueDays" label="逾期天数" width="110">
        <template #default="{ row }">
          <el-tag type="danger" effect="light">{{ row.overdueDays }}</el-tag>
        </template>
      </el-table-column>
    </el-table>

    <div class="pager">
      <el-pagination
        layout="total, prev, pager, next, sizes"
        :total="total"
        v-model:current-page="q.page"
        v-model:page-size="q.pageSize"
        @change="load"
      />
    </div>
  </el-card>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { apiGet } from '@/api/http'

type OverdueItem = {
  recordId: number
  readerId: number
  readerCardNo: string
  readerName: string
  bookId: number
  bookTitle: string
  borrowTime: string
  dueTime: string
  overdueDays: number
}

const rows = ref<OverdueItem[]>([])
const total = ref(0)
const q = reactive({ keyword: '', page: 1, pageSize: 10 })

async function load() {
  const res = await apiGet<{ total: number; items: OverdueItem[] }>('/api/overdues', q)
  rows.value = res.items
  total.value = res.total
}

onMounted(load)
</script>

<style scoped lang="scss">
.hdr {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}
.title {
  font-weight: 900;
  color: #0f172a;
}
.actions {
  display: flex;
  align-items: center;
  gap: 10px;
}
.pager {
  display: flex;
  justify-content: flex-end;
  margin-top: 12px;
}
</style>

