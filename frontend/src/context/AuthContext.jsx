import { createContext, useContext, useState, useEffect, useCallback } from 'react'
import { authApi } from '../services/api'

const AuthContext = createContext(null)

export function AuthProvider({ children }) {
  const [user,    setUser]    = useState(null)
  const [loading, setLoading] = useState(true)

  // Restore session on page refresh
  const initAuth = useCallback(async () => {
    const token = localStorage.getItem('accessToken')
    const stored = localStorage.getItem('user')

    if (!token || !stored) {
      setLoading(false)
      return
    }

    try {
      // Use the stored user immediately so there's no flicker
      setUser(JSON.parse(stored))
      // Optionally verify token is still valid with /me
      // If it fails, interceptor handles refresh or logout
    } catch {
      localStorage.clear()
    } finally {
      setLoading(false)
    }
  }, [])

  useEffect(() => { initAuth() }, [initAuth])

  const login = async (email, password) => {
    const res = await authApi.login({ email, password })

    // Spring Boot returns: { success, message, data: { accessToken, refreshToken, tokenType, user } }
    // Axios wraps in res.data, so: res.data = { success, data: {...} }
    const payload = res.data?.data

    if (!payload || !payload.accessToken) {
      throw new Error('Invalid response from server')
    }

    localStorage.setItem('accessToken',  payload.accessToken)
    localStorage.setItem('refreshToken', payload.refreshToken)
    localStorage.setItem('user', JSON.stringify(payload.user))
    setUser(payload.user)
    return payload.user
  }

  const logout = async () => {
    try { await authApi.logout() } catch { /* ignore */ }
    localStorage.clear()
    setUser(null)
  }

  // roles from backend are plain strings like "ADMIN", "TEACHER" etc.
  const hasRole  = (role) => user?.roles?.includes(role)
  const isAdmin   = () => hasRole('ADMIN')
  const isTrust   = () => hasRole('TRUST')
  const isTeacher = () => hasRole('TEACHER')
  const isStudent = () => hasRole('STUDENT')
  const isParent  = () => hasRole('PARENT')
  const isStaff   = () => hasRole('STAFF')

  return (
    <AuthContext.Provider value={{
      user, loading, login, logout,
      hasRole, isAdmin, isTrust, isTeacher, isStudent, isParent, isStaff,
    }}>
      {children}
    </AuthContext.Provider>
  )
}

export const useAuth = () => {
  const ctx = useContext(AuthContext)
  if (!ctx) throw new Error('useAuth must be used within AuthProvider')
  return ctx
}
