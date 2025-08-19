import React, { useState } from "react";
import axios from "axios";
import { toast } from "react-toastify";

const AcceptButton = ({ customerRef, docType, onStart, onSuccess }) => {
  const [status, setStatus] = useState("idle"); // idle | loading | success

  const handleAccept = async () => {
    if (status !== "idle") return;

    setStatus("loading");
    if (onStart) onStart();

    const url = `${import.meta.env.VITE_API_BASE_URL_KYC}/verify/${customerRef}/${docType}`;
    console.log("PUT:", url);

    try {
      await axios.put(
        url,
        {}, // empty body
        {
          headers: {
            Authorization: `Bearer ${localStorage.getItem("token")}`,
          },
        }
      );

      toast.success(`${docType} accepted for ${customerRef}`, {
        position: "top-right",
        autoClose: 2000,
      });

      setStatus("success");
      if (onSuccess) onSuccess(); // refresh data in parent
    } catch (error) {
      console.error("Accept failed:", error);

      const msg =
        error.response?.status === 403
          ? "Access denied. You need ADMIN role."
          : "Accept failed. Please try again.";

      toast.error(msg, {
        position: "top-right",
        autoClose: 3000,
      });

      setStatus("idle");
    }
  };

  return (
    <button
      onClick={handleAccept}
      disabled={status !== "idle"}
      className={`px-4 py-2 cursor-pointer rounded text-white font-semibold transition ${
        status === "success"
          ? "bg-green-600"
          : status === "loading"
          ? "bg-green-500"
          : "bg-green-600 hover:bg-green-700 cursor-pointer"
      }`}
    >
      {status === "success"
        ? "✔️ Accepted"
        : status === "loading"
        ? "⏳ Accepting..."
        : " Accept"}
    </button>
  );
};

export default AcceptButton;
