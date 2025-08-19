import React, { useContext, useState } from "react";
import axios from "axios";
import { AuthContext } from "../../AuthConext";
import RejectModal from "../../Component/Buttons/RejectModal";
import { toast } from "react-toastify";

const RejectButton = ({ customerRef, docType, onSuccess }) => {
  const { token } = useContext(AuthContext);
  const [showModal, setShowModal] = useState(false);
  const [status, setStatus] = useState("idle"); // idle | rejecting | rejected

  const handleRejectSubmit = async (reason) => {
    setShowModal(false);
    setStatus("rejecting");

    try {
      await axios.put(
        `${import.meta.env.VITE_API_BASE_URL_KYC}/reject/${customerRef}/${docType}?reason=${reason}`,
        {},
        {
          headers: {
            Authorization: `Bearer ${token}`,
          },
        }
      );

      toast.error(`${docType} rejected`, {
        position: "top-right",
        autoClose: 2000,
      });

      setStatus("rejected");
      onSuccess?.();

      // Optional reload
      setTimeout(() => {
        window.location.reload();
      }, 1000);
    } catch (error) {
      console.error("Reject failed:", error);
      toast.error("Reject failed. Please try again.", { autoClose: 3000 });
      setStatus("idle");
    }
  };

  const getButtonLabel = () => {
    switch (status) {
      case "rejecting":
        return "Rejecting...";
      case "rejected":
        return "Rejected";
      default:
        return "Reject";
    }
  };

  return (
    <>
      <button
        onClick={() => setShowModal(true)}
        className={`cursor-pointer px-4 py-2 rounded text-white ${
          status === "rejecting"
            ? "bg-red-500"
            : status === "rejected"
            ? "bg-red-600"
            : "bg-red-600 hover:bg-red-700"
        }`}
        disabled={status === "rejecting"}
      >
        {getButtonLabel()}
      </button>

      {showModal && (
        <RejectModal
          onClose={() => setShowModal(false)}
          onSubmit={handleRejectSubmit}
          enableEnterSubmit={true}
        />
      )}
    </>
  );
};

export default RejectButton;
