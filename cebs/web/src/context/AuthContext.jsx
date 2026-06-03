import React, { createContext, useContext, useState, useEffect } from 'react';
import { toast } from 'react-toastify';
import { login as loginUser, register as registerUser } from '../services/api';

const AuthContext = createContext();

export const AuthProvider = ({ children }) => {
  const [user, setUser] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const stored = localStorage.getItem('user');
    if (stored) setUser(JSON.parse(stored));
    setLoading(false);
  }, []);

  const login = async (data) => {
    try {
      const res = await loginUser(data);
      const userData = {
        accessToken: res.data.data.accessToken,
        ...res.data.data.user
      };
      setUser(userData);
      localStorage.setItem('user', JSON.stringify(userData));
      toast.success('Login successful!');
      return true;
    } catch (err) {
      toast.error(err.response?.data?.message || 'Login failed');
      return false;
    }
  };

  const register = async (data) => {
    try {
      const response = await registerUser(data);
      // Store user data including verification status
      const userData = {
        accessToken: response.data.data.accessToken,
        ...response.data.data.user
      };
      setUser(userData);
      localStorage.setItem('user', JSON.stringify(userData));
      toast.success('Registered successfully! Please verify your email.');
      return true;
    } catch (err) {
      toast.error(err.response?.data?.message || 'Registration failed');
      return false;
    }
  };

  const logout = () => {
    localStorage.removeItem('user');
    setUser(null);
    toast.info('Logged out');
  };

  return (
    <AuthContext.Provider value={{ user, login, register, logout, loading }}>
      {children}
    </AuthContext.Provider>
  );
};

export const useAuth = () => useContext(AuthContext);