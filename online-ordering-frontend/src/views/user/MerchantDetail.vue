<template>
  <div v-loading="loading" class="merchant-detail-page">
    <!-- 商家横幅 -->
    <div class="banner dopa-card">
      <div class="banner-bg"></div>
      <div class="banner-inner">
        <div class="banner-logo">
          <img v-if="info.storeLogo" :src="info.storeLogo" :alt="info.storeName"/>
          <div v-else class="logo-fallback">🍽️</div>
        </div>
        <div class="banner-info">
          <div class="banner-top">
            <h2 class="banner-name">{{ info.storeName }}</h2>
            <button
              class="fav-btn"
              :class="{ active: isFavorited }"
              @click="handleToggleFavorite"
              :title="isFavorited ? '取消收藏' : '加入收藏'"
            >
              {{ isFavorited ? '⭐' : '☆' }}
            </button>
          </div>
          <p class="banner-desc">{{ info.description || '美味来袭，欢迎光临～' }}</p>
          <div class="banner-meta">
            <span class="meta-pill">⭐ {{ (info.rating || 0).toFixed(1) }}</span>
            <span class="meta-pill mint">月售 {{ info.monthlySales || 0 }}</span>
            <span class="meta-pill yellow">配送 ¥{{ info.deliveryFee || 0 }}</span>
            <span class="meta-pill blue">起送 ¥{{ info.minPrice || 0 }}</span>
          </div>
          <div class="banner-extra">
            <span v-if="info.businessHours">⏰ {{ info.businessHours }}</span>
            <span v-if="info.phone">📞 {{ info.phone }}</span>
            <span v-if="info.address">📍 {{ info.address }}</span>
          </div>
        </div>
      </div>
    </div>

    <div class="main-area">
      <aside class="category-sidebar">
        <div
          :class="['category-item', { active: activeCategory === 0 }]"
          @click="activeCategory = 0"
        >
          🍽️ 全部
        </div>
        <div
          v-for="cat in categories"
          :key="cat.id"
          :class="['category-item', { active: activeCategory === cat.id }]"
          @click="activeCategory = cat.id"
        >
          {{ cat.categoryName }}
        </div>
      </aside>

      <section class="dish-list">
        <el-empty v-if="!filteredDishes.length" description="暂无菜品" />
        <div v-for="item in filteredDishes" :key="item.id" class="dish-item">
          <div class="dish-img">
            <img v-if="item.image" :src="item.image" :alt="item.dishName"/>
            <div v-else class="img-fallback">🍱</div>
          </div>
          <div class="dish-info">
            <div class="dish-name">{{ item.dishName }}</div>
            <div class="dish-desc" :title="item.description">{{ item.description || '一道精心准备的美味～' }}</div>
            <div class="dish-stats" v-if="item.sales">销量 {{ item.sales }}</div>
            <div class="dish-price-row">
              <span class="dish-price">¥{{ Number(item.price).toFixed(2) }}</span>
              <span v-if="item.originalPrice && item.originalPrice !== item.price" class="dish-original">
                ¥{{ Number(item.originalPrice).toFixed(2) }}
              </span>
            </div>
          </div>
          <div class="dish-action">
            <span v-if="item.status !== 1" class="off-tag">已下架</span>
            <template v-else>
              <button
                v-if="getCartQty(item.id) > 0"
                class="qty-btn minus"
                @click="changeQty(item, -1)"
              >−</button>
              <span v-if="getCartQty(item.id) > 0" class="qty-num">{{ getCartQty(item.id) }}</span>
              <button class="qty-btn plus" @click="changeQty(item, 1)">+</button>
            </template>
          </div>
        </div>
      </section>
    </div>

    <transition name="float-cart">
      <div v-if="cartCount > 0" class="floating-cart">
        <div class="cart-info">
          <span class="cart-emoji">🛒</span>
          <div class="cart-text">
            <div>{{ cartCount }} 件商品 · 配送 ¥{{ Number(info.deliveryFee || 0).toFixed(2) }}</div>
            <div class="cart-total">¥{{ cartTotal.toFixed(2) }}</div>
          </div>
        </div>
        <button
          class="go-cart-btn"
          :class="{ disabled: !canCheckout }"
          @click="onGoCart"
        >
          {{ canCheckout ? '🚀 去结算' : `差 ¥${(Number(info.minPrice || 0) - cartTotal).toFixed(2)} 起送` }}
        </button>
      </div>
    </transition>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { merchant, category, dish, cart, favorite } from '@/api'

