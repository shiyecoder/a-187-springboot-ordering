<template>
  <div class="home-page">
    <!-- 顶部 Hero 区：搜索 + 轮播 -->
    <section class="hero">
      <div class="hero-left">
        <div class="hello-tag">🎉 今日推荐</div>
        <h1 class="hero-title">饿了？<br/>来点<span class="grad-pink">甜甜的</span>外卖吧</h1>
        <p class="hero-desc">秒速下单 · 极速配送 · 满分美味，让多巴胺立刻上头！</p>
        <div class="search-box">
          <el-input
            v-model="searchName"
            placeholder="🔍 想吃点什么？例如：奶茶、火锅、早餐..."
            size="large"
            clearable
            @keyup.enter="handleSearch"
          />
          <el-button type="primary" size="large" class="search-btn" @click="handleSearch">
            搜索
          </el-button>
        </div>
        <div class="quick-tags">
          <span v-for="t in quickTags" :key="t" class="quick-tag" @click="quickSearch(t)">
            {{ t }}
          </span>
        </div>
      </div>
      <div class="hero-right">
        <el-carousel
          v-if="carouselItems.length"
          height="320px"
          indicator-position="outside"
          :interval="4500"
          arrow="hover"
          class="hero-carousel"
        >
          <el-carousel-item v-for="item in carouselItems" :key="item.id">
            <div class="carousel-card">
              <img v-if="item.image" :src="item.image" :alt="item.title" class="carousel-img"/>
              <div class="carousel-mask">
                <span class="carousel-badge">📢 {{ item.type === 1 ? '系统公告' : '活动公告' }}</span>
                <h3 class="carousel-title">{{ item.title }}</h3>
                <p class="carousel-desc">{{ item.content }}</p>
              </div>
            </div>
          </el-carousel-item>
        </el-carousel>
        <div v-else class="hero-empty">
          <div class="empty-emoji">🍩</div>
          <p>暂无活动公告，先去逛逛美食吧～</p>
        </div>
      </div>
    </section>

    <!-- 分类条带 -->
    <section class="category-bar">
      <div v-for="c in categories" :key="c.label" class="category-item" @click="quickSearch(c.label)">
        <div class="cat-emoji">{{ c.emoji }}</div>
        <div class="cat-label">{{ c.label }}</div>
      </div>
    </section>

    <!-- 商家网格 -->
    <section class="merchant-section" v-loading="loading">
      <h2 class="dopa-section-title">🍴 附近的店铺</h2>
      <el-empty v-if="!loading && !merchants.length" description="还没有营业的商家哦～" />
      <div class="merchant-grid">
        <div
          v-for="(item, idx) in merchants"
          :key="item.id"
          class="merchant-card"
          :style="{ '--accent': accentColor(idx) }"
          @click="goMerchant(item.id)"
        >
          <div class="merchant-cover">
            <img v-if="item.storeLogo" :src="item.storeLogo" :alt="item.storeName"/>
            <div v-else class="cover-fallback">🍽️</div>
            <span class="rating-badge">⭐ {{ (item.rating || 0).toFixed(1) }}</span>
            <span v-if="item.monthlySales > 100" class="hot-badge">🔥 热销</span>
          </div>
          <div class="merchant-body">
            <h3 class="store-name">{{ item.storeName }}</h3>
            <p class="store-desc" :title="item.description">
              {{ item.description || '美味来袭，来尝鲜吧～' }}
            </p>
            <div class="meta-row">
              <span class="meta-pill">月售 {{ item.monthlySales || 0 }}</span>
              <span class="meta-pill mint">配送 ¥{{ item.deliveryFee || 0 }}</span>
              <span class="meta-pill yellow">起送 ¥{{ item.minPrice || 0 }}</span>
            </div>
            <div class="address" :title="item.address">
              📍 {{ item.address || '地址未填' }}
            </div>
            <button class="enter-btn" @click.stop="goMerchant(item.id)">立刻进店 →</button>
          </div>
        </div>
      </div>

      <div v-if="total > 0" class="pagination-wrap">
        <el-pagination
          v-model:current-page="pageNum"
          v-model:page-size="pageSize"
          :total="total"
          :page-sizes="[8, 12, 16, 24]"
          layout="total, sizes, prev, pager, next, jumper"
          background
          @size-change="fetchMerchants"
          @current-change="fetchMerchants"
        />
      </div>
    </section>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { merchant, announcement } from '@/api'

const router = useRouter()
const searchName = ref('')
const announcements = ref([])
const merchants = ref([])
const loading = ref(false)
const pageNum = ref(1)
const pageSize = ref(12)
const total = ref(0)

