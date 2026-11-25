import request from '../utils/request'

export default {
  upload(file) {
    const formData = new FormData()
    formData.append('file', file)
    return request.post('/api/file/upload', formData)
  }
}
