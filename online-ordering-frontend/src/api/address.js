import request from '../utils/request'

export default {
  getList() {
    return request.get('/api/addresses')
  },
  getById(id) {
    return request.get(`/api/addresses/${id}`)
  },
  create(data) {
    return request.post('/api/addresses', data)
  },
  update(id, data) {
    return request.put(`/api/addresses/${id}`, data)
  },
  deleteById(id) {
    return request.delete(`/api/addresses/${id}`)
  },
  setDefault(id) {
    return request.put(`/api/addresses/${id}/default`)
  }
}
