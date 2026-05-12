import axios from 'axios';

const API_URL = process.env.NEXT_PUBLIC_API_URL || 'http://localhost:8080';

const api = axios.create({
  baseURL: API_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

// Request interceptor to add auth token
api.interceptors.request.use(
  (config) => {
    if (typeof window !== 'undefined') {
      const token = localStorage.getItem('access_token');
      if (token) {
        config.headers.Authorization = `Bearer ${token}`;
      }
    }
    return config;
  },
  (error) => Promise.reject(error)
);

// Response interceptor to handle errors
api.interceptors.response.use(
  (response) => response,
  async (error) => {
    if (error.response?.status === 401) {
      // Token expired, try to refresh
      try {
        const refreshToken = localStorage.getItem('refresh_token');
        const response = await axios.post(`${API_URL}/api/auth/refresh`, {
          refreshToken,
        });

        const { access_token, refresh_token } = response.data;
        localStorage.setItem('access_token', access_token);
        localStorage.setItem('refresh_token', refresh_token);

        // Retry the original request
        error.config.headers.Authorization = `Bearer ${access_token}`;
        return api.request(error.config);
      } catch (refreshError) {
        // Refresh failed, clear tokens and redirect to login
        localStorage.removeItem('access_token');
        localStorage.removeItem('refresh_token');
        if (typeof window !== 'undefined') {
          window.location.href = '/login';
        }
        return Promise.reject(refreshError);
      }
    }
    return Promise.reject(error);
  }
);

// Auth API
export const authApi = {
  login: (email: string, password: string) =>
    api.post('/api/auth/login', { email, password }),

  register: (data: any) =>
    api.post('/api/auth/register', data),

  logout: () =>
    api.post('/api/auth/logout'),

  refreshToken: (refreshToken: string) =>
    api.post('/api/auth/refresh', { refreshToken }),

  getCurrentUser: () =>
    api.get('/api/auth/me'),
};

// Attendance API
export const attendanceApi = {
  checkIn: (qrCodeData: string) =>
    api.post('/api/attendance/check-in', { qrCodeData }),

  checkOut: () =>
    api.post('/api/attendance/check-out'),

  getMyRecords: (params?: any) =>
    api.get('/api/attendance/my-records', { params }),

  getRecordByDate: (date: string) =>
    api.get(`/api/attendance/records/${date}`),

  getStatistics: () =>
    api.get('/api/attendance/statistics'),
};

// Leave API
export const leaveApi = {
  requestLeave: (data: any) =>
    api.post('/api/leave/request', data),

  getMyRequests: () =>
    api.get('/api/leave/my-requests'),

  getPendingRequests: () =>
    api.get('/api/leave/pending'),

  approveRequest: (id: number) =>
    api.put(`/api/leave/${id}/approve`),

  rejectRequest: (id: number, reason: string) =>
    api.put(`/api/leave/${id}/reject`, { rejectionReason: reason }),
};

// Admin API
export const adminApi = {
  getUsers: (params?: any) =>
    api.get('/api/admin/users', { params }),

  getAttendance: (params?: any) =>
    api.get('/api/admin/attendance', { params }),

  getReports: (params?: any) =>
    api.get('/api/admin/reports', { params }),

  generateQRCodes: (userId: string) =>
    api.post('/api/admin/qr/generate', { userId }),

  getDepartments: () =>
    api.get('/api/admin/departments'),
};

export default api;