import request from '../utils/request'

export default {
  getBalance() {
    return request.get('/api/balance')
  },
  recharge(data) {
    return request.post('/api/balance/recharge', data)
  },
  setPayPassword(data) {
    return request.put('/api/balance/pay-password', data)
  },
  getLogs() {
    return request.get('/api/balance/logs')
  }
}
