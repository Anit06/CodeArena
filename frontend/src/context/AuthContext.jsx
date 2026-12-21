import { createContext, useContext, useMemo, useState } from 'react'
import { setAccessToken } from '../services/api'

const AuthContext = createContext(null)

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null)

  function acceptAuthentication(response) {
    setAccessToken(response.accessToken)
    setUser(response.user)
  }

  function logout() {
    setAccessToken(null)
    setUser(null)
  }

  const value = useMemo(() => ({ user, acceptAuthentication, logout }), [user])
  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}

export function useAuth() {
  const context = useContext(AuthContext)
  if (!context) throw new Error('useAuth must be used inside AuthProvider')
  return context
}
