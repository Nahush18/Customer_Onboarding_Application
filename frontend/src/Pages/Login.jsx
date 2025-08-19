import React, { useState, useContext } from 'react';
import { useNavigate } from 'react-router-dom';
import { toast } from 'react-toastify';
import axios from 'axios';
import { AuthContext } from '../AuthConext';

function Login() {
  const navigate = useNavigate();
  const [formData, setFormData] = useState({ email: '', password: '' });
  const {  setRole, setIsLoggedIn, setToken, setId } = useContext(AuthContext);

  const handleChange = (e) => {
    setFormData((prev) => ({
      ...prev,
      [e.target.name]: e.target.value
    }));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();

    const isAdmin = formData.email === 'nkthuse123@gmail.com';
    const url = isAdmin
      ? `${import.meta.env.VITE_API_BASE_URL_CUSTOMER}/admin/login`
      : `${import.meta.env.VITE_API_BASE_URL_CUSTOMER}/auth/login`;

    const payload = isAdmin
      ? { username: formData.email, password: formData.password }
      : { email: formData.email, password: formData.password };

    try {
      const res = await axios.post(url, payload, {
        headers: { 'Content-Type': 'application/json' },
        withCredentials: true
      });

      
      setIsLoggedIn(true);
      setRole(res.data.role);
      console.log(res)
      const token = res.data.token.replace(/^Bearer\s+/, "");
      localStorage.setItem("token", token);
      setToken(token);

      localStorage.setItem('role', res.data.role);
      setId(res.data.userId);
      localStorage.setItem('id', res.data.userId);


      toast.success('Logged in successfully!');
      window.location.reload();
      navigate('/dashboard');
    } catch (err) {
      const msg = err.response?.data?.message || err.message || 'Login failed';
      toast.error(msg);
      console.error('Login error:', err);
    }
  };

  return (
    <div className="min-h-screen flex items-center justify-center bg-gray-100 p-6">
      <form
        onSubmit={handleSubmit}
        className="w-full max-w-md bg-white p-10 rounded-xl shadow-md flex flex-col gap-6"
      >
        <h2 className="text-3xl font-semibold text-center text-blue-600">Login</h2>

        <input
          type="email"
          name="email"
          placeholder="Email"
          required
          value={formData.email}
          onChange={handleChange}
          className="border rounded-md px-4 py-3 w-full"
        />

        <input
          type="password"
          name="password"
          placeholder="Password"
          required
          value={formData.password}
          onChange={handleChange}
          className="border rounded-md px-4 py-3 w-full"
        />

        <button
          type="submit"
          className="bg-blue-600 text-white py-3 rounded-md hover:bg-blue-700 transition font-semibold"
        >
          Login
        </button>

        <p className="text-center text-sm text-gray-600">
          Don't have an account?{' '}
          <span
            className="text-blue-600 font-medium hover:underline cursor-pointer"
            onClick={() => navigate('/register')}
          >
            Register here
          </span>
        </p>
      </form>
    </div>
  );
}

export default Login;
