import request from '../utils/request'

export default {
  getList() {
    return request.get('/api/cart')
  },
  add(data) {
    return request.post('/api/cart', data)
  },
  updateQuantity(id, quantity) {
    return request.put(`/api/cart/${id}`, { quantity })
  },
  deleteById(id) {
    return request.delete(`/api/cart/${id}`)
  },
  clear() {
    return request.delete('/api/cart/clear')
  },
  clearMerchant(merchantId) {
    return request.delete(`/api/cart/merchant/${merchantId}`)
  }
}