const route = useRoute()
const router = useRouter()
const merchantId = route.params.id

const loading = ref(false)
const info = reactive({})
const categories = ref([])
const dishes = ref([])
const activeCategory = ref(0)
const isFavorited = ref(false)

// 后端购物车数据：{ dishId: { id, quantity } }
const cartItems = reactive({})

function getCartQty(dishId) { return cartItems[dishId]?.quantity || 0 }

async function changeQty(item, delta) {
  const cur = getCartQty(item.id)
  const next = cur + delta
  if (next < 0) return
  try {
    if (cur === 0 && delta > 0) {
      // 新增
      await cart.add({ merchantId: Number(merchantId), dishId: item.id, quantity: 1 })
    } else if (next === 0) {
      await cart.deleteById(cartItems[item.id].id)
      delete cartItems[item.id]
      return
    } else {
      await cart.updateQuantity(cartItems[item.id].id, next)
    }
    await syncCart()
  } catch { /* 错误已提示 */ }
}

async function syncCart() {
  try {
    const res = await cart.getList()
    const list = res.data || []
    // 仅保留当前商家
    Object.keys(cartItems).forEach(k => delete cartItems[k])
    for (const c of list) {
      if (Number(c.merchantId) === Number(merchantId)) {
        cartItems[c.dishId] = { id: c.id, quantity: c.quantity }
      }
    }
  } catch { /* 忽略 */ }
}

const cartCount = computed(() =>
  Object.values(cartItems).reduce((s, v) => s + (v.quantity || 0), 0)
)
const cartTotal = computed(() => {
  let sum = 0
  for (const d of dishes.value) {
    const q = cartItems[d.id]?.quantity
    if (q) sum += Number(d.price) * q
  }
  return sum
})

const filteredDishes = computed(() => {
  if (activeCategory.value === 0) return dishes.value
  return dishes.value.filter(d => d.categoryId === activeCategory.value)
})

const canCheckout = computed(() => cartTotal.value >= Number(info.minPrice || 0))

function onGoCart() {
  if (!canCheckout.value) {
    ElMessage.warning(`未达起送价 ¥${Number(info.minPrice || 0).toFixed(2)}`)
    return
  }
  router.push('/user/cart')
}

async function handleToggleFavorite() {
  try {
    await favorite.toggle(merchantId)
    isFavorited.value = !isFavorited.value
    ElMessage.success(isFavorited.value ? '已收藏 ❤️' : '已取消收藏')
  } catch { /* 忽略 */ }
}

async function fetchData() {
  loading.value = true
  try {
    const [merchantRes, catRes, dishRes] = await Promise.all([
      merchant.getById(merchantId),
      category.getByMerchantId(merchantId),
      dish.getByMerchantId(merchantId)
    ])
    Object.assign(info, merchantRes.data || {})
    info.rating = info.rating || 0
    categories.value = catRes.data || []
    dishes.value = dishRes.data || []
    try {
      const favRes = await favorite.check(merchantId)
      isFavorited.value = !!(favRes.data)
    } catch { isFavorited.value = false }
    await syncCart()
  } finally {
    loading.value = false
  }
}

onMounted(fetchData)
</script>

<style scoped>
.merchant-detail-page { padding-bottom: 100px; }

