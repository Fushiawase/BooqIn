import React, { createContext, useContext, useState } from 'react';
import axios from '../axiosConfig'; // or wherever your configured Axios is

const AuthContext = createContext(null);

/**
 * The AuthProvider wraps your app and stores 'user' state.
 */
function AuthProvider({ children }) {
  const [user, setUser] = useState(null);

  /**
   * Attempt a login by calling POST /api/v1/login with username/password.
   * The server presumably sets a session cookie if successful.
   */
  const login = async (username, password) => {
    try {
      const response = await axios.post('/api/v1/login', { username, password });
      if (response.status === 200) {
        // If the server returned { "username": ... } or something similar:
        const data = response.data;
        setUser(data.username || username);
      } else {
        throw new Error(`Login failed, status ${response.status}`);
      }
    } catch (error) {
      console.error('Login error:', error);
      throw error;
    }
  };

  /**
   * Clear the current user from React state.
   * Optionally call /api/v1/logout if you have a server endpoint to end the session.
   */
  const logout = async () => {
    setUser(null);
    // e.g. await axios.post('/api/v1/logout');
  };

  return (
    <AuthContext.Provider value={{ user, login, logout }}>
      {children}
    </AuthContext.Provider>
  );
}

/**
 * A custom hook that consumes the AuthContext.
 */
export function useSessionContext() {
  return useContext(AuthContext);
}

/**
 * Default export: The AuthProvider component.
 */
export default AuthProvider;
