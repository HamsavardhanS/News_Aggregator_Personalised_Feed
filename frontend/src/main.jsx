import React from 'react'
import ReactDOM from 'react-dom/client'
import App from './App.jsx'
import './index.css'
import { BrowserRouter } from 'react-router-dom'
import { AuthProvider } from './context/AuthContext'
import { InteractionProvider } from './context/InteractionContext'
import { ThemeProvider } from './context/ThemeContext'

ReactDOM.createRoot(document.getElementById('root')).render(
  <React.StrictMode>
    <BrowserRouter>
      <AuthProvider>
        <InteractionProvider>
          <ThemeProvider>
            <App />
          </ThemeProvider>
        </InteractionProvider>
      </AuthProvider>
    </BrowserRouter>
  </React.StrictMode>,
)