/* ===== 横幅 ===== */
.banner {
  padding: 0 !important;
  overflow: hidden;
  margin-bottom: 18px;
  position: relative;
}
.banner-bg {
  position: absolute;
  inset: 0;
  background: linear-gradient(135deg, #ff4d8d 0%, #ff6b9d 50%, #00d9a3 100%);
  opacity: .9;
}
.banner-bg::after {
  content: "🌟";
  position: absolute;
  font-size: 220px;
  right: -40px;
  bottom: -60px;
  opacity: .15;
  transform: rotate(-15deg);
}
.banner-inner {
  position: relative;
  z-index: 1;
  display: flex;
  gap: 24px;
  padding: 24px 28px;
  color: #fff;
  align-items: center;
}
.banner-logo {
  width: 140px; height: 140px;
  flex-shrink: 0;
  border-radius: 22px;
  overflow: hidden;
  border: 5px solid #fff;
  box-shadow: 0 14px 30px rgba(0,0,0,.25);
  background: #fff;
}
.banner-logo img { width: 100%; height: 100%; object-fit: cover; }
.logo-fallback {
  width: 100%; height: 100%;
  display: flex; align-items: center; justify-content: center;
  font-size: 64px;
}

.banner-info { flex: 1; min-width: 0; }
.banner-top {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 12px;
}
.banner-name {
  font-size: 26px;
  font-weight: 900;
  margin: 0 0 6px;
  letter-spacing: 1px;
}
.fav-btn {
  background: #fff;
  color: #ffd93d;
  width: 44px;
  height: 44px;
  border: none;
  border-radius: 50%;
  font-size: 24px;
  cursor: pointer;
  box-shadow: 0 4px 12px rgba(0,0,0,.15);
  transition: all .2s;
}
.fav-btn.active {
  background: #ffd93d;
  color: #fff;
  transform: scale(1.05);
}
.banner-desc {
  font-size: 13px;
  opacity: .9;
  margin: 0 0 12px;
}
.banner-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 10px;
}
.meta-pill {
  background: rgba(255,255,255,.25);
  color: #fff;
  font-size: 12px;
  font-weight: 700;
  padding: 4px 12px;
  border-radius: 999px;
  backdrop-filter: blur(10px);
}
.banner-extra {
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
  font-size: 13px;
  opacity: .9;
}

/* ===== 主体 ===== */
.main-area {
  display: flex;
  gap: 16px;
  align-items: flex-start;
}

