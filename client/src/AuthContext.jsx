import { createContext, useContext, useEffect, useState } from 'react';
import api from './api';

const AuthContext = createContext(null);
export const useAuth = () => useContext(AuthContext);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null);
  const [loading, setLoading] = useState(true);

  // Restore the session from the cookie on page load.
  useEffect(() => {
    api.get('/auth/me').then((r) => setUser(r.data)).catch(() => setUser(null)).finally(() => setLoading(false));
  }, []);

  const authenticate = async (path, payload) => {
    const { data } = await api.post(`/auth/${path}`, payload);
    setUser(data);
  };
  const logout = async () => {
    await api.post('/auth/logout');
    setUser(null);
  };

  return (
      <AuthContext.Provider value={{ user, loading, login: (p) => authenticate('login', p), register: (p) => authenticate('register', p), logout }}>
        {children}
      </AuthContext.Provider>
  );
}