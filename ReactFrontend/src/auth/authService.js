const API_BASE = '/api'

export async function loginUser(username, password) {
  const credentials = btoa(`${username}:${password}`)

  const response = await fetch(`${API_BASE}/sellers`, {
    methon: 'GET',
    headers: {
      Authorization: `Basic ${credentials}`,
    },
  })

  if (response.status === 401 || response.status === 403) {
    throw new Error('Invalid username or password.')
  }

  if (!response.ok) {
    throw new Error('Unable to connect to the marketplace.')
  }

  return credentials
}