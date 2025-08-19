
import React, { useState, createContext } from 'react';


const AuthContext = createContext(null);
export const AuthProvider = ({ children }) => {
  const [role, setRole] = useState(null);
  const [isLoggedIn, setIsLoggedIn] = useState(false);
  const [id, setId] = useState("");
  const [token, setToken] = useState("");
  return (
    <AuthContext.Provider
      value={{ id, setId, role, setRole, token , setToken , isLoggedIn, setIsLoggedIn }}
    >
      {children}
    </AuthContext.Provider>
  );
};

export { AuthContext };
