import React, { useEffect, useRef } from "react";

const RejectModal = ({ onClose, onSubmit, submitting }) => {
  const modalRef = useRef();
  const textareaRef = useRef();

  useEffect(() => {
    const handleClickOutside = (e) => {
      if (modalRef.current && !modalRef.current.contains(e.target)) {
        onClose();
      }
    };
    document.addEventListener("mousedown", handleClickOutside);
    return () => document.removeEventListener("mousedown", handleClickOutside);
  }, [onClose]);

  useEffect(() => {
    textareaRef.current?.focus();
  }, []);

  const handleSubmit = (e) => {
    e.preventDefault();
    const reason = textareaRef.current?.value.trim();
    if (reason) {
      onSubmit(reason);
    }
  };

  const handleKeyDown = (e) => {
    if (e.key === "Enter" && !e.shiftKey) {
      e.preventDefault();
      const reason = textareaRef.current?.value.trim();
      if (reason) {
        onSubmit(reason);
      }
    }
  };

  return (
    <div className="fixed inset-0 bg-black/30 backdrop-blur-sm flex items-center justify-center z-50">
      <div
        ref={modalRef}
        className="bg-white p-6 rounded shadow-lg w-full max-w-md animate-fade-in"
      >
        <h2 className="text-lg font-semibold mb-4 text-red-600">Reason for Rejection</h2>
        <form onSubmit={handleSubmit}>
          <textarea
            ref={textareaRef}
            name="reason"
            rows="4"
            className="w-full border rounded p-2 mb-4"
            placeholder="Enter reason..."
            required
            onKeyDown={handleKeyDown}
          />
          <div className="flex justify-end gap-3">
            <button
              type="button"
              onClick={onClose}
              className="px-4 py-2 bg-gray-300 rounded hover:bg-gray-400"
              disabled={submitting}
            >
              Cancel
            </button>
            <button
              type="submit"
              className="px-4 py-2 bg-red-600 text-white rounded hover:bg-red-700"
              disabled={submitting}
            >
              {submitting ? "Submitting..." : "Submit"}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
};

export default RejectModal;
