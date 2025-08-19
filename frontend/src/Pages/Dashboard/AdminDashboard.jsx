import React, { useEffect, useState, useContext } from 'react';
import axios from 'axios';
import { useNavigate } from 'react-router-dom';
import { toast } from 'react-toastify';
import { AuthContext } from '../../AuthConext';
import LogoutButton from '../../Component/Buttons/LogoutButton';
import DeleteCustomerButton from '../../Component/Buttons/DeleteCustomerButton'

const AdminDashboard = () => {
  const [kycList, setKycList] = useState([]);
  const navigate = useNavigate();
  const { id, token } = useContext(AuthContext);

  const handleViewDetails = (id) => {
    navigate(`/kyc/${id}`);
  };

  const handleDeleteCustomer = (deletedId) => {
    setKycList(prev => prev.filter(user => user.customerId !== deletedId));
  };

  useEffect(() => {
    const fetchKycData = async () => {
      try {
        const response = await axios.get(`${import.meta.env.VITE_API_BASE_URL_CUSTOMER}/customers`, {
          headers: {
            Authorization: `Bearer ${token}`
          },
          withCredentials: true
        });
    
        setKycList(response.data);
    
      } catch (error) {
        console.error('Error fetching KYC data:', error);
        toast.error("Failed to load data");
      }
    };

    
    fetchKycData();
  }, [token ]);


  return (
    <div className="min-h-screen bg-gray-100 py-8 px-4 sm:px-6 lg:px-8">
      <h1 className="text-4xl font-bold mb-8 text-center text-gray-800">Admin Portal</h1>
      <div className="flex justify-end mb-5">
        <LogoutButton />
      </div>

      {kycList.length === 0 ? (
        <p className="text-center text-gray-500 text-lg">No KYC requests available.</p>
      ) : (
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-6">
          {kycList.map((user) => (
            <div key={user.customerId} className="bg-white p-6 rounded shadow-md hover:shadow-lg transition">
              <div className="mb-3 flex justify-between w-full">
                <div>
                  <p className="text-lg font-semibold text-gray-900">{user.fullName}</p>
                  <p className="text-sm text-gray-700">ID: {user.customerId}</p>
                </div>
                <div>
                  <DeleteCustomerButton customerId={user.customerId} onDeleted={handleDeleteCustomer}  token={token} />
                </div>
              </div>

              <div className="space-y-1 text-sm text-gray-700 mb-4">
                <p><strong>Email:</strong> {user.email}</p>
                <p><strong>Status:</strong>
                  <span className={`ml-2 font-semibold ${
                    user.kycStatus === "Pending"
                      ? "text-yellow-600"
                      : user.kycStatus === "VERIFIED"
                        ? "text-green-600"
                        : "text-red-600"
                  }`}>
                    {user.kycStatus || "Pending"}
                  </span>
                </p>
                <p><strong>Submitted At:</strong> {user.createdAt ? new Date(user.createdAt).toLocaleString() : "-"}</p>
                <p><strong>Verified At:</strong> {user.verifiedAt ? new Date(user.verifiedAt).toLocaleString() : "-"}</p>
              </div>

              <div className="flex flex-wrap gap-3">
       
                <button
                  onClick={() => handleViewDetails(user.customerId)}
                  className="px-4 cursor-pointer py-2 bg-blue-500 hover:bg-blue-700 text-white rounded font-medium transition"
                >
                  Show More
                </button>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
};

export default AdminDashboard;
