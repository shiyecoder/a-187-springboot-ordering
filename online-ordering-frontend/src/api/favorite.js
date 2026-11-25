import request from '../utils/request'

export default {
  getList() {
    return request.get('/api/favorites')
  },
  check(merchantId) {
    return request.get(`/api/favorites/check/${merchantId}`)
  },
  toggle(merchantId) {
    return request.post(`/api/favorites/toggle/${merchantId}`)
  },
  deleteById(id) {
    return request.delete(`/api/favorites/${id}`)
  }
}
