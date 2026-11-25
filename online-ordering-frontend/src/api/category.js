import request from '../utils/request'

export default {
  getList(params) {
    return request.get('/api/categories', { params })
  },
  getByMerchantId(merchantId) {
    return request.get(`/api/categories/merchant/${merchantId}`)
  },
  getById(id) {
    return request.get(`/api/categories/${id}`)
  },
  create(data) {
    return request.post('/api/categories', data)
  },
  update(id, data) {
    return request.put(`/api/categories/${id}`, data)
  },
  deleteById(id) {
    return request.delete(`/api/categories/${id}`)
  }
}
