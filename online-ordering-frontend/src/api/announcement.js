import request from '../utils/request'

export default {
  getList(params) {
    return request.get('/api/announcements', { params })
  },
  getPublished() {
    return request.get('/api/announcements/published')
  },
  getById(id) {
    return request.get(`/api/announcements/${id}`)
  },
  create(data) {
    return request.post('/api/announcements', data)
  },
  update(id, data) {
    return request.put(`/api/announcements/${id}`, data)
  },
  deleteById(id) {
    return request.delete(`/api/announcements/${id}`)
  }
}
