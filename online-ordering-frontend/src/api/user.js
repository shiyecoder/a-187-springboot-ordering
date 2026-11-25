import request from '../utils/request'

export default {
  getList(params) {
    return request.get('/api/users', { params })
  },
  getById(id) {
    return request.get(`/api/users/${id}`)
  },
  create(data) {
    return request.post('/api/users', data)
  },
  update(id, data) {
    return request.put(`/api/users/${id}`, data)
  },
  toggleStatus(id) {
    return request.put(`/api/users/${id}/status`)
  },
  deleteById(id) {
    return request.delete(`/api/users/${id}`)
  }
}
