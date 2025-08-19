import React, { useEffect, useRef, useState } from "react";

const DocumentPreviewModal = ({ fileUrl, onClose, documentType, fileName }) => {
  const modalRef = useRef();
  const isPDF = fileName?.toLowerCase().endsWith(".pdf");
  const [pdfFailed, setPdfFailed] = useState(false);

  useEffect(() => {
    const handleClickOutside = (event) => {
      if (modalRef.current && !modalRef.current.contains(event.target)) {
        URL.revokeObjectURL(fileUrl);
        onClose();
      }
    };

    document.addEventListener("mousedown", handleClickOutside);
    return () => {
      document.removeEventListener("mousedown", handleClickOutside);
    };
  }, [fileUrl, onClose]);

  if (!fileUrl) return null;

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center backdrop-blur-sm bg-black/30">
      <div
        ref={modalRef}
        className="bg-white p-6 rounded shadow-lg max-w-3xl w-full relative overflow-y-auto max-h-[90vh]"
      >
        <button
          onClick={() => {
            URL.revokeObjectURL(fileUrl);
            onClose();
          }}
          className="absolute top-2 right-2 text-xl font-bold text-gray-600 hover:text-black"
        >
          &times;
        </button>
        <h2 className="text-lg font-semibold mb-4">Preview: {documentType}</h2>

        {isPDF ? (
          !pdfFailed ? (
            <iframe
              src={`${fileUrl}#toolbar=0`}
              width="100%"
              height="500px"
              className="rounded border"
              onError={() => setPdfFailed(true)}
              title="PDF Preview"
            />
          ) : (
            <div className="text-center text-gray-600">
              PDF failed to load.{" "}
              <a
                href={fileUrl}
                target="_blank"
                rel="noopener noreferrer"
                className="text-blue-600 underline"
              >
                Open in new tab
              </a>
            </div>
          )
        ) : (
          <img
            src={fileUrl}
            alt={fileName || "Document Preview"}
            className="w-full max-h-[500px] object-contain rounded border"
          />
        )}
      </div>
    </div>
  );
};

export default DocumentPreviewModal;
