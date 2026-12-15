const API_BASE = '/api'

export function clearCredentials() {
  sessionStorage.removeItem('marketplaceCredentials')
}

async function login(username, password) {
  const credentials = btoa(`${username}:${password}`)

  const response = await fetch(`${API_BASE}/sellers`, {
    method: 'GET',
    headers: {
      Authorization: `Basic ${credentials}`,
    },
  })

  if (response.status === 401 || response.status === 403) {
    throw new Error('Invalid username or password.')
  }

  if (!response.ok) {
    throw new Error('Unable to connect to the server. Please try again.')
  }

  sessionStorage.setItem('marketplaceCredentials', credentials)
}

async function request(path, options = {}) {
  const credentials = sessionStorage.getItem('marketplaceCredentials')

  const response = await fetch(`${API_BASE}${path}`, {
    ...options,
    headers: {
      ...(credentials
        ? { Authorization: `Basic ${credentials}` }
        : {}),
      ...(options.body ? { 'Content-Type': 'application/json' } : {}),
      ...options.headers,
    },
  })

  if (!response.ok) {
    let message = `Request failed (${response.status})`
    const error = new Error(message)
    error.status = response.status

    try {
      const body = await response.json()
      message = body.message || body.error || body.detail || message
    } catch {
      // Ignore empty or non-JSON responses.
    }

    error.message = message
    throw error
  }

  if (response.status === 204) return null

  const text = await response.text()
  return text ? JSON.parse(text) : null
}

export const api = {
  login,

  sellers: {
    list: () => request('/sellers'),
    get: (id) => request(`/sellers/${id}`),
    create: (body) => request('/sellers', { method: 'POST', body: JSON.stringify(body) }),
    update: (id, body) => request(`/sellers/${id}`, { method: 'PUT', body: JSON.stringify(body) }),
    delete: (id) => request(`/sellers/${id}`, { method: 'DELETE' }),
  },

  products: {
    list: () => request('/products'),
    get: (id) => request(`/products/${id}`),
    bySeller: (sellerId) => request(`/products/seller/${sellerId}`),
    create: (body) => request('/products', { method: 'POST', body: JSON.stringify(body) }),
    update: (id, body) => request(`/products/${id}`, { method: 'PUT', body: JSON.stringify(body) }),
    delete: (id) => request(`/products/${id}`, { method: 'DELETE' }),
  },

  customers: {
    list: () => request('/customers'),
    get: (id) => request(`/customers/${id}`),
    create: (body) => request('/customers', { method: 'POST', body: JSON.stringify(body) }),
    update: (id, body) => request(`/customers/${id}`, { method: 'PUT', body: JSON.stringify(body) }),
    delete: (id) => request(`/customers/${id}`, { method: 'DELETE' }),
  },

  orders: {
    list: () => request('/orders'),
    get: (id) => request(`/orders/${id}`),
    byCustomer: (customerId) => request(`/orders/customer/${customerId}`),
    create: (body) => request('/orders', { method: 'POST', body: JSON.stringify(body) }),
    updateStatus: (id, status) =>
      request(`/orders/${id}/status?status=${encodeURIComponent(status)}`, { method: 'PUT' }),
    cancel: (id) => request(`/orders/${id}/cancel`, { method: 'PUT' }),
    delete: (id) => request(`/orders/${id}`, { method: 'DELETE' }),
  },
}