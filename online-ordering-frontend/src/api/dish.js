import request from '../utils/request'

export default {
  getList(params) {
    return request.get('/api/dishes', { params })
  },
  getByMerchantId(merchantId) {
    return request.get(`/api/dishes/merchant/${merchantId}`)
  },
  getById(id) {
    return request.get(`/api/dishes/${id}`)
  },
  create(data) {
    return request.post('/api/dishes', data)
  },
  update(id, data) {
    return request.put(`/api/dishes/${id}`, data)
  },
  toggleStatus(id) {
    return request.put(`/api/dishes/${id}/status`)
  },
  deleteById(id) {
    return request.delete(`/api/dishes/${id}`)
  }
}
