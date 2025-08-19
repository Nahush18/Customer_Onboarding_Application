import React, { useEffect, useState, useContext } from "react";
import axios from "axios";
import { AuthContext } from "../AuthConext";
import { useParams } from "react-router-dom";

import { getDocument, GlobalWorkerOptions } from "pdfjs-dist";
import workerSrc from "pdfjs-dist/build/pdf.worker.min?url";

import AcceptButton from "../Component/Buttons/AcceptButton";
import RejectButton from "../Component/Buttons/RejectButton";
import RejectModal from "../Component/Buttons/RejectModal";
import DocumentUploadForm from "../Component/DocumentUploadForm";
import DocumentPreviewModal from "../Component/Buttons/DocumentPreviewModal";

GlobalWorkerOptions.workerSrc = workerSrc;

const KycDocumentPreview = ({ doc = [], onDocsUpdated }) => {
  const { id: contextId, token, role } = useContext(AuthContext);
  const { id: routeId } = useParams();
  const customerRef = routeId || contextId;

  const [fileUrls, setFileUrls] = useState({});
  const [pdfError, setPdfError] = useState({});
  const [pdfImages, setPdfImages] = useState({});
  const [rejectModal, setRejectModal] = useState(null);
  const [submitting, setSubmitting] = useState(false);
  const [showReloadForm, setShowReloadForm] = useState(false);
  const [previewDoc, setPreviewDoc] = useState(null);

  const normalizedDocs = Array.isArray(doc) ? doc : [];
  const anyRejected = normalizedDocs.some((d) => d.status === "REJECTED");

  useEffect(() => {
    const urls = {};
    const pdfImgs = {};

    const fetchFiles = async () => {
      for (const item of normalizedDocs) {
        try {
          const apiUrl = `${import.meta.env.VITE_API_BASE_URL_KYC}/view/${customerRef}/${item.documentType}`;
          const response = await axios.get(apiUrl, {
            responseType: "blob",
            headers: { Authorization: `Bearer ${token}` },
          });

          const isPDF = item.fileName?.toLowerCase().endsWith(".pdf");
          const blobType = isPDF ? "application/pdf" : response.data.type;
          const blob = new Blob([response.data], { type: blobType });
          const objectUrl = URL.createObjectURL(blob);
          urls[item.documentType] = objectUrl;

          if (isPDF) {
            try {
              const arrayBuffer = await response.data.arrayBuffer();
              const pdf = await getDocument({ data: arrayBuffer }).promise;
              const page = await pdf.getPage(1);
              const viewport = page.getViewport({ scale: 1.5 });
              const canvas = document.createElement("canvas");
              const context = canvas.getContext("2d");
              canvas.height = viewport.height;
              canvas.width = viewport.width;

              await page.render({ canvasContext: context, viewport }).promise;
              const image = canvas.toDataURL();
              pdfImgs[item.documentType] = [image];
            } catch (error) {
              console.error("PDF render error:", error);
            }
          }
        } catch (error) {
          console.error(`Fetch failed for ${item.documentType}:`, error);
        }
      }

      setFileUrls(urls);
      setPdfImages(pdfImgs);
    };

    if (normalizedDocs.length > 0 && token) {
      fetchFiles();
    }

    return () => {
      Object.values(fileUrls).forEach((url) => URL.revokeObjectURL(url));
    };
  }, [normalizedDocs, token, customerRef]);

  const handleIframeError = (documentType) => {
    setPdfError((prev) => ({ ...prev, [documentType]: true }));
  };

  const handleRejectSubmit = async (reason) => {
    if (!rejectModal?.docType || submitting) return;

    setSubmitting(true);

    try {
      // Show toast or feedback (optional)
      console.log("Rejecting...");

      await axios.post(
        `${import.meta.env.VITE_API_BASE_URL_KYC}/reject`,
        {
          customerReferenceId: customerRef,
          documentType: rejectModal.docType,
          reason,
        },
        {
          headers: { Authorization: `Bearer ${token}` },
        }
      );

      // Update status locally
      const updatedDocs = normalizedDocs.map((doc) =>
        doc.documentType === rejectModal.docType
          ? { ...doc, status: "REJECTED" }
          : doc
      );

      if (onDocsUpdated) {
        onDocsUpdated(updatedDocs);
      }

      // Close modal
      setRejectModal(null);
    } catch (error) {
      console.error("Reject failed:", error);
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="space-y-6">
      {normalizedDocs.length === 0 ? (
        <p className="text-gray-500 text-center">No documents to preview.</p>
      ) : (
        normalizedDocs.map((item, idx) => {
          const { documentType, fileName, status } = item;
          const fileUrl = fileUrls[documentType];
          const isPDF = fileName?.toLowerCase().endsWith(".pdf");
          const hasError = pdfError[documentType];
          const pdfImage = pdfImages[documentType];

          return (
            <div key={idx} className="border rounded shadow p-4 bg-white">
              <div className="flex justify-between items-center mb-2">
                <h2 className="font-semibold text-indigo-700">{documentType}</h2>
                <span
                  className={
                    status === "VERIFIED"
                      ? "text-green-600"
                      : status === "REJECTED"
                        ? "text-red-600"
                        : "text-yellow-600"
                  }
                >
                  {status === "VERIFIED"
                    ? "✅ Verified"
                    : status === "REJECTED"
                      ? "❌ Rejected"
                      : "⏳ Pending"}
                </span>
              </div>

              {!fileUrl ? (
                <p className="text-gray-500">Loading...</p>
              ) : isPDF ? (
                <>
                  {pdfImage?.length > 0 ? (
                    <img
                      src={pdfImage[0]}
                      alt={`${documentType} PDF Preview`}
                      className="w-full max-h-[500px] object-contain rounded border cursor-pointer"
                      onClick={() =>
                        setPreviewDoc({
                          url: fileUrl,
                          type: documentType,
                          fileName,
                        })
                      }
                    />
                  ) : !hasError ? (
                    <embed
                      src={`${fileUrl}#toolbar=0`}
                      type="application/pdf"
                      width="100%"
                      height="500px"
                      className="rounded border cursor-pointer"
                      onClick={() =>
                        setPreviewDoc({
                          url: fileUrl,
                          type: documentType,
                          fileName,
                        })
                      }
                      onError={() => handleIframeError(documentType)}
                    />
                  ) : (
                    <div className="text-center text-gray-600">
                      PDF failed to render.{" "}
                      <a
                        href={fileUrl}
                        target="_blank"
                        rel="noopener noreferrer"
                        className="text-blue-600 underline"
                      >
                        Open in new tab
                      </a>
                    </div>
                  )}
                </>
              ) : (
                <img
                  src={fileUrl}
                  alt={fileName || "Document Preview"}
                  className="w-full max-h-[500px] object-contain rounded border cursor-pointer"
                  onClick={() =>
                    setPreviewDoc({
                      url: fileUrl,
                      type: documentType,
                      fileName,
                    })
                  }
                />
              )}

              {role === "ADMIN" && (
                <div className="mt-4">
                  {status === "VERIFIED" ? (
                    <span className="text-green-600 font-semibold text-lg">✔️ Accepted</span>
                  ) : status === "REJECTED" ? (
                    <span className="text-red-600 font-semibold text-lg">❌ Rejected</span>
                  ) : (
                    <div className="flex gap-3 items-center">
                      {item.accepting ? (
                        <span className="text-yellow-600 font-semibold text-lg">⏳ Accepting...</span>
                      ) : (
                        <>
                          <AcceptButton
                            customerRef={customerRef}
                            docType={documentType}
                            onStart={() => setPreviewDoc(null)}
                            onSuccess={() => {
                              item.status = "VERIFIED";
                            }}
                          />

                          <RejectButton
                            customerRef={customerRef}
                            docType={documentType}
                            onSuccess={() => {
                              item.status = "REJECTED";
                            }}
                          />
                        </>
                      )}
                    </div>
                  )}
                </div>
              )}
            </div>
          );
        })
      )}

      {role === "CUSTOMER" && anyRejected && !showReloadForm && (
        <div className="my-4 text-center">
          <button
            onClick={() => setShowReloadForm(true)}
            className="bg-yellow-500 hover:bg-yellow-600 text-white px-6 py-3 rounded"
          >
            Re-upload Documents
          </button>
        </div>
      )}

      {showReloadForm && (
        <DocumentUploadForm
          docs={normalizedDocs.filter((d) => d.status === "REJECTED")}
          onUploadComplete={(updatedDocs) => {
            setShowReloadForm(false);
            const merged = normalizedDocs.map((doc) => {
              const updated = updatedDocs.find((d) => d.documentType === doc.documentType);
              return updated || doc;
            });
            onDocsUpdated(merged);
          }}
            maindoc = {normalizedDocs}
        />
      )}


      {rejectModal && (
        <RejectModal
          onClose={() => setRejectModal(null)}
          onSubmit={handleRejectSubmit}
          submitting={submitting}
        />
      )}

      {previewDoc && (
        <DocumentPreviewModal
          fileUrl={previewDoc.url}
          documentType={previewDoc.type}
          fileName={previewDoc.fileName}
          onClose={() => {
            URL.revokeObjectURL(previewDoc.url);
            setPreviewDoc(null);
          }}
        />
      )}
    </div>
  );
};

export default KycDocumentPreview;