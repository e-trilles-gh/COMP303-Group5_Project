import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'
import './index.css'

import AuthProvider from './auth/AuthProvider'
import AuthGuard from './auth/AuthGuard'

createRoot(document.getElementById('root')).render(
  <StrictMode>
    <AuthProvider>
      <AuthGuard />
    </AuthProvider>
  </StrictMode>,
)