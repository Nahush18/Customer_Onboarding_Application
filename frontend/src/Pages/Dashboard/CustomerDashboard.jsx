import React, { useState, useEffect, useContext } from 'react';
import axios from 'axios';
import { AuthContext } from '../../AuthConext';
import { toast } from 'react-toastify';

import LoadingError from '../../Component/LoadingError';
import DocumentUploadForm from '../../Component/DocumentUploadForm';
import KycDocumentPreview from '../../Component/KycDocumentPreview';
import LogoutButton from '../../Component/Buttons/LogoutButton';
import ProfileDetails from '../../Component/Subcomponnets/ProfileDetails';

const CustomerDashboard = () => {
  const { id, token } = useContext(AuthContext);
  const [profile, setProfile] = useState(null);
  const [docs, setDocs] = useState([]);
  const [account, setAccount] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const fetchData = async () => {
    if (!id || !token) return;

    setLoading(true);
    try {
      const [resProfile, resDocs] = await Promise.all([
        axios.get(`${import.meta.env.VITE_API_BASE_URL_CUSTOMER}/customers/${id}`, {
          headers: { Authorization: `Bearer ${token}` },
        }),
        axios.get(`${import.meta.env.VITE_API_BASE_URL_KYC}/${id}`, {
          headers: { Authorization: `Bearer ${token}` },
        }),
      ]);
     
      setProfile(resProfile.data);
      setDocs(resDocs.data || []);

     if (resProfile.data.kycStatus === 'VERIFIED') {
        
       try {
          const response = await axios.get(
            `${import.meta.env.VITE_API_BASE_URL_ACCOUNT}/${resProfile.data.customerId}`,
            {
              headers: { Authorization: `Bearer ${token}` },
            }
          );
          console.log(response)
          setAccount(response.data);
        } catch (err) {
          setError(err.message || 'Failed to fetch account');
        
      };
    }
    } catch (err) {
      console.error(err);
      setError('Error fetching data');
      toast.error('Failed to load data.');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchData();
  }, [id, token]);

  if (!id || !token || loading || !profile?.fullName) {
    return <LoadingError loading={loading} error={error} />;
  }

  return (
    <div className="min-h-screen bg-gradient-to-br from-indigo-50 to-white py-10 px-4">
      <div className="max-w-5xl mx-auto bg-white shadow-xl rounded-xl p-8 relative transition-all duration-300">
        
        <div className="flex justify-between items-center mb-6">
          <h1 className="text-4xl font-extrabold text-indigo-700 tracking-tight">
            Welcome, {profile.fullName}
          </h1>
          <LogoutButton />
        </div>


        <ProfileDetails profile={profile} account={account} />

        {/* Documents */}
        <div className="mt-4">
          {docs.length === 0 ? (
            <DocumentUploadForm docs={[]} onUploadComplete={setDocs} />
          ) : (
            <KycDocumentPreview
              doc={docs}
              id={profile.customerId}
              profile={profile}
            />
          )}
        </div>
      </div>
    </div>
  );
};

export default CustomerDashboard;
