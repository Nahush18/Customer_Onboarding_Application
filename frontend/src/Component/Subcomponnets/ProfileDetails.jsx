import axios from 'axios';
import React, { useState, useEffect, useContext } from 'react';
import { AuthContext } from '../../AuthConext';

export default function ProfileDetails({ profile , account }) {
  const [showFullAddress, setShowFullAddress] = useState(false);
  
  const [error, setError] = useState(null);
  const { token } = useContext(AuthContext);


  const renderInfoCard = (label, value) => (
    <div className="bg-gray-50 p-4 rounded-lg shadow-sm hover:shadow-md transition">
      <p className="text-xs text-gray-500 uppercase font-semibold mb-1">{label}</p>
      <p className="text-base font-medium break-words">{value || 'N/A'}</p>
    </div>
  );

  
  return (
    <div className="text-gray-700 text-sm">
      {/* Profile Info Section */}
      <section className="mb-12">
        <h2 className="text-lg font-semibold text-gray-800 mb-4 flex items-center gap-2">
          👤 Personal Details
        </h2>
        <div className="grid grid-cols-1 sm:grid-cols-2 md:grid-cols-3 gap-6">
          {renderInfoCard('Customer ID', profile.customerId)}
          {renderInfoCard('Email', profile.email)}
          {renderInfoCard('Phone', profile.phone)}
          {renderInfoCard('DOB', profile.dob)}
          <div
            className="bg-gray-50 p-4 rounded-lg shadow-sm hover:shadow-md transition cursor-pointer"
            onClick={() => setShowFullAddress(!showFullAddress)}
          >
            <p className="text-xs text-gray-500 uppercase font-semibold mb-1">Address</p>
            <p className="text-base font-medium break-words">
              {showFullAddress || profile.address.length <= 50
                ? profile.address
                : `${profile.address.slice(0, 50)}...`}
            </p>
            {profile.address.length > 50 && (
              <p className="text-xs text-indigo-500 mt-1 underline">
                {showFullAddress ? 'Show less' : 'Show full'}
              </p>
            )}
          </div>
          {renderInfoCard('AADHAAR', profile.aadhaar)}
          {renderInfoCard('PAN', profile.pan)}
          {renderInfoCard('Created At', new Date(profile.createdAt).toLocaleString())}
          <div className="bg-gray-50 p-4 rounded-lg shadow-sm hover:shadow-md transition flex items-center justify-between">
            <div>
              <p className="text-xs text-gray-500 uppercase font-semibold mb-1">KYC Status</p>
              <p className="text-base font-medium">{profile.kycStatus}</p>
            </div>
            <span
              className={`px-3 py-1 rounded-full text-xs font-bold ${
                profile.kycStatus === 'VERIFIED'
                  ? 'bg-green-100 text-green-700'
                  : profile.kycStatus === 'REJECTED'
                  ? 'bg-red-100 text-red-700'
                  : 'bg-yellow-100 text-yellow-700'
              }`}
            >
              {profile.kycStatus}
            </span>
          </div>
        </div>
      </section>

      <hr className="border-t border-gray-300 my-10" />
     {profile.kycStatus === 'VERIFIED' && (
        <section className="mb-12">
          <h2 className="text-lg font-semibold text-gray-800 mb-4 flex items-center gap-2">
            🏦 Bank Account Details
          </h2>

          { account ? (
            <div className="grid grid-cols-1 sm:grid-cols-2 md:grid-cols-3 gap-6">
              {renderInfoCard('Account Number', account.accountNumber)}
              {renderInfoCard('Account Type', account.accountType)}
              {renderInfoCard('Balance', `₹${account.balance.toFixed(2)}`)}
              {renderInfoCard('Status', account.status)}
              {renderInfoCard('Customer Ref ID', account.customerReferenceId)}
              {renderInfoCard('Created At', new Date(account.createdAt).toLocaleString())}
              {renderInfoCard('IFSC Code', "UNSB0001234")}
              {renderInfoCard('Branch', "Kothrud")}
            </div>
          ) : (
            <p className="text-sm text-gray-500">No account details available.</p>
          )}
        </section>
      )}

      <hr className="border-t border-gray-300 my-8" />
    </div>
  );
}
