import { useState } from 'react';
import { authApi } from '../api/client';
import { AuthContext } from './useAuth';

export function AuthProvider({ children }) {
  const [token, setToken] = useState(() => localStorage.getItem('devtrack_token'));
  const [username, setUsername] = useState(() => localStorage.getItem('devtrack_username'));
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);

  const isAuthenticated = !!token;

  async function login(user, password) {
    setLoading(true);
    setError(null);
    try {
      const response = await authApi.login(user, password);
      localStorage.setItem('devtrack_token', response.token);
      localStorage.setItem('devtrack_username', response.username);
      setToken(response.token);
      setUsername(response.username);
    } catch (err) {
      setError(err.message);
      throw err;
    } finally {
      setLoading(false);
    }
  }

  async function register(user, password) {
    setLoading(true);
    setError(null);
    try {
      const response = await authApi.register(user, password);
      localStorage.setItem('devtrack_token', response.token);
      localStorage.setItem('devtrack_username', response.username);
      setToken(response.token);
      setUsername(response.username);
    } catch (err) {
      setError(err.message);
      throw err;
    } finally {
      setLoading(false);
    }
  }

  function logout() {
    localStorage.removeItem('devtrack_token');
    localStorage.removeItem('devtrack_username');
    setToken(null);
    setUsername(null);
  }

  function clearError() {
    setError(null);
  }

  return (
    <AuthContext.Provider value={{ token, username, isAuthenticated, loading, error, login, register, logout, clearError }}>
      {children}
    </AuthContext.Provider>
  );
}
