import React, { useCallback, useState, useRef } from "react";
import { useDropzone } from "react-dropzone";

const FileUploader = ({ fieldChange, mediaUrl }) => {
  const [file, setFile] = useState([]);
  const [fileUrl, setFileUrl] = useState(mediaUrl);
  const fileInputRef = useRef();

  const convertFileToUrl = (file) => URL.createObjectURL(file);

  const onDrop = useCallback(
    (acceptedFiles) => {
      setFile(acceptedFiles);
      fieldChange(acceptedFiles);
      setFileUrl(convertFileToUrl(acceptedFiles[0]));
    },
    [fieldChange]
  );

  const { getRootProps, getInputProps } = useDropzone({
    onDrop,
    accept: { "image/*": [".png", ".jpeg", ".jpg"] },
  });

  return (
    <div
      {...getRootProps()}
      className="flex flex-col justify-center bg-[#F3F4F6] border border-gray-300 rounded-xl cursor-pointer transition hover:shadow-lg"
    >
      <input {...getInputProps()} className="hidden" />

      {fileUrl ? (
        <>
          <div className="flex justify-center w-full p-5 lg:p-10">
            <img
              src={fileUrl}
              alt="Preview"
              className="h-80 lg:h-[480px] w-full rounded-2xl object-contain"
            />
          </div>
          <p className="text-gray-500 text-center text-sm font-medium w-full p-4 border-t border-gray-300">
            Click or drag photo to replace
          </p>
        </>
      ) : (
        <div className="flex flex-col items-center justify-center p-7 h-80 lg:h-[612px]">
          <img
            src="https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcT_XUPrlJPqFS94uiPxXcw_bLVnlRI9X_RFuA&s"
            width={96}
            height={77}
            alt="upload placeholder"
          />
          <h3 className="text-lg font-medium text-gray-700 mt-6 mb-2">
            Drag photo here
          </h3>
          <p className="text-sm text-gray-500 mb-6">SVG, PNG, JPG</p>

          <button
            type="button"
            onClick={() => fileInputRef.current.click()}
            className="bg-blue-500 hover:bg-blue-600 text-white px-5 py-3 rounded-md shadow-sm"
          >
            Select from computer
          </button>

          <input
            type="file"
            ref={fileInputRef}
            onChange={(e) => onDrop(e.target.files)}
            className="hidden"
          />
        </div>
      )}
    </div>
  );
};

export default FileUploader;
