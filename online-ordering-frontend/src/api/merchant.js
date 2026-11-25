import request from '../utils/request'

export default {
  getList(params) {
    return request.get('/api/merchants', { params })
  },
  getById(id) {
    return request.get(`/api/merchants/${id}`)
  },
  getMine() {
    return request.get('/api/merchants/mine')
  },
  update(id, data) {
    return request.put(`/api/merchants/${id}`, data)
  },
  audit(id, status) {
    return request.put(`/api/merchants/${id}/audit`, { status })
  },
  deleteById(id) {
    return request.delete(`/api/merchants/${id}`)
  }
}
