import React, { useState, useRef, useContext } from "react";
import axios from "axios";
import { toast } from "react-toastify";
import DropzoneField from "./DropzoneField";
import { AuthContext } from "../AuthConext";
const ALL_DOC_TYPES = ["AADHAAR", "PAN", "PHOTO"];
const DocumentUploadForm = ({ docs = [], maindoc = [] }) => {
  const [updatedDocs, setUpdatedDocs] = useState({});
  const [submitting, setSubmitting] = useState(false);
  const inputRefs = useRef({});
  const { id, token } = useContext(AuthContext);
  const fetchBlobFromUrl = async (url, fileName, type) => {
    try {
      const response = await fetch(url);
      if (!response.ok) throw new Error(`Failed to fetch ${fileName}`);
      const blob = await response.blob();
      return new File([blob], fileName, { type: blob.type || type });
    } catch (error) {
      console.warn(`Skipping ${fileName}: unable to fetch existing file`);
      return null;
    }
  };
  const handleSubmit = async (e) => {
    e.preventDefault();
    setSubmitting(true);
    const formData = new FormData();
    try {
      for (const docType of ALL_DOC_TYPES) {
        const updatedFile = updatedDocs[docType];
        const mainDocEntry = maindoc.find((d) => d.documentType === docType);
        if (updatedFile instanceof File) {
          formData.append(docType.toLowerCase(), updatedFile);
        } else if (mainDocEntry?.filePath) {
          const url = `${import.meta.env.VITE_API_BASE_URL}/${mainDocEntry.filePath.replace(/\\/g, "/")}`;
          const blobFile = await fetchBlobFromUrl(url, mainDocEntry.fileName);
          if (blobFile) {
            formData.append(docType.toLowerCase(), blobFile);
          } else {
            toast.error(`Unable to fetch existing ${docType} file`);
            return;
          }
        } else {
          toast.error(`Missing ${docType} file`);
          return;
        }
      }
      formData.append("customerReferenceId", id);
      await axios.post(`${import.meta.env.VITE_API_BASE_URL_KYC}/upload`, formData, {
        headers: {
          Authorization: `Bearer ${token}`,
          "Content-Type": "multipart/form-data",
        },
      });
      toast.success(":white_check_mark: Documents uploaded successfully");
      window.location.reload();
    } catch (error) {
      console.error("Upload failed:", error);
      toast.error(":x: Upload failed. Please check all documents.");
    } finally {
      setSubmitting(false);
    }
  };
  const isRejected = (type) =>
    docs.find((d) => d.documentType === type)?.status === "REJECTED";
  return (
    <form onSubmit={handleSubmit} className="space-y-6">
      {ALL_DOC_TYPES.map((docType) => {
        if (!inputRefs.current[docType]) {
          inputRefs.current[docType] = React.createRef();
        }
        let allowedTypes, acceptText;
        if (docType === "AADHAAR" || docType === "PAN") {
          allowedTypes = ["application/pdf", "image/jpeg", "image/png"];
          acceptText = "PDF, JPG, PNG";
        } else if (docType === "PHOTO") {
          allowedTypes = ["image/jpeg", "image/png"];
          acceptText = "JPG, PNG";
        } else {
          allowedTypes = ["application/pdf"];
          acceptText = "PDF";
        }
        const fileObj = updatedDocs[docType];
        const isImage =
          typeof fileObj === "string"
            ? /\.(jpg|jpeg|png)$/i.test(fileObj)
            : fileObj?.type?.startsWith("image/");
        const shouldShowDropzone = docs.length === 0 || isRejected(docType);
        return (
          <div key={docType}>
            {shouldShowDropzone ? (
              <DropzoneField
                label={`Upload ${docType}`}
                file={fileObj instanceof File ? fileObj : null}
                setFile={(f) =>
                  setUpdatedDocs((prev) => ({
                    ...prev,
                    [docType]: f,
                  }))
                }
                inputRef={inputRefs.current[docType]}
                acceptType={allowedTypes}
                acceptText={acceptText}
                isImage={isImage}
              />
            ) : (
              <p className="text-sm text-gray-700"></p>
            )}
          </div>
        );
      })}
      <button
        type="submit"
        disabled={submitting}
        className="bg-green-600 hover:bg-green-700 text-white px-6 py-3 rounded font-semibold"
      >
        {submitting ? ":hourglass_flowing_sand: Uploading..." : ":outbox_tray: Submit"}
      </button>
    </form>
  );
};
export default DocumentUploadForm;