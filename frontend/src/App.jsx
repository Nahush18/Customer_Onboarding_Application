import React, { useContext, useEffect } from "react";
import { Route, Routes, Navigate } from "react-router-dom";
import Register from "./Pages/Register";
import Login from "./Pages/Login";
import AdminDashboard from "./Pages/Dashboard/AdminDashboard";
import { ToastContainer } from "react-toastify";
import CustomerDashboard from "./Pages/Dashboard/CustomerDashboard";
import { AuthContext } from "./AuthConext";
import KYCDetails from "./Component/KYCDetails";
import Otp from "./Pages/Otp";

function App() {
  const { role, setId, setToken, setRole, isLoggedIn, setIsLoggedIn } =
    useContext(AuthContext);

  useEffect(() => {
    const handleStorageChange = () => {
      setRole(localStorage.getItem("role"));
      setId(localStorage.getItem("id"));
      setToken(localStorage.getItem("token"));

      if (localStorage.getItem("id")) {
        setIsLoggedIn(true);
      } else {
        setIsLoggedIn(false);
      }
    };
    handleStorageChange();
  }, []);

  return (
    <div className="h-[100vh] overflow-x-hidden w-[100vw]">
      <Routes>
        {/* Not logged in */}
        {!isLoggedIn && (
          <>
            <Route path="/" element={<Navigate to="/register" />} />
            <Route path="/register" element={<Register />} />
            <Route path="/login" element={<Login />} />
            <Route path="/otp" element={<Otp />} />
            {/* Catch-all for guests */}
            <Route path="*" element={<Navigate to="/login" />} />
          </>
        )}

        {/* Customer routes */}
        {isLoggedIn && role === "CUSTOMER" && (
          <>
            <Route path="/" element={<Navigate to="/dashboard" />} />
            <Route path="/dashboard" element={<CustomerDashboard />} />
            <Route path="/register" element={<Navigate to="/dashboard" />} />
            <Route path="/login" element={<Navigate to="/dashboard" />} />
            {/* Catch-all for customers */}
            <Route path="*" element={<Navigate to="/dashboard" />} />
          </>
        )}

        {/* Admin routes */}
        {isLoggedIn && role === "ADMIN" && (
          <>
            <Route path="/" element={<Navigate to="/admin" />} />
            <Route path="/admin" element={<AdminDashboard />} />
            <Route path="/register" element={<Navigate to="/admin" />} />
            <Route path="/login" element={<Navigate to="/admin" />} />
            <Route path="/kyc/:id" element={<KYCDetails />} />
         
        {/* //    <Route path="*" element={<Navigate to="/admin" />} />
          */}
          </>
        )}
      </Routes>

      <ToastContainer hideProgressBar={true} autoClose={1000} />
    </div>
  );
}

export default App;
