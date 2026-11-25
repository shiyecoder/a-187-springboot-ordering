import request from '../utils/request'

export default {
  getList(params) {
    return request.get('/api/orders', { params })
  },
  getById(id) {
    return request.get(`/api/orders/${id}`)
  },
  create(data) {
    return request.post('/api/orders', data)
  },
  pay(id, payPassword) {
    return request.put(`/api/orders/${id}/pay`, { payPassword })
  },
  accept(id) {
    return request.put(`/api/orders/${id}/accept`)
  },
  reject(id, reason) {
    return request.put(`/api/orders/${id}/reject`, { reason })
  },
  deliver(id) {
    return request.put(`/api/orders/${id}/deliver`)
  },
  complete(id) {
    return request.put(`/api/orders/${id}/complete`)
  },
  cancel(id, reason) {
    return request.put(`/api/orders/${id}/cancel`, { reason })
  },
  urge(id) {
    return request.put(`/api/orders/${id}/urge`)
  }
}
