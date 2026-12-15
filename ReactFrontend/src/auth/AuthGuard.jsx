import App from '../App'
import Login from '../components/Login'
import { useAuth } from './AuthContext'

function AuthGuard() {
  const { isAuthenticated, login, logout, loginError } = useAuth()

  if (!isAuthenticated) {
    return <Login onLogin={login} error={loginError} />
  }

  return (
    <>
      <div className="auth-logout">
        <button onClick={logout}>Logout</button>
      </div>

      <App />
    </>
  )
}

export default AuthGuard