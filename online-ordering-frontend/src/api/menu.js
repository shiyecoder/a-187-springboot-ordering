import request from '../utils/request'

export default {
  getList() {
    return request.get('/api/menus')
  },
  getTree() {
    return request.get('/api/menus/tree')
  },
  getById(id) {
    return request.get(`/api/menus/${id}`)
  },
  create(data) {
    return request.post('/api/menus', data)
  },
  update(id, data) {
    return request.put(`/api/menus/${id}`, data)
  },
  deleteById(id) {
    return request.delete(`/api/menus/${id}`)
  }
}
