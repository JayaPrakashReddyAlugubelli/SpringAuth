import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { homeAPI } from '../services/api';
import './Home.css';

const Home: React.FC = () => {
  const { user, logout } = useAuth();
  const navigate = useNavigate();
  const [welcomeMessage, setWelcomeMessage] = useState('');
  const [profile, setProfile] = useState<any>(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const fetchData = async () => {
      try {
        const [welcomeResponse, profileResponse] = await Promise.all([
          homeAPI.getWelcome(),
          homeAPI.getProfile()
        ]);

        if (welcomeResponse.success) {
          setWelcomeMessage(welcomeResponse.data.message);
        }

        if (profileResponse.success) {
          setProfile(profileResponse.data);
        }
      } catch (error) {
        console.error('Error fetching data:', error);
      } finally {
        setLoading(false);
      }
    };

    fetchData();
  }, []);

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  if (loading) {
    return (
      <div className="home-container">
        <div className="loading">Loading...</div>
      </div>
    );
  }

  return (
    <div className="home-container">
      <div className="home-header">
        <h1>Welcome to Dashboard</h1>
        <button onClick={handleLogout} className="logout-button">
          Logout
        </button>
      </div>

      <div className="home-content">
        <div className="welcome-section">
          <h2>{welcomeMessage}</h2>
          <p>Hello, <strong>{user?.username}</strong>!</p>
        </div>

        {profile && (
          <div className="profile-section">
            <h3>Your Profile</h3>
            <div className="profile-info">
              <p><strong>Username:</strong> {profile.username}</p>
              <p><strong>Email:</strong> {user?.email}</p>
              <p><strong>Role:</strong> {profile.role}</p>
            </div>
          </div>
        )}

        <div className="features-section">
          <h3>Features</h3>
          <ul>
            <li>✅ JWT Authentication</li>
            <li>✅ OTP Verification</li>
            <li>✅ Protected Routes</li>
            <li>✅ User Profile</li>
            <li>✅ Secure API Endpoints</li>
          </ul>
        </div>
      </div>
    </div>
  );
};

export default Home; 