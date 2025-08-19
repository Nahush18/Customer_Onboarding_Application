// src/Component/Dashboard/LoadingError.jsx
import React from 'react';

const LoadingError = ({ loading, error }) => {
  if (loading) {
    return <div className="text-center text-xl py-20 text-gray-600">Loading profile...</div>;
  }

  if (error) {
    return <div className="text-center text-red-600 py-20 text-xl">{error}</div>;
  }

  return null;
};

export default LoadingError;
