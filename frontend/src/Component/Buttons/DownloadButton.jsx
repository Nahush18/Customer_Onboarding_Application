import React from "react";
import axios from "axios";
import { toast } from "react-toastify";
import { ArrowDownTrayIcon } from "@heroicons/react/24/solid"; // from heroicons

const DownloadButton = ({ customerRef, docType }) => {
  const handleDownload = async () => {
    try {
      const response = await axios.get(
        `${import.meta.env.VITE_API_URL_KYC}/download/${customerRef}/${docType}`,
        {
          responseType: "blob",
        }
      );

      const blob = new Blob([response.data]);
      const url = window.URL.createObjectURL(blob);
      const link = document.createElement("a");

      // File name from content-disposition or fallback
      const fileName =
        response.headers["content-disposition"]
          ?.split("filename=")[1]
          ?.replace(/['"]/g, "") || `${docType}.pdf`;

      link.href = url;
      link.download = fileName;
      document.body.appendChild(link);
      link.click();
      document.body.removeChild(link);
      toast.success("Download started!");
    } catch (error) {
      console.error("Download failed", error);
      toast.error("Failed to download file");
    }
  };

  const downloadDocument = async (type) => {
    try {
      const token = localStorage.getItem("token");
      const res = await axios.get(`${import.meta.env.VITE_API_BASE_URL_KYC}/download/${profile.customerId}/${type}`, {
        responseType: 'blob',
        headers: {
          Authorization: `Bearer ${token}`
        }
      });

      const url = window.URL.createObjectURL(new Blob([res.data]));
      const link = document.createElement('a');
      link.href = url;
      link.setAttribute('download', `${type}_${profile.fullName || 'document'}.pdf`);
      document.body.appendChild(link);
      link.click();
      link.remove();
    } catch (err) {
      toast.error('Download failed');
    }
  };

  return (
    <button
      onClick={handleDownload}
      className="flex items-center gap-2 px-4 py-2 bg-blue-600 text-white font-medium rounded-lg shadow hover:bg-blue-700 transition"
    >
      <ArrowDownTrayIcon className="w-5 h-5" />
      Download {docType}
    </button>
  );
};

export default DownloadButton;
