import React, { useState } from 'react';
import { useNavigate, Link } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { authAPI } from '../services/api';
import OtpPopup from './OtpPopup';
import './Login.css';

const Login: React.FC = () => {
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [showOtpPopup, setShowOtpPopup] = useState(false);
  const [currentUsername, setCurrentUsername] = useState('');

  const navigate = useNavigate();
  const { login } = useAuth();

  const handleLogin = async (e: React.FormEvent) => {
    e.preventDefault();
    setLoading(true);
    setError('');

    try {
      const response = await authAPI.login({ username, password });
      if (response.success) {
        setCurrentUsername(username);
        setShowOtpPopup(true);
      } else {
        setError(response.message);
      }
    } catch (err: any) {
      const errorMessage = err.response?.data?.message || 'Login failed. Please try again.';
      // Check if user doesn't exist and provide registration link
      if (errorMessage.toLowerCase().includes('user not found') || 
          errorMessage.toLowerCase().includes('invalid username') ||
          errorMessage.toLowerCase().includes('user does not exist')) {
        setError('User not found. Please register first or check your credentials.');
      } else {
        setError(errorMessage);
      }
    } finally {
      setLoading(false);
    }
  };

  const handleOtpSuccess = (token: string, userData: { username: string; email: string }) => {
    login(token, userData);
    navigate('/home');
  };

  const handleOtpClose = () => {
    setShowOtpPopup(false);
    setCurrentUsername('');
  };

  return (
    <div className="login-container">
      <div className="login-card">
        <h1>Login</h1>
        <form onSubmit={handleLogin} className="login-form">
          <div className="form-group">
            <label htmlFor="username">Username</label>
            <input
              type="text"
              id="username"
              value={username}
              onChange={(e) => setUsername(e.target.value)}
              required
              placeholder="Enter your username"
            />
          </div>
          <div className="form-group">
            <label htmlFor="password">Password</label>
            <input
              type="password"
              id="password"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              required
              placeholder="Enter your password"
            />
          </div>
          {error && (
            <div className="error-message">
              {error}
              {error.toLowerCase().includes('user not found') && (
                <div className="register-suggestion">
                  <Link to="/register">Click here to register</Link>
                </div>
              )}
            </div>
          )}
          <button type="submit" disabled={loading} className="login-button">
            {loading ? 'Logging in...' : 'Login'}
          </button>
        </form>
        <div className="register-link">
          New Employee? <Link to="/register">Register here</Link>
        </div>
      </div>
      {showOtpPopup && (
        <OtpPopup
          username={currentUsername}
          onSuccess={handleOtpSuccess}
          onClose={handleOtpClose}
        />
      )}
    </div>
  );
};

export default Login; 