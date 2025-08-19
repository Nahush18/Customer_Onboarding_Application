import React, { useContext } from "react";
import { AuthContext } from "../../AuthConext";
import { useNavigate } from "react-router-dom";
import { toast } from "react-toastify";
import axios from "axios";

const LogoutButton = () => {
  const {  setEmail,setRole,setIsLoggedIn} = useContext(AuthContext);
  const navigate = useNavigate();

 

  const handleLogout = async () => {
    try {
    
     localStorage.clear();
     
      setRole('');
      setIsLoggedIn(false);
     toast.success("Logged out successfully.");
      navigate('/login');
    } catch (err) {
      toast.error('Logout failed');
      console.log(err)
    }
  };

  return (
    <button
      onClick={handleLogout}
      className="bg-red-500 hover:bg-red-600 text-white px-4 py-2 rounded shadow-md transition duration-200"
    >
      Logout
    </button>
  );
};

export default LogoutButton;
