import request from '../utils/request'

export default {
  login(data) {
    return request.post('/api/auth/login', data)
  },
  register(data) {
    return request.post('/api/auth/register', data)
  },
  getInfo() {
    return request.get('/api/auth/info')
  },
  updatePassword(data) {
    return request.put('/api/auth/password', data)
  },
  updateProfile(data) {
    return request.put('/api/auth/profile', data)
  },
  uploadAvatar(file) {
    const formData = new FormData()
    formData.append('file', file)
    return request.post('/api/auth/avatar', formData)
  }
}