.category-sidebar {
  width: 160px;
  flex-shrink: 0;
  background: #fff;
  border-radius: 18px;
  padding: 8px;
  position: sticky;
  top: 90px;
  box-shadow: 0 8px 24px rgba(255, 77, 141, .08);
}
.category-item {
  padding: 12px 14px;
  font-size: 13px;
  font-weight: 700;
  color: #6b5d7c;
  cursor: pointer;
  border-radius: 12px;
  margin-bottom: 4px;
  transition: all .15s;
}
.category-item:hover {
  background: #ffe4ee;
  color: #ff4d8d;
}
.category-item.active {
  background: linear-gradient(135deg, #ff4d8d, #ff6b9d);
  color: #fff;
  box-shadow: 0 4px 12px rgba(255, 77, 141, .3);
}

.dish-list {
  flex: 1;
  background: #fff;
  border-radius: 22px;
  padding: 14px 22px;
  box-shadow: 0 8px 24px rgba(255, 77, 141, .08);
}
.dish-item {
  display: flex;
  gap: 16px;
  padding: 16px 0;
  border-bottom: 1px dashed #ffe4ee;
  align-items: center;
}
.dish-item:last-child { border-bottom: none; }
.dish-img {
  width: 96px; height: 96px;
  flex-shrink: 0;
  border-radius: 18px;
  overflow: hidden;
  background: #ffe4ee;
  display: flex; align-items: center; justify-content: center;
}
.dish-img img { width: 100%; height: 100%; object-fit: cover; }
.img-fallback { font-size: 40px; }

.dish-info { flex: 1; min-width: 0; }
.dish-name {
  font-size: 16px;
  font-weight: 800;
  color: #2c1f3d;
  margin-bottom: 4px;
}
.dish-desc {
  font-size: 12px;
  color: #909399;
  margin-bottom: 6px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.dish-stats { font-size: 12px; color: #b39bcb; margin-bottom: 6px; }
.dish-price-row { display: flex; align-items: baseline; gap: 8px; }
.dish-price { font-size: 20px; font-weight: 900; color: #ff4d8d; }
.dish-original {
  font-size: 13px;
  color: #c0c4cc;
  text-decoration: line-through;
}

.dish-action {
  flex-shrink: 0;
  display: flex;
  align-items: center;
  gap: 8px;
}
.off-tag {
  padding: 4px 10px;
  border-radius: 999px;
  background: #f0f0f0;
  color: #909399;
  font-size: 12px;
  font-weight: 700;
}
.qty-btn {
  width: 32px; height: 32px;
  border: none;
  border-radius: 50%;
  cursor: pointer;
  font-size: 18px;
  font-weight: 900;
  transition: all .15s;
}
.qty-btn.plus {
  background: linear-gradient(135deg, #ff4d8d, #ff6b9d);
  color: #fff;
  box-shadow: 0 4px 10px rgba(255, 77, 141, .35);
}
.qty-btn.plus:hover { transform: scale(1.1); }
.qty-btn.minus {
  background: #fff;
  color: #ff4d8d;
  border: 2px solid #ff4d8d;
}
.qty-num {
  font-size: 16px;
  font-weight: 800;
  color: #2c1f3d;
  min-width: 22px;
  text-align: center;
}

/* 浮动购物车 */
.floating-cart {
  position: fixed;
  bottom: 20px;
  left: 50%;
  transform: translateX(-50%);
  width: calc(100% - 32px);
  max-width: 600px;
  background: #fff;
  border-radius: 999px;
  padding: 8px 8px 8px 22px;
  box-shadow: 0 14px 36px rgba(255, 77, 141, .35);
  border: 3px solid #ffe4ee;
  display: flex;
  align-items: center;
  justify-content: space-between;
  z-index: 99;
}
.cart-info {
  display: flex;
  align-items: center;
  gap: 12px;
}
.cart-emoji {
  font-size: 28px;
  background: linear-gradient(135deg, #ff4d8d, #ff6b9d);
  padding: 8px;
  border-radius: 50%;
  color: #fff;
}
.cart-text { font-size: 12px; color: #6b5d7c; line-height: 1.3; font-weight: 600; }
.cart-total { font-size: 18px; font-weight: 900; color: #ff4d8d; }

.go-cart-btn {
  background: linear-gradient(135deg, #ff4d8d, #ff6b9d);
  color: #fff;
  border: none;
  padding: 12px 28px;
  border-radius: 999px;
  font-weight: 800;
  font-size: 14px;
  cursor: pointer;
  letter-spacing: 1px;
  box-shadow: 0 6px 14px rgba(255, 77, 141, .35);
  transition: transform .2s;
}
.go-cart-btn:hover { transform: scale(1.05); }
.go-cart-btn.disabled {
  background: linear-gradient(135deg, #c0c4cc, #909399);
  box-shadow: none;
  cursor: not-allowed;
  font-size: 13px;
  padding: 12px 18px;
}
.go-cart-btn.disabled:hover { transform: none; }

.float-cart-enter-active, .float-cart-leave-active { transition: all .3s ease; }
.float-cart-enter-from, .float-cart-leave-to { opacity: 0; transform: translate(-50%, 20px); }

@media (max-width: 760px) {
  .main-area { flex-direction: column; }
  .category-sidebar {
    width: 100%;
    position: static;
    display: flex;
    overflow-x: auto;
    flex-wrap: nowrap;
    gap: 6px;
  }
  .category-item { white-space: nowrap; flex-shrink: 0; }
}
</style>
