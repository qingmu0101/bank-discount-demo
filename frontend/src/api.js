const USER_STORAGE_KEY = 'bank-discount-demo-user-id'

function getStoredUserId() {
  return window.localStorage.getItem(USER_STORAGE_KEY) || 'userA'
}

function buildQuery(params = {}) {
  const query = new URLSearchParams()
  Object.entries(params).forEach(([key, value]) => {
    if (value !== null && value !== undefined && value !== '') {
      query.append(key, value)
    }
  })
  const queryString = query.toString()
  return queryString ? `?${queryString}` : ''
}

async function request(url, options = {}) {
  const config = {
    headers: {
      'Content-Type': 'application/json',
      'X-User-Id': getStoredUserId(),
      ...(options.headers || {}),
    },
    ...options,
  }

  const response = await fetch(url, config)
  const result = await response.json()

  if (!response.ok || result.code !== 200) {
    throw new Error(result.message || '请求失败')
  }

  return result.data
}

export const api = {
  getUserId() {
    return getStoredUserId()
  },
  setUserId(userId) {
    window.localStorage.setItem(USER_STORAGE_KEY, userId)
  },
  getCampaigns() {
    return request('/api/activities/available')
  },
  getCampaign(id) {
    return request(`/api/activities/${id}`)
  },
  receiveDiscount(activityId) {
    return request('/api/coupons/receive', {
      method: 'POST',
      body: JSON.stringify({ activityId }),
    })
  },
  getMyDiscounts() {
    return request('/api/coupons/my')
  },
  getHistoryCoupons() {
    return request('/api/coupons/history')
  },
  submitOrder(payload) {
    return request('/api/orders', {
      method: 'POST',
      body: JSON.stringify(payload),
    })
  },
  payOrder(orderNo, payload = {}) {
    return request(`/api/orders/${orderNo}/pay`, {
      method: 'POST',
      body: JSON.stringify(payload),
    })
  },
  refundOrder(orderNo, refundAmount) {
    return request(`/api/orders/${orderNo}/refund`, {
      method: 'POST',
      body: JSON.stringify(refundAmount === undefined ? {} : { refundAmount }),
    })
  },
  getOrder(orderNo) {
    return request(`/api/orders/${orderNo}`)
  },
  listOrders() {
    return request('/admin/orders')
  },
  createActivity(payload) {
    return request('/api/admin/activities', {
      method: 'POST',
      body: JSON.stringify(payload),
    })
  },
  getAdminActivities(params) {
    return request(`/api/admin/activities${buildQuery(params)}`)
  },
  updateActivityStatus(id, payload) {
    return request(`/api/admin/activities/${id}/status`, {
      method: 'POST',
      body: JSON.stringify(payload),
    })
  },
  getAdminOverview() {
    return request('/api/admin/stats/overview')
  },
  getAdminActivityStats() {
    return request('/api/admin/stats/activities')
  },
  getReceiveRecords(params) {
    return request(`/api/admin/coupons/receives${buildQuery(params)}`)
  },
  getUseRecords(params) {
    return request(`/api/admin/orders/uses${buildQuery(params)}`)
  },
}