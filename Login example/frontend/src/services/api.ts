import axios from 'axios';

const API_BASE_URL = 'http://localhost:8080/api';

const api = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

// Add token to requests if available
api.interceptors.request.use((config) => {
  const token = localStorage.getItem('token');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

// Add response interceptor for better error handling
api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      // Clear token on authentication error
      localStorage.removeItem('token');
      window.location.href = '/login';
    }
    return Promise.reject(error);
  }
);

export interface LoginRequest {
  username: string;
  password: string;
}

export interface OtpRequest {
  username: string;
  otp: string;
}

export interface ResendOtpRequest {
  username: string;
}

export interface RegisterRequest {
  username: string;
  password: string;
  email: string;
}

export interface ApiResponse<T> {
  success: boolean;
  message: string;
  data?: T;
}

export interface JwtResponse {
  token: string;
  type: string;
  username: string;
  email: string;
}

export const authAPI = {
  login: async (credentials: LoginRequest): Promise<ApiResponse<string>> => {
    const response = await api.post('/auth/login', credentials);
    return response.data;
  },

  verifyOtp: async (otpData: OtpRequest): Promise<ApiResponse<JwtResponse>> => {
    const response = await api.post('/auth/verify-otp', otpData);
    return response.data;
  },

  resendOtp: async (otpData: ResendOtpRequest): Promise<ApiResponse<string>> => {
    const response = await api.post('/auth/resend-otp', otpData);
    return response.data;
  },

  register: async (userData: RegisterRequest): Promise<ApiResponse<string>> => {
    const response = await api.post('/auth/register', userData);
    return response.data;
  },

  checkUsername: async (username: string): Promise<ApiResponse<{username: string, available: boolean, message: string}>> => {
    const response = await api.get(`/auth/check-username/${username}`);
    return response.data;
  },
};

export const homeAPI = {
  getWelcome: async (): Promise<ApiResponse<any>> => {
    const response = await api.get('/home/welcome');
    return response.data;
  },

  getProfile: async (): Promise<ApiResponse<any>> => {
    const response = await api.get('/home/profile');
    return response.data;
  },
};

export default api; 