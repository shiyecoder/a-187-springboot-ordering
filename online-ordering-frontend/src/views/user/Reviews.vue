<template>
  <div class="reviews-page">
    <div class="page-header">
      <div>
        <h2 class="page-title">⭐ 我的评价</h2>
        <p class="page-sub">每一条评价，都是给商家的小小鼓励 💌</p>
      </div>
    </div>

    <div v-loading="loading" class="review-list">
      <el-empty v-if="!loading && !reviews.length" description="还没有评价，去吃一顿吧 🍱" />

      <div v-for="item in reviews" :key="item.id" class="review-card dopa-card">
        <div class="review-header">
          <div class="header-left">
            <span class="merchant-pill">🏪 {{ item.merchantName || '商家' }}</span>
            <span class="order-no">#{{ item.orderNo || '-' }}</span>
          </div>
          <span class="review-time">{{ formatDateTime(item.createTime) }}</span>
        </div>

        <div class="review-body">
          <div class="rating-row">
            <el-rate v-model="item.rating" disabled :colors="['#ff4d8d','#ff4d8d','#ff4d8d']" />
            <span class="rating-label">{{ ratingText(item.rating) }}</span>
          </div>
          <p class="review-content">{{ item.content || '（暂无文字评价）' }}</p>
          <div v-if="item.images" class="review-images">
            <el-image
              v-for="(img, idx) in parseImages(item.images)"
              :key="idx"
              :src="img"
              :preview-src-list="parseImages(item.images)"
              :initial-index="idx"
              fit="cover"
              class="review-img"
            />
          </div>
        </div>

        <div v-if="item.reply" class="review-reply">
          <span class="reply-label">💬 商家回复</span>
          <span class="reply-text">{{ item.reply }}</span>
        </div>
      </div>
    </div>

    <div v-if="total > 0" class="pagination-wrap">
      <el-pagination
        v-model:current-page="pageNum"
        v-model:page-size="pageSize"
        :total="total"
        :page-sizes="[5, 10, 20]"
        layout="total, sizes, prev, pager, next"
        background
        @size-change="fetchList"
        @current-change="fetchList"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { review } from '@/api'
import { formatDateTime } from '@/utils/date'

const loading = ref(false)
const reviews = ref([])
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)

function parseImages(str) {
  if (!str) return []
  return str.split(',').filter(Boolean)
}

function ratingText(r) {
  if (r >= 5) return '超赞 🤩'
  if (r >= 4) return '满意 😋'
  if (r >= 3) return '一般 🙂'
  if (r >= 2) return '不太行 😕'
  return '差评 😣'
}

async function fetchList() {
  loading.value = true
  try {
    const res = await review.getList({ pageNum: pageNum.value, pageSize: pageSize.value })
    const d = res.data || res
    reviews.value = (d.records || d.list || []).map(r => ({ ...r, rating: r.rating || 0 }))
    total.value = d.total || 0
  } finally {
    loading.value = false
  }
}

onMounted(fetchList)
</script>

<style scoped>
.reviews-page { padding: 4px; }

.page-header {
  background: linear-gradient(135deg, #fff 0%, #fff5e6 100%);
  padding: 22px 26px;
  border-radius: 22px;
  margin-bottom: 20px;
  box-shadow: 0 8px 22px rgba(255, 217, 61, .15);
}
.page-title {
  font-size: 22px;
  font-weight: 900;
  color: #2c1f3d;
  margin: 0 0 4px;
  letter-spacing: 1px;
}
.page-sub { margin: 0; font-size: 13px; color: #b39bcb; }

.review-list { display: flex; flex-direction: column; gap: 14px; }

.review-card { padding: 18px 22px !important; }

.review-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-bottom: 12px;
  border-bottom: 2px dashed #ffe4ee;
  flex-wrap: wrap;
  gap: 8px;
}
.header-left { display: flex; align-items: center; gap: 10px; }
.merchant-pill {
  background: linear-gradient(135deg, #ff4d8d, #ff6b9d);
  color: #fff;
  padding: 4px 14px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 800;
}
.order-no {
  font-size: 12px;
  color: #b39bcb;
  font-weight: 600;
}
.review-time {
  font-size: 12px;
  color: #c0c4cc;
}

.review-body { padding: 14px 0 4px; }
.rating-row {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 10px;
}
.rating-label {
  font-size: 13px;
  font-weight: 700;
  color: #ff4d8d;
}
.review-content {
  font-size: 14px;
  color: #2c1f3d;
  margin: 8px 0;
  line-height: 1.7;
}

.review-images {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
  margin-top: 12px;
}
.review-img {
  width: 90px;
  height: 90px;
  border-radius: 14px;
  overflow: hidden;
  cursor: pointer;
  box-shadow: 0 4px 10px rgba(255, 77, 141, .15);
}

.review-reply {
  margin-top: 14px;
  background: linear-gradient(135deg, #e0fff5, #f0fff8);
  padding: 12px 16px;
  border-radius: 14px;
  border-left: 4px solid #00d9a3;
  font-size: 13px;
}
.reply-label {
  color: #00b88a;
  font-weight: 800;
  margin-right: 8px;
}
.reply-text { color: #2c1f3d; }

.pagination-wrap {
  display: flex;
  justify-content: center;
  padding: 24px 0;
}
.pagination-wrap :deep(.el-pagination.is-background .el-pager li.is-active) {
  background: linear-gradient(135deg, #ff4d8d, #ff6b9d);
}
</style>
