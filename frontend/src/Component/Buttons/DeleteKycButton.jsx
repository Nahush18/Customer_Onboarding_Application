// DeleteKycButton.jsx
import React, { useState } from "react";
import axios from "axios";
import { toast } from "react-toastify";

export default function DeleteKycButton({ customerId, docType, token, onDeleted }) {
  const [loading, setLoading] = useState(false);
  const [showModal, setShowModal] = useState(false);

  const handleDelete = async () => {
    try {
      setLoading(true);
      await axios.delete(
        `${import.meta.env.VITE_API_BASE_URL_KYC}/${customerId}`,
        { headers: { Authorization: `Bearer ${token}` } }
      );
      toast.success(`KYC documents deleted`);
      if (onDeleted) onDeleted(docType);
      setShowModal(false);
    } catch (err) {
      toast.error(err.response?.data?.message || "Failed to delete KYC document");
    } finally {
      setLoading(false);
      window.location.reload();
    }
  };

  return (
    <>
    
      <button
        onClick={() => setShowModal(true)}
        className="cursor-pointer text-orange-600 hover:text-orange-800"
        disabled={loading}
      >
        Delete All KYC Documents
      </button>

   
      {showModal && (
        <>
          
          <div className="fixed inset-0 flex items-center justify-center z-50">

            <div
                        className="absolute inset-0 bg-black/40 backdrop-blur-sm"
                        onClick={() => setShowModal(false)}
                    ></div>

            <div className="relative bg-white p-6 rounded-lg shadow-lg z-10 w-80">
              <h2 className="text-lg font-semibold text-gray-800 mb-4">
                Confirm Deletion
              </h2>
              <p className="text-gray-600 mb-6">
                Are you sure you want to delete KYC document: <b>{docType}</b>?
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
                  className="px-4 py-2 bg-red-500 text-white rounded hover:bg-red-600"
                  disabled={loading}
                >
                  {loading ? "Deleting..." : "Delete"}
                </button>
              </div>
            </div>
          </div>
        </>
      )}
    </>
  );
}
