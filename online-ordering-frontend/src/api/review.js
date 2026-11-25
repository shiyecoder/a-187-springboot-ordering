import request from '../utils/request'

export default {
  getList(params) {
    return request.get('/api/reviews', { params })
  },
  getById(id) {
    return request.get(`/api/reviews/${id}`)
  },
  create(data) {
    return request.post('/api/reviews', data)
  },
  reply(id, replyText) {
    return request.put(`/api/reviews/${id}/reply`, { reply: replyText })
  },
  deleteById(id) {
    return request.delete(`/api/reviews/${id}`)
  }
}
