import { CloudArrowUpIcon } from '@heroicons/react/24/outline';
import React, { useEffect, useState } from 'react';

const DropzoneField = ({
  label,
  file,
  setFile,
  inputRef,
  acceptType = ['application/pdf'],
  acceptText = 'PDF',
  isImage = false,
}) => {
  const safeAcceptType = Array.isArray(acceptType) ? acceptType : ['application/pdf'];
  const safeAcceptText = typeof acceptText === 'string' ? acceptText : 'PDF';

  const [previewUrl, setPreviewUrl] = useState(null);

  useEffect(() => {
    if (file && isImage) {
      const url = URL.createObjectURL(file);
      setPreviewUrl(url);
      return () => {
        URL.revokeObjectURL(url);
      };
    } else {
      setPreviewUrl(null);
    }
  }, [file, isImage]);

  const normalizeType = (type) => type.replace('jpg', 'jpeg');

  const handleFile = (selectedFile) => {
    if (!selectedFile) return;

    const normalizedType = normalizeType(selectedFile.type);
    const isValid = safeAcceptType.some(
      (type) => normalizeType(type) === normalizedType
    );

    if (!isValid) {
      alert(`Invalid file type. Allowed: ${safeAcceptText}`);
      return;
    }

    setFile(selectedFile);
  };

  return (
    <div
      className="w-full h-44 flex flex-col items-center justify-center gap-2 border-2 border-dashed border-gray-300 hover:border-indigo-400 bg-white rounded-lg shadow-sm cursor-pointer transition"
      onClick={() => inputRef?.current?.click()}
      onDrop={(e) => {
        e.preventDefault();
        handleFile(e.dataTransfer.files[0]);
      }}
      onDragOver={(e) => e.preventDefault()}
      role="button"
      aria-label={`Upload ${label}`}
    >
      <input
        type="file"
        accept={safeAcceptType.join(',')}
        style={{ display: 'none' }}
        ref={inputRef}
        onChange={(e) => handleFile(e.target.files[0])}
      />

      {file ? (
        isImage && previewUrl ? (
          <img
            src={previewUrl}
            alt="Preview"
            className="h-20 w-20 object-cover rounded-full"
          />
        ) : (
          <p className="text-sm font-medium text-green-600">
            {file.name} ({(file.size / 1024).toFixed(1)} KB)
          </p>
        )
      ) : (
        <>
          <CloudArrowUpIcon className="h-8 w-8 text-indigo-500" />
          <p className="text-sm text-gray-600 text-center">
            {label} <br />
            <span className="text-xs text-gray-400">({safeAcceptText} only)</span>
          </p>
        </>
      )}
    </div>
  );
};

export default DropzoneField;
