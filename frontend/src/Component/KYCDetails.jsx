// KYCDetails.jsx
import React, { useEffect, useState, useContext } from "react";
import { useParams, useNavigate } from "react-router-dom";
import axios from "axios";
import { AuthContext } from "../AuthConext";
import { toast } from "react-toastify";

import KycDocumentPreview from "./KycDocumentPreview";
import DeleteCustomerButton from "./Buttons/DeleteCustomerButton";
import DeleteKycButton from "./Buttons/DeleteKycButton";
import ProfileDetails from "./Subcomponnets/ProfileDetails";

const KYCDetails = () => {
  const { id } = useParams();
  const navigate = useNavigate();
  const { token, role } = useContext(AuthContext);

  const [user, setUser] = useState(null);
  const [doc, setDoc] = useState(null);
  const [loading, setLoading] = useState(true);
  const [account, setAccount] = useState(null);

  useEffect(() => {
    const fetchData = async () => {
      try {
        const [res, fres] = await Promise.all([
          axios.get(
            `${import.meta.env.VITE_API_BASE_URL_CUSTOMER}/customers/${id}`,
            {
              headers: { Authorization: `Bearer ${token}` },
              withCredentials: true,
            }
          ),
          axios.get(`${import.meta.env.VITE_API_BASE_URL_KYC}/${id}`, {
            headers: { Authorization: `Bearer ${token}` },
            withCredentials: true,
          }),
        ]);

        setUser(res.data);
        setDoc(fres.data);

        if (res.data.kycStatus === "VERIFIED") {
          try {
            const response = await axios.get(
              `${import.meta.env.VITE_API_BASE_URL_ACCOUNT}/${res.data.customerId}`,
              {
                headers: { Authorization: `Bearer ${token}` },
              }
            );
            setAccount(response.data);
          } catch (err) {
            console.error("Failed to fetch account:", err);
          }
        }
      } catch (err) {
        console.error("Failed to fetch KYC details:", err);
      } finally {
        setLoading(false);
      }
    };

    if (id) fetchData();
    else setLoading(false);
  }, [id, token]);

  const downloadDocument = async (type) => {
    try {
      const res = await axios.get(
        `${import.meta.env.VITE_API_URL_KYC}/download/${user.customerId}/${type}`,
        {
          responseType: "blob",
          headers: { Authorization: `Bearer ${token}` },
        }
      );

      const url = window.URL.createObjectURL(new Blob([res.data]));
      const link = document.createElement("a");
      link.href = url;
      link.setAttribute(
        "download",
        `${type}_${user.fullName || "document"}.pdf`
      );
      document.body.appendChild(link);
      link.click();
      link.remove();
    } catch (err) {
      console.error("Download failed:", err);
    }
  };

  const handleDeleteAccount = async () => {
    if (!account?.accountNumber) return;

    try {
      await axios.delete(
        `${import.meta.env.VITE_API_BASE_URL_ACCOUNT}/delete/${account.accountNumber}`,
        {
          headers: { Authorization: `Bearer ${token}` },
        }
      );

      toast.success("Account deleted successfully");
      setAccount(null);
    } catch (err) {
      console.error("Account deletion failed:", err);
      toast.error("Failed to delete account");
    }
  };

  if (loading)
    return (
      <p className="text-center mt-10 text-gray-500 animate-pulse">
        Loading KYC details...
      </p>
    );

  if (!user)
    return (
      <p className="text-center mt-10 text-red-600 font-semibold">
        User not found.
      </p>
    );

  const hasDocuments =
    doc && typeof doc === "object" && Object.keys(doc).length > 0;

  return (
    <div className="max-w-6xl mx-auto px-6 py-10 bg-white shadow-xl rounded-2xl border border-gray-200">
      {/* Back Button + Delete Customer */}
      <div className="flex items-center justify-between mb-6">
        <button
          onClick={() => navigate(-1)}
          className="text-indigo-600 hover:text-indigo-800 transition"
          title="Go Back"
        >
          <svg
            xmlns="http://www.w3.org/2000/svg"
            className="w-6 h-6"
            fill="none"
            viewBox="0 0 24 24"
            stroke="currentColor"
          >
            <path
              strokeLinecap="round"
              strokeLinejoin="round"
              strokeWidth={1.5}
              d="M10.5 19.5 3 12m0 0 7.5-7.5M3 12h18"
            />
          </svg>
        </button>

        {role === "ADMIN" && (
          <DeleteCustomerButton customerId={user.customerId} token={token} />
        )}
      </div>

      {/* Title */}
      <h1 className="text-4xl font-extrabold text-indigo-700 text-center mb-10">
        KYC Details
      </h1>

      {/* Profile + Account Info */}
      <ProfileDetails profile={user} account={account} />

      {/* Admin Delete KYC Button */}
      {role === "ADMIN" && hasDocuments && user.kycStatus !== "VERIFIED" && (
        <div className="mb-6 flex justify-end">
          <DeleteKycButton token={token} customerId={id} />
        </div>
      )}

      {/* Admin Delete Account Button */}
      {role === "ADMIN" && account?.accountNumber && (
        <div className="mb-6 flex justify-end">
          <button
            onClick={handleDeleteAccount}
            className="bg-red-600 hover:bg-red-700 text-white px-6 py-2 rounded shadow"
          >
            Delete Account
          </button>
        </div>
      )}

      {/* Document Preview */}
      <div className="space-y-10">
        {hasDocuments ? (
          <KycDocumentPreview
            doc={doc}
            id={id}
            profile={user}
            onDownload={downloadDocument}
          />
        ) : (
          <p className="text-center text-gray-500 italic">
            No KYC documents uploaded.
          </p>
        )}
      </div>
    </div>
  );
};

export default KYCDetails;
