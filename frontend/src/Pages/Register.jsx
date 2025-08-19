import React, { useState, useContext } from 'react';
import { useNavigate } from 'react-router-dom';
import { toast } from 'react-toastify';
import axios from 'axios';
import { AuthContext } from '../AuthConext';

function Register() {
  const navigate = useNavigate();
  const { setIsLoggedIn, setRole, setId } = useContext(AuthContext);

  const [formData, setFormData] = useState({
    firstName: '',
    lastName: '',
    email: '',
    password: '',
    phone: '',
    dob: '',
    address: '',
    aadhaar: '',
    pan: ''
  });

  const [loading, setLoading] = useState(false);

  const handleChange = (e) => {
    setFormData((prev) => ({
      ...prev,
      [e.target.name]: e.target.value
    }));
  };

  const validateFields = () => {
    const { email, phone, aadhaar, pan } = formData;

    const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    const phoneRegex = /^\d{10}$/;
    const aadhaarRegex = /^\d{12}$/;
    const panRegex = /^[A-Z]{5}[0-9]{4}[A-Z]{1}$/;

    if (!emailRegex.test(email)) {
      toast.error("Invalid email format");
      return false;
    }
    if (!phoneRegex.test(phone.replace(/\D/g, ''))) {
      toast.error("Phone number must be 10 digits");
      return false;
    }
    if (!aadhaarRegex.test(aadhaar.replace(/\D/g, ''))) {
      toast.error("Aadhaar must be 12 digits");
      return false;
    }
    if (!panRegex.test(pan.toUpperCase())) {
      toast.error("Invalid PAN format");
      return false;
    }

    return true;
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (!validateFields()) return;

    setLoading(true);

    const cleanedData = {
      ...formData,
      fullName: `${formData.firstName.trim()} ${formData.lastName.trim()}`,
      pan: formData.pan.toUpperCase(),
      phone: formData.phone.replace(/\D/g, ''),
      aadhaar: formData.aadhaar.replace(/\D/g, '')
    };

    delete cleanedData.firstName;
    delete cleanedData.lastName;

    try {
      await axios.post(`${import.meta.env.VITE_API_BASE_URL_CUSTOMER}/customers/initiate-registration`, cleanedData, {
        headers: { 'Content-Type': 'application/json' }
      });

      toast.success("OTP sent to your email!");
      navigate('/otp', { state: { email: cleanedData.email } });
    } catch (err) {
      const msg = typeof err.response?.data === 'string'
        ? err.response.data
        : err.response?.data?.message || err.message || "Registration failed";
      toast.error(msg);

    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="min-h-screen flex items-center justify-center bg-gradient-to-br from-blue-50 to-blue-100 p-6">
      <form
        onSubmit={handleSubmit}
        className="w-full max-w-4xl bg-white rounded-3xl shadow-2xl px-10 py-12 grid grid-cols-1 md:grid-cols-2 gap-6"
      >
        <h2 className="col-span-full text-4xl font-extrabold text-center text-blue-700 mb-6">Customer Registration</h2>

        <div className="grid grid-cols-2 gap-4 col-span-full">
          <input
            type="text"
            name="firstName"
            placeholder="First Name"
            value={formData.firstName}
            onChange={handleChange}
            required
            className="border border-gray-300 rounded-lg px-4 py-3 w-full focus:outline-none focus:ring-2 focus:ring-blue-400 transition"
          />
          <input
            type="text"
            name="lastName"
            placeholder="Last Name"
            value={formData.lastName}
            onChange={handleChange}
            required
            className="border border-gray-300 rounded-lg px-4 py-3 w-full focus:outline-none focus:ring-2 focus:ring-blue-400 transition"
          />
        </div>

        {[
          { name: 'email', type: 'email', placeholder: 'Email Address' },
          { name: 'password', type: 'password', placeholder: 'Password' },
          { name: 'phone', type: 'text', placeholder: 'Phone Number' },
          { name: 'dob', type: 'date', placeholder: '' },
          { name: 'aadhaar', type: 'text', placeholder: 'Aadhaar Number' },
          { name: 'pan', type: 'text', placeholder: 'PAN Number' }
        ].map(({ name, type, placeholder }) => (
          <input
            key={name}
            type={type}
            name={name}
            placeholder={placeholder}
            value={formData[name]}
            onChange={handleChange}
            required
            className="border border-gray-300 rounded-lg px-4 py-3 w-full focus:outline-none focus:ring-2 focus:ring-blue-400 transition"
          />
        ))}

        <textarea
          name="address"
          placeholder="Residential Address"
          value={formData.address}
          onChange={handleChange}
          rows="3"
          required
          className="col-span-full border border-gray-300 rounded-lg px-4 py-3 resize-none focus:outline-none focus:ring-2 focus:ring-blue-400 transition"
        />

        <button
          type="submit"
          disabled={loading}
          className={`col-span-full bg-blue-600 text-white py-3 rounded-xl text-lg font-semibold hover:bg-blue-700 transition duration-200 cursor-pointer ${loading ? 'opacity-50 cursor-not-allowed' : ''
            }`}
        >
          {loading ? 'Submitting...' : 'Register'}
        </button>

        <p className="col-span-full text-center text-sm text-gray-600 mt-2">
          Already have an account?{' '}
          <span
            onClick={() => navigate('/login')}
            className="text-blue-600 hover:underline cursor-pointer font-medium"
          >
            Login here
          </span>
        </p>
      </form>
    </div>
  );
}

export default Register;
