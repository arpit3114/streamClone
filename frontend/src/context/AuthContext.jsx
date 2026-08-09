import React, { createContext, useContext, useState, useCallback } from 'react'
import api from '../api/axios'

const AuthContext = createContext(null)

export function AuthProvider({ children }) {
  const [user, setUser] = useState(() => {
    const stored = localStorage.getItem('user')
    return stored ? JSON.parse(stored) : null
  })
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)

  const login = useCallback(async (username, password) => {
    setLoading(true)
    setError('')
    try {
      const { data } = await api.post('/api/auth/login', { username, password })
      localStorage.setItem('token', data.token)
      localStorage.setItem('user', JSON.stringify({ id: data.userId, username: data.username, email: data.email }))
      setUser({ id: data.userId, username: data.username, email: data.email })
      return true
    } catch (err) {
      setError(err.response?.data?.message || 'Unable to sign in. Check your credentials.')
      return false
    } finally {
      setLoading(false)
    }
  }, [])

  const register = useCallback(async (username, email, password) => {
    setLoading(true)
    setError('')
    try {
      const { data } = await api.post('/api/auth/register', { username, email, password })
      localStorage.setItem('token', data.token)
      localStorage.setItem('user', JSON.stringify({ id: data.userId, username: data.username, email: data.email }))
      setUser({ id: data.userId, username: data.username, email: data.email })
      return true
    } catch (err) {
      setError(err.response?.data?.message || 'Unable to create your account.')
      return false
    } finally {
      setLoading(false)
    }
  }, [])

  const logout = useCallback(() => {
    localStorage.removeItem('token')
    localStorage.removeItem('user')
    setUser(null)
  }, [])

  return (
    <AuthContext.Provider value={{ user, login, register, logout, error, setError, loading }}>
      {children}
    </AuthContext.Provider>
  )
}

export function useAuth() {
  const ctx = useContext(AuthContext)
  if (!ctx) throw new Error('useAuth must be used within AuthProvider')
  return ctx
}
