import React, { useState } from 'react';
import axios from 'axios';
import { toast } from 'react-toastify';
import { TrashIcon } from '@heroicons/react/24/outline';
import { useNavigate } from 'react-router-dom';

function DeleteButton({ customerId, onDeleted }) {
  const [showModal, setShowModal] = useState(false);
  const navigate = useNavigate(); // ✅ Correct hook usage

  const handleDelete = async () => {
    try {
      const token = localStorage.getItem("token");
      if (!token) {
        toast.error("Unauthorized! Please log in.");
        return;
      }

      const res = await axios.delete(
        `${import.meta.env.VITE_API_BASE_URL_CUSTOMER}/customers/${customerId}`,
        {
          headers: {
            Authorization: `Bearer ${token}`,
          },
        }
      );

      toast.success("Customer deleted successfully");
      setShowModal(false);
      navigate('/admin'); // ✅ Now works correctly

      if (onDeleted) onDeleted(customerId);
    } catch (error) {
      toast.error(error.response?.data?.message || "Error deleting customer");
      console.error(error);
    }
  };

  return (
    <>
      <button
        onClick={() => setShowModal(true)}
        className="cursor-pointer hover:text-red-600"
      >
        <TrashIcon className="h-5 w-5" />
      </button>

      {showModal && (
        <div className="fixed inset-0 flex items-center justify-center z-50">
          <div
            className="absolute inset-0 bg-black/40 backdrop-blur-sm"
            onClick={() => setShowModal(false)}
          ></div>

          <div className="relative bg-white p-6 rounded-lg shadow-lg z-10 w-80">
            <h2 className="text-lg font-semibold mb-4">Confirm Deletion</h2>
            <p className="text-gray-700 mb-6">
              Are you sure you want to delete this customer?
            </p>
            <div className="flex justify-end gap-3">
              <button
                onClick={() => setShowModal(false)}
                className="px-4 py-2 bg-gray-300 rounded hover:bg-gray-400"
              >
                Cancel
              </button>
              <button
                onClick={handleDelete}
                className="px-4 py-2 bg-red-600 text-white rounded hover:bg-red-700"
              >
                Delete
              </button>
            </div>
          </div>
        </div>
      )}
    </>
  );
}

export default DeleteButton;
