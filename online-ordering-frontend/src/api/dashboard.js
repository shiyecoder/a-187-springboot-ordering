import request from '../utils/request'

export default {
  getAdminData() {
    return request.get('/api/dashboard/admin')
  },
  getMerchantData() {
    return request.get('/api/dashboard/merchant')
  }
}