const quickTags = ['🍔 汉堡', '🍕 披萨', '🍜 拉面', '🍣 寿司', '🥤 奶茶', '🍰 甜品']
const categories = [
  { emoji: '🍚', label: '快餐' },
  { emoji: '🍜', label: '面食' },
  { emoji: '🍔', label: '汉堡' },
  { emoji: '🍱', label: '日料' },
  { emoji: '🍕', label: '披萨' },
  { emoji: '🥗', label: '轻食' },
  { emoji: '🍰', label: '甜品' },
  { emoji: '🥤', label: '饮品' },
  { emoji: '🍢', label: '小吃' },
  { emoji: '🍲', label: '汤品' }
]

// 只展示带封面的轮播图，没有封面则用前 5 条公告
const carouselItems = computed(() => {
  const withImage = announcements.value.filter(a => a.image)
  if (withImage.length) return withImage
  return announcements.value.slice(0, 5)
})

const accentColors = ['#ff4d8d', '#00d9a3', '#4dabff', '#ffd93d', '#ff6b9d', '#7fc8ff']
function accentColor(i) {
  return accentColors[i % accentColors.length]
}

async function fetchAnnouncements() {
  try {
    const res = await announcement.getPublished()
    announcements.value = res.data || []
  } catch { /* 忽略 */ }
}

async function fetchMerchants() {
  loading.value = true
  try {
    const res = await merchant.getList({
      status: 1,
      pageNum: pageNum.value,
      pageSize: pageSize.value,
      storeName: searchName.value || undefined
    })
    const d = res.data || res
    merchants.value = (d.records || d.list || []).map(m => ({
      ...m,
      rating: m.rating || 0
    }))
    total.value = d.total || 0
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  pageNum.value = 1
  fetchMerchants()
}

function quickSearch(label) {
  // 去掉 emoji 取文字
  searchName.value = label.replace(/[\p{Emoji_Presentation}\p{Extended_Pictographic}\s]/gu, '')
  handleSearch()
}

function goMerchant(id) {
  router.push(`/user/merchant/${id}`)
}

onMounted(() => {
  fetchAnnouncements()
  fetchMerchants()
})
</script>

<style scoped>
.home-page { padding-bottom: 32px; }

/* ============ Hero ============ */
.hero {
  display: grid;
  grid-template-columns: 1.05fr 1fr;
  gap: 24px;
  background: linear-gradient(135deg, #ffe4ee 0%, #fff8d6 50%, #d4faec 100%);
  border-radius: 28px;
  padding: 36px;
  box-shadow: 0 20px 50px rgba(255, 77, 141, 0.18);
  margin-bottom: 28px;
  position: relative;
  overflow: hidden;
}
.hero::before {
  content: "🍓";
  position: absolute;
  top: -20px; right: -20px;
  font-size: 180px;
  opacity: .12;
  transform: rotate(15deg);
  pointer-events: none;
}

.hello-tag {
  display: inline-block;
  background: #fff;
  color: #ff4d8d;
  padding: 6px 14px;
  border-radius: 999px;
  font-weight: 800;
  font-size: 13px;
  box-shadow: 0 4px 12px rgba(255, 77, 141, .2);
  margin-bottom: 16px;
}
.hero-title {
  font-size: 40px;
  font-weight: 900;
  line-height: 1.2;
  color: #2c1f3d;
  margin: 0 0 12px;
  letter-spacing: 1px;
}
.grad-pink {
  background: linear-gradient(135deg, #ff4d8d, #ff6b9d 50%, #00d9a3);
  -webkit-background-clip: text;
  background-clip: text;
  color: transparent;
}
.hero-desc {
  font-size: 15px;
  color: #6b5d7c;
  margin: 0 0 22px;
  font-weight: 600;
}
.search-box {
  display: flex;
  gap: 10px;
  background: #fff;
  border-radius: 999px;
  padding: 6px;
  box-shadow: 0 8px 24px rgba(255, 77, 141, .15);
}
.search-box :deep(.el-input__wrapper) {
  background: transparent !important;
  box-shadow: none !important;
  border-radius: 999px !important;
}
.search-btn {
  padding: 0 26px !important;
  height: 40px !important;
}
.quick-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-top: 16px;
}
.quick-tag {
  background: #fff;
  color: #ff4d8d;
  padding: 6px 14px;
  border-radius: 999px;
  font-size: 13px;
  font-weight: 700;
  cursor: pointer;
  transition: all .2s;
  box-shadow: 0 2px 8px rgba(0,0,0,.05);
}
.quick-tag:hover {
  background: #ff4d8d;
  color: #fff;
  transform: translateY(-2px);
}

/* hero 右侧轮播 */
.hero-right {
  display: flex;
  align-items: center;
}
.hero-carousel {
  width: 100%;
  border-radius: 22px;
  overflow: hidden;
  box-shadow: 0 14px 36px rgba(0, 0, 0, .12);
}
.carousel-card {
  position: relative;
  width: 100%;
  height: 100%;
  background: linear-gradient(135deg, #ff6b9d 0%, #ff4d8d 50%, #00d9a3 100%);
}
.carousel-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}
.carousel-mask {
  position: absolute;
  inset: 0;
  background: linear-gradient(180deg, rgba(0,0,0,0) 30%, rgba(0,0,0,.7) 100%);
  display: flex;
  flex-direction: column;
  justify-content: flex-end;
  padding: 22px;
  color: #fff;
}
.carousel-badge {
  align-self: flex-start;
  background: rgba(255,255,255,.25);
  padding: 4px 12px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 700;
  backdrop-filter: blur(10px);
  margin-bottom: 8px;
}
.carousel-title {
  font-size: 22px;
  font-weight: 900;
  margin: 0 0 6px;
  text-shadow: 0 2px 8px rgba(0,0,0,.4);
}
.carousel-desc {
  font-size: 13px;
  margin: 0;
  opacity: .92;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}
.hero-empty {
  width: 100%;
  height: 320px;
  background: #fff;
  border-radius: 22px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #b39bcb;
  font-weight: 700;
  gap: 12px;
}
.empty-emoji { font-size: 64px; }

/* ============ 分类条带 ============ */
.category-bar {
  display: grid;
  grid-template-columns: repeat(10, 1fr);
  gap: 12px;
  background: #fff;
  border-radius: 20px;
  padding: 18px;
  box-shadow: 0 8px 24px rgba(255, 77, 141, .1);
  margin-bottom: 28px;
}
.category-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
  cursor: pointer;
  padding: 8px 4px;
  border-radius: 14px;
  transition: all .2s;
}
.category-item:hover {
  background: #ffe4ee;
  transform: translateY(-3px);
}
.cat-emoji {
  font-size: 32px;
  filter: drop-shadow(0 4px 8px rgba(0,0,0,.1));
}
.cat-label {
  font-size: 13px;
  font-weight: 700;
  color: #2c1f3d;
}

/* ============ 商家网格 ============ */
.merchant-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(260px, 1fr));
  gap: 20px;
}
.merchant-card {
  background: #fff;
  border-radius: 22px;
  overflow: hidden;
  cursor: pointer;
  box-shadow: 0 8px 24px rgba(0, 0, 0, .06);
  transition: all .25s ease;
  border: 3px solid #fff;
  position: relative;
}
.merchant-card:hover {
  transform: translateY(-6px) rotate(-.4deg);
  box-shadow: 0 18px 36px rgba(255, 77, 141, .2);
  border-color: var(--accent);
}
.merchant-cover {
  height: 160px;
  background: linear-gradient(135deg, var(--accent), #fff);
  position: relative;
  overflow: hidden;
}
.merchant-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}
.cover-fallback {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 64px;
}
.rating-badge {
  position: absolute;
  top: 10px;
  right: 10px;
  background: rgba(0,0,0,.65);
  color: #ffd93d;
  padding: 4px 10px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 800;
  backdrop-filter: blur(6px);
}
.hot-badge {
  position: absolute;
  top: 10px;
  left: 10px;
  background: linear-gradient(135deg, #ff4d8d, #ff6b9d);
  color: #fff;
  padding: 4px 10px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 800;
  box-shadow: 0 4px 10px rgba(255, 77, 141, .4);
}
.merchant-body { padding: 16px 18px 18px; }
.store-name {
  font-size: 17px;
  font-weight: 800;
  color: #2c1f3d;
  margin: 0 0 4px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.store-desc {
  font-size: 13px;
  color: #6b5d7c;
  margin: 0 0 12px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.meta-row {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  margin-bottom: 10px;
}
.meta-pill {
  padding: 3px 10px;
  border-radius: 999px;
  font-size: 11px;
  font-weight: 700;
  background: #ffe4ee;
  color: #ff4d8d;
}
.meta-pill.mint   { background: #d4faec; color: #00b88a; }
.meta-pill.yellow { background: #fff8d6; color: #b88600; }
.address {
  font-size: 12px;
  color: #909399;
  margin-bottom: 14px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.enter-btn {
  width: 100%;
  border: none;
  cursor: pointer;
  background: linear-gradient(135deg, var(--accent), #ff6b9d);
  color: #fff;
  font-weight: 800;
  font-size: 14px;
  padding: 10px 0;
  border-radius: 999px;
  letter-spacing: .5px;
  box-shadow: 0 6px 14px rgba(0, 0, 0, .12);
  transition: all .2s;
}
.enter-btn:hover {
  transform: scale(1.03);
  box-shadow: 0 10px 20px rgba(0, 0, 0, .18);
}

.pagination-wrap {
  display: flex;
  justify-content: center;
  margin-top: 24px;
}

/* ============ 响应式 ============ */
@media (max-width: 960px) {
  .hero { grid-template-columns: 1fr; }
  .hero-title { font-size: 30px; }
  .category-bar { grid-template-columns: repeat(5, 1fr); }
}
@media (max-width: 480px) {
  .category-bar { grid-template-columns: repeat(4, 1fr); }
  .hero-title { font-size: 24px; }
}
</style>
