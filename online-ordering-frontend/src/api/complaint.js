import request from '../utils/request'

export default {
  getList(params) {
    return request.get('/api/complaints', { params })
  },
  getById(id) {
    return request.get(`/api/complaints/${id}`)
  },
  create(data) {
    return request.post('/api/complaints', data)
  },
  handle(id, replyText) {
    return request.put(`/api/complaints/${id}/handle`, { reply: replyText })
  },
  deleteById(id) {
    return request.delete(`/api/complaints/${id}`)
  }
}
