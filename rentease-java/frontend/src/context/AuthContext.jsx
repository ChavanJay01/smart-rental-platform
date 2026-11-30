import React, { createContext, useContext, useState } from "react";
import { loginUser, registerUser } from "../api/index.js";

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(() => {
    const stored = localStorage.getItem("rentease_user");
    return stored ? JSON.parse(stored) : null;
  });
  const [loading, setLoading] = useState(false);

  const persistSession = (data) => {
    const sessionUser = { id: data.userId, name: data.name, email: data.email, role: data.role };
    localStorage.setItem("rentease_token", data.token);
    localStorage.setItem("rentease_user", JSON.stringify(sessionUser));
    setUser(sessionUser);
    return sessionUser;
  };

  const login = async (payload) => {
    setLoading(true);
    try {
      const data = await loginUser(payload);
      return persistSession(data);
    } finally {
      setLoading(false);
    }
  };

  const register = async (payload) => {
    setLoading(true);
    try {
      const data = await registerUser(payload);
      return persistSession(data);
    } finally {
      setLoading(false);
    }
  };

  const logout = () => {
    localStorage.removeItem("rentease_token");
    localStorage.removeItem("rentease_user");
    setUser(null);
  };

  const refreshUser = (updatedFields) => {
    setUser((prev) => {
      if (!prev) return prev;
      const next = { ...prev, name: updatedFields.name ?? prev.name };
      localStorage.setItem("rentease_user", JSON.stringify(next));
      return next;
    });
  };

  return (
    <AuthContext.Provider value={{ user, login, register, logout, refreshUser, loading }}>
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  return useContext(AuthContext);
}
