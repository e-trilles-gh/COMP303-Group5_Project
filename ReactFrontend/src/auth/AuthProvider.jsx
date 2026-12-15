import { useState } from 'react'
import { AuthContext } from './AuthContext'
import { loginUser } from './authService'

function AuthProvider({ children }) {
  const [isAuthenticated, setIsAuthenticated] = useState(
    !!sessionStorage.getItem('marketplaceCredentials')
  )

  const [loginError, setLoginError] = useState('')

  const login = async (username, password) => {
    try {
      const credentials = await loginUser(username, password)

      sessionStorage.setItem('marketplaceCredentials', credentials)

      setIsAuthenticated(true)
      setLoginError('')

      return true
    } catch (error) {
      setLoginError(error.message)
      return false
    }
  }

  const logout = () => {
    sessionStorage.removeItem('marketplaceCredentials')
    setIsAuthenticated(false)
    setLoginError('')
  }

  return (
    <AuthContext.Provider
      value={{
        isAuthenticated,
        loginError,
        login,
        logout,
      }}
    >
      {children}
    </AuthContext.Provider>
  )
}

export default AuthProvider