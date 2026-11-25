import request from '../utils/request'

export default {
  getList(params) {
    return request.get('/api/roles', { params })
  },
  getById(id) {
    return request.get(`/api/roles/${id}`)
  },
  create(data) {
    return request.post('/api/roles', data)
  },
  update(id, data) {
    return request.put(`/api/roles/${id}`, data)
  },
  deleteById(id) {
    return request.delete(`/api/roles/${id}`)
  },
  assignMenus(id, menuIds) {
    return request.post(`/api/roles/${id}/menus`, menuIds)
  },
  getMenuIds(id) {
    return request.get(`/api/roles/${id}/menus`)
  }
}
