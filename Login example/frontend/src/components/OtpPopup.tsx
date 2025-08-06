import React, { useState } from 'react';
import { authAPI } from '../services/api';
import './OtpPopup.css';

interface OtpPopupProps {
  username: string;
  onSuccess: (token: string, userData: { username: string; email: string }) => void;
  onClose: () => void;
}

const OtpPopup: React.FC<OtpPopupProps> = ({ username, onSuccess, onClose }) => {
  const [otp, setOtp] = useState('');
  const [loading, setLoading] = useState(false);
  const [resendLoading, setResendLoading] = useState(false);
  const [error, setError] = useState('');
  const [showResend, setShowResend] = useState(false);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setLoading(true);
    setError('');

    try {
      const response = await authAPI.verifyOtp({ username, otp });
      
      if (response.success && response.data) {
        onSuccess(response.data.token, {
          username: response.data.username,
          email: response.data.email,
        });
      } else {
        setError(response.message);
        // Show resend button if OTP is expired
        if (response.message.toLowerCase().includes('expired')) {
          setShowResend(true);
        }
      }
    } catch (err: any) {
      const errorMessage = err.response?.data?.message || 'OTP verification failed. Please try again.';
      setError(errorMessage);
      // Show resend button if OTP is expired
      if (errorMessage.toLowerCase().includes('expired')) {
        setShowResend(true);
      }
    } finally {
      setLoading(false);
    }
  };

  const handleResendOtp = async () => {
    setResendLoading(true);
    setError('');
    setShowResend(false);

    try {
      const response = await authAPI.resendOtp({ username });
      if (response.success) {
        setError('New OTP has been sent to your email. Please check and enter the new code.');
        setOtp(''); // Clear the old OTP input
      } else {
        setError(response.message);
      }
    } catch (err: any) {
      setError(err.response?.data?.message || 'Failed to resend OTP. Please try again.');
    } finally {
      setResendLoading(false);
    }
  };

  const handleClose = () => {
    if (!loading && !resendLoading) {
      onClose();
    }
  };

  return (
    <div className="otp-overlay" onClick={handleClose}>
      <div className="otp-popup" onClick={(e) => e.stopPropagation()}>
        <div className="otp-header">
          <h2>Enter OTP</h2>
          <button className="close-button" onClick={handleClose} disabled={loading || resendLoading}>
            ×
          </button>
        </div>
        
        <div className="otp-content">
          <p>We've sent a 6-digit OTP to your email address.</p>
          <p>Please enter it below to complete your login.</p>
          
          <form onSubmit={handleSubmit} className="otp-form">
            <div className="form-group">
              <label htmlFor="otp">OTP Code</label>
              <input
                type="text"
                id="otp"
                value={otp}
                onChange={(e) => setOtp(e.target.value.replace(/\D/g, '').slice(0, 6))}
                required
                placeholder="Enter 6-digit OTP"
                maxLength={6}
                pattern="[0-9]{6}"
              />
            </div>
            
            {error && <div className="error-message">{error}</div>}
            
            {showResend && (
              <div className="resend-section">
                <p className="resend-text">OTP has expired. Click below to get a new one.</p>
                <button 
                  type="button" 
                  onClick={handleResendOtp} 
                  disabled={resendLoading} 
                  className="resend-button"
                >
                  {resendLoading ? 'Sending...' : 'Resend OTP'}
                </button>
              </div>
            )}
            
            <div className="otp-buttons">
              <button type="button" onClick={handleClose} disabled={loading || resendLoading} className="cancel-button">
                Cancel
              </button>
              <button type="submit" disabled={loading || resendLoading || otp.length !== 6} className="verify-button">
                {loading ? 'Verifying...' : 'Verify OTP'}
              </button>
            </div>
          </form>
        </div>
      </div>
    </div>
  );
};

export default OtpPopup; 