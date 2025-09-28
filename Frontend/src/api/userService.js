import { postData, handleHttpError } from '@/libs/fetchUtils'
import { AUTH_API, VERIFY_EMAIL_API } from './endpoints'

export const createUser = (formData) => {
  return postData(`${AUTH_API}/register`, formData)
}

export async function login(email, password) {
  const credentials = { email, password }
  return postData(`${AUTH_API}/login`, credentials)
}

export const verifyEmail = async (token) => {
  const body = new URLSearchParams()
  body.append('token', token)

  const options = {
    method: 'POST',
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded',
    },
    credentials: 'include',
    body: body,
  }

  const res = await fetch(VERIFY_EMAIL_API, options)
  if (!res.ok) {
    throw await handleHttpError(res)
  }
  return await res.json()
}
