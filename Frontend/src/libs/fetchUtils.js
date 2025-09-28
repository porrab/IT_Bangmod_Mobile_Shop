import { AUTH_API } from '@/api/endpoints'
import router from '@/router'
import { useAlertStore } from '@/stores/alertStore'
import { useAuthStore } from '@/stores/authStore'

export function getAuthHeader() {
  const token = localStorage.getItem('token')
  return token ? { Authorization: `Bearer ${token}` } : {}
}

export async function handleHttpError(response) {
  const text = await response.text()
  try {
    const errorData = JSON.parse(text)
    const message =
      errorData.message ||
      (Array.isArray(errorData.errors) &&
        errorData.errors.map((e) => e.defaultMessage).join(', ')) ||
      errorData.error ||
      `Request failed with status ${response.status}`
    return new Error(message)
  } catch (e) {
    return new Error(`Request failed with status ${response.status}: ${text}`)
  }
}

async function fetchWithRefresh(url, options) {
  const alert = useAlertStore()
  if (url.includes(`${AUTH_API}/login`) || url.includes(`${AUTH_API}/register`)) {
    const res = await fetch(url, options)
    if (!res.ok) throw await handleHttpError(res)
    return res
  }
  const initialOptions = {
    ...options,
    headers: {
      ...options.headers,
      ...getAuthHeader(),
    },
    credentials: 'include',
  }

  let res = await fetch(url, initialOptions)

  if (res.status === 401) {
    console.log('Access Token expired. Attempting to refresh...')
    const authStore = useAuthStore()

    try {
      const refreshResponse = await fetch(`${AUTH_API}/refresh`, {
        method: 'POST',
        credentials: 'include',
      })

      if (!refreshResponse.ok) {
        throw new Error('Failed to refresh token, please log in again.')
      }

      const { access_token } = await refreshResponse.json()
      localStorage.setItem('token', access_token)
      console.log('Token refreshed successfully. Retrying original request...')

      // Retry the request with the new token
      const retryOptions = {
        ...initialOptions,
        headers: {
          ...initialOptions.headers,
          ...getAuthHeader(),
        },
      }
      res = await fetch(url, retryOptions)
    } catch (refreshError) {
      console.error('Session expired:', refreshError)
      alert.error('Your session has expired.')
      authStore.logout()
      router.push({ name: 'Login' })
      return Promise.reject(new Error('Your session has expired.'))
    }
  }

  if (!res.ok) {
    throw await handleHttpError(res)
  }

  return res
}

// --- API Helper Functions that now all use fetchWithRefresh ---

async function processResponse(res) {
  const contentType = res.headers.get('content-type')
  if (contentType?.includes('application/json')) {
    return await res.json()
  }
  return await res.text()
}

// POST helper
export async function postData(url, data, files = null, options = {}) {
  try {
    let body
    let headers = { ...getAuthHeader(), ...options.headers }

    if (data instanceof FormData || (files && files.length > 0)) {
      body = data instanceof FormData ? data : new FormData()
      if (!(data instanceof FormData) && data) {
        Object.keys(data).forEach((key) => body.append(key, data[key]))
      }
      if (files) {
        files.forEach((file) => body.append(options.fileFieldName || 'files', file))
      }
    } else if (data) {
      body = JSON.stringify(data)
      headers['Content-Type'] = 'application/json'
    }

    const res = await fetchWithRefresh(url, {
      method: 'POST',
      headers,
      body,
      credentials: 'include',
    })
    if (!res.ok) throw await handleHttpError(res)

    return res.headers.get('content-type')?.includes('application/json')
      ? await res.json()
      : await res.text()
  } catch (error) {
    console.error('Post data failed:', error)
    throw error
  }
}

// PUT helper
export async function putData(url, data, files = null, options = {}) {
  try {
    let body
    let headers = { ...getAuthHeader(), ...options.headers }

    if (files && files.length > 0) {
      body = new FormData()
      if (data) Object.keys(data).forEach((key) => body.append(key, data[key]))
      files.forEach((file) => body.append(options.fileFieldName || 'files', file))
    } else if (data instanceof FormData) {
      body = data
    } else if (data) {
      body = JSON.stringify(data)
      headers['Content-Type'] = 'application/json'
    }

    const res = await fetchWithRefresh(url, {
      method: 'PUT',
      headers,
      body,
      credentials: 'include',
    })
    if (!res.ok) throw await handleHttpError(res)

    return res.headers.get('content-type')?.includes('application/json')
      ? await res.json()
      : await res.text()
  } catch (error) {
    console.error('Put data failed:', error)
    throw new Error(options.errorMessage || 'Cannot update your data')
  }
}

// GET helpers
export async function getItems(url) {
  try {
    const res = await fetchWithRefresh(url, {
      credentials: 'include',
      headers: {
        'Content-Type': 'application/json',
        ...getAuthHeader(),
      },
    })
    if (!res.ok) throw await handleHttpError(res)
    return await res.json()
  } catch (error) {
    console.error('Fetch items failed:', error)
    throw new Error('Cannot get your items')
  }
}

export async function getItemById(url) {
  try {
    const res = await fetchWithRefresh(url, { method: 'GET' })
    return await res.json(res)
  } catch (error) {
    console.error('Fetch item by ID failed:', error.message)
    throw new Error('Cannot get your item')
  }
}

// DELETE helper
export async function deleteItemById(url, id) {
  try {
    const res = await fetchWithRefresh(`${url}/${id}`, {
      method: 'DELETE',
      headers: getAuthHeader(),
      credentials: 'include',
    })
    if (!res.ok) throw await handleHttpError(res)
    return true
  } catch (error) {
    console.error('Delete item failed:', error)
    throw new Error('Cannot delete your item')
  }
}

// ADD / EDIT helpers
export async function addItem(url, newItem) {
  try {
    const res = await fetchWithRefresh(url, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        ...getAuthHeader(),
      },
      body: JSON.stringify(newItem),
      credentials: 'include',
    })

    if (!res.ok) throw await handleHttpError(res)
    return await res.json()
  } catch (error) {
    console.error('Add item failed:', error)
    throw new Error(error.message || 'Cannot add your item')
  }
}

export async function editItem(url, id, editItem) {
  try {
    const res = await fetchWithRefresh(`${url}/${id}`, {
      method: 'PUT',
      headers: {
        'Content-Type': 'application/json',
        ...getAuthHeader(),
      },
      body: JSON.stringify(editItem),
      credentials: 'include',
    })

    if (!res.ok) throw await handleHttpError(res)
    return await res.json()
  } catch (error) {
    console.error('Edit item failed:', error)
    throw new Error('Cannot edit your item')
  }
}
