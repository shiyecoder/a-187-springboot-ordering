<template>
  <div class="favorites-page">
    <div class="page-header">
      <div>
        <h2 class="page-title">❤️ 我的收藏</h2>
        <p class="page-sub">这些是你最爱的味道～随时再来一份！</p>
      </div>
    </div>

    <div v-loading="loading" class="favorites-content">
      <el-empty v-if="!loading && !favorites.length" description="还没有收藏，去发现喜欢的店家吧 🍜" />

      <div class="fav-grid">
        <div v-for="item in favorites" :key="item.id" class="fav-card dopa-card">
          <div class="fav-img" @click="goMerchant(item.merchantId)">
            <img v-if="item.storeLogo" :src="item.storeLogo" :alt="item.storeName" />
            <div v-else class="img-fallback">🍽️</div>
            <span class="heart-badge">❤️</span>
          </div>
          <div class="fav-info">
            <h3 class="fav-name" :title="item.storeName">{{ item.storeName }}</h3>
            <div class="fav-rating">
              <el-rate v-model="item.rating" disabled :colors="['#ff4d8d','#ff4d8d','#ff4d8d']" />
              <span class="rating-num">{{ (item.rating || 0).toFixed(1) }}</span>
            </div>
            <div class="fav-actions">
              <button class="enter-btn" @click="goMerchant(item.merchantId)">🚀 进入店铺</button>
              <button class="remove-btn" @click="handleRemove(item)" title="取消收藏">×</button>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { favorite } from '@/api'

const router = useRouter()
const loading = ref(false)
const favorites = ref([])

async function fetchList() {
  loading.value = true
  try {
    const res = await favorite.getList()
    favorites.value = (res.data || []).map(f => ({ ...f, rating: f.rating || 0 }))
  } finally {
    loading.value = false
  }
}

function goMerchant(merchantId) {
  router.push(`/user/merchant/${merchantId}`)
}

async function handleRemove(item) {
  await ElMessageBox.confirm(`确定取消收藏 "${item.storeName}" 吗？`, '提示', { type: 'warning' })
  await favorite.deleteById(item.id)
  ElMessage.success('已取消收藏 💔')
  fetchList()
}

onMounted(fetchList)
</script>

<style scoped>
.favorites-page { padding: 4px; }

.page-header {
  background: linear-gradient(135deg, #fff 0%, #ffe4ee 100%);
  padding: 22px 26px;
  border-radius: 22px;
  margin-bottom: 20px;
  box-shadow: 0 8px 22px rgba(255, 77, 141, .12);
}
.page-title {
  font-size: 22px;
  font-weight: 900;
  color: #2c1f3d;
  margin: 0 0 4px;
  letter-spacing: 1px;
}
.page-sub { margin: 0; font-size: 13px; color: #b39bcb; }

.fav-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(220px, 1fr));
  gap: 18px;
}

.fav-card {
  padding: 0 !important;
  overflow: hidden;
  transition: all .25s;
  cursor: default;
}
.fav-card:hover {
  transform: translateY(-6px);
  box-shadow: 0 16px 32px rgba(255, 77, 141, .25) !important;
}

.fav-img {
  position: relative;
  height: 160px;
  background: linear-gradient(135deg, #ffe4ee, #fff5f9);
  display: flex; align-items: center; justify-content: center;
  cursor: pointer;
  overflow: hidden;
}
.fav-img img {
  width: 100%; height: 100%;
  object-fit: cover;
  transition: transform .3s;
}
.fav-card:hover .fav-img img { transform: scale(1.08); }
.img-fallback { font-size: 56px; }
.heart-badge {
  position: absolute;
  top: 10px; right: 10px;
  background: rgba(255,255,255,.95);
  width: 34px; height: 34px;
  border-radius: 50%;
  display: flex; align-items: center; justify-content: center;
  font-size: 16px;
  box-shadow: 0 4px 10px rgba(0,0,0,.15);
}

.fav-info { padding: 14px 16px 16px; }
.fav-name {
  font-size: 16px;
  font-weight: 800;
  color: #2c1f3d;
  margin: 0 0 8px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.fav-rating {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-bottom: 12px;
}
.rating-num {
  font-size: 13px;
  color: #ff4d8d;
  font-weight: 700;
}

.fav-actions {
  display: flex;
  gap: 8px;
  align-items: center;
}
.enter-btn {
  flex: 1;
  background: linear-gradient(135deg, #ff4d8d, #ff6b9d);
  color: #fff;
  border: none;
  padding: 9px 0;
  border-radius: 999px;
  font-weight: 800;
  font-size: 13px;
  cursor: pointer;
  letter-spacing: .5px;
  box-shadow: 0 4px 10px rgba(255, 77, 141, .3);
  transition: transform .15s;
}
.enter-btn:hover { transform: translateY(-1px); }

.remove-btn {
  width: 32px; height: 32px;
  border: 2px solid #ff4d8d;
  background: #fff;
  color: #ff4d8d;
  border-radius: 50%;
  font-size: 18px;
  font-weight: 900;
  line-height: 1;
  cursor: pointer;
  transition: all .15s;
  flex-shrink: 0;
}
.remove-btn:hover {
  background: #ff4d8d;
  color: #fff;
  transform: rotate(90deg);
}
</style>
