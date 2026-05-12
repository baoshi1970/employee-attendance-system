'use client';

import { useEffect, useState } from 'react';
import { api } from '@/lib/api';

interface DashboardStats {
  todayPresent: number;
  todayAbsent: number;
  monthlyHours: number;
  pendingLeaves: number;
}

export default function EmployeeDashboard() {
  const [stats, setStats] = useState<DashboardStats>({
    todayPresent: 0,
    todayAbsent: 0,
    monthlyHours: 0,
    pendingLeaves: 0,
  });
  const [loading, setLoading] = useState(true);
  const [user, setUser] = useState<any>(null);

  useEffect(() => {
    const userData = localStorage.getItem('user');
    if (userData) {
      setUser(JSON.parse(userData));
    }

    fetchStats();
  }, []);

  const fetchStats = async () => {
    try {
      // Fetch today's attendance
      const attendanceResponse = await api.get('/attendance/today');
      const userData = JSON.parse(localStorage.getItem('user') || '{}');
      const todayRecord = attendanceResponse.data.find(
        (record: any) => record.user.id === userData.userId
      );

      // Fetch pending leaves
      const leavesResponse = await api.get(`/leave/user/${userData.userId}`);
      const pendingLeaves = leavesResponse.data.filter(
        (leave: any) => leave.status === 'PENDING'
      ).length;

      setStats({
        todayPresent: todayRecord?.checkInTime ? 1 : 0,
        todayAbsent: todayRecord?.checkInTime ? 0 : 1,
        monthlyHours: 0, // Calculate from records
        pendingLeaves,
      });
    } catch (error) {
      console.error('Error fetching stats:', error);
    } finally {
      setLoading(false);
    }
  };

  const handleCheckIn = async () => {
    try {
      const userData = JSON.parse(localStorage.getItem('user') || '{}');
      await api.post(`/attendance/check-in/${userData.userId}`, {});
      alert('Checked in successfully!');
      fetchStats();
    } catch (error: any) {
      alert(error.response?.data?.message || 'Check-in failed');
    }
  };

  const handleCheckOut = async () => {
    try {
      const userData = JSON.parse(localStorage.getItem('user') || '{}');
      await api.post(`/attendance/check-out/${userData.userId}`, {});
      alert('Checked out successfully!');
      fetchStats();
    } catch (error: any) {
      alert(error.response?.data?.message || 'Check-out failed');
    }
  };

  const handleLogout = () => {
    localStorage.clear();
    window.location.href = '/login';
  };

  if (loading) {
    return (
      <div className="min-h-screen flex items-center justify-center">
        <div className="text-lg">Loading...</div>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-gray-50">
      {/* Header */}
      <header className="bg-white shadow">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-4 flex justify-between items-center">
          <div>
            <h1 className="text-2xl font-bold text-gray-900">Employee Dashboard</h1>
            <p className="text-sm text-gray-600">Welcome, {user?.username}</p>
          </div>
          <button
            onClick={handleLogout}
            className="px-4 py-2 bg-red-600 text-white rounded-lg hover:bg-red-700 transition"
          >
            Logout
          </button>
        </div>
      </header>

      {/* Main Content */}
      <main className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
        {/* Stats Cards */}
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6 mb-8">
          <div className="bg-white rounded-xl shadow-sm p-6">
            <div className="flex items-center justify-between">
              <div>
                <p className="text-sm text-gray-600">Today's Status</p>
                <p className="text-2xl font-bold text-gray-900 mt-1">
                  {stats.todayPresent ? 'Present' : 'Absent'}
                </p>
              </div>
              <div className={`w-12 h-12 rounded-full flex items-center justify-center ${
                stats.todayPresent ? 'bg-green-100' : 'bg-red-100'
              }`}>
                <span className={`text-2xl ${stats.todayPresent ? 'text-green-600' : 'text-red-600'}`}>
                  {stats.todayPresent ? '✓' : '✗'}
                </span>
              </div>
            </div>
          </div>

          <div className="bg-white rounded-xl shadow-sm p-6">
            <div className="flex items-center justify-between">
              <div>
                <p className="text-sm text-gray-600">Monthly Hours</p>
                <p className="text-2xl font-bold text-gray-900 mt-1">{stats.monthlyHours}h</p>
              </div>
              <div className="w-12 h-12 rounded-full bg-blue-100 flex items-center justify-center">
                <span className="text-2xl text-blue-600">⏱</span>
              </div>
            </div>
          </div>

          <div className="bg-white rounded-xl shadow-sm p-6">
            <div className="flex items-center justify-between">
              <div>
                <p className="text-sm text-gray-600">Pending Leaves</p>
                <p className="text-2xl font-bold text-gray-900 mt-1">{stats.pendingLeaves}</p>
              </div>
              <div className="w-12 h-12 rounded-full bg-yellow-100 flex items-center justify-center">
                <span className="text-2xl text-yellow-600">📋</span>
              </div>
            </div>
          </div>

          <div className="bg-white rounded-xl shadow-sm p-6">
            <div className="flex items-center justify-between">
              <div>
                <p className="text-sm text-gray-600">Actions</p>
                <p className="text-sm text-gray-500 mt-1">Mark attendance</p>
              </div>
              <div className="w-12 h-12 rounded-full bg-indigo-100 flex items-center justify-center">
                <span className="text-2xl text-indigo-600">📍</span>
              </div>
            </div>
          </div>
        </div>

        {/* Action Buttons */}
        <div className="grid grid-cols-1 md:grid-cols-2 gap-6 mb-8">
          <button
            onClick={handleCheckIn}
            disabled={stats.todayPresent}
            className="bg-green-600 text-white py-8 rounded-xl font-semibold text-lg hover:bg-green-700 transition disabled:opacity-50 disabled:cursor-not-allowed shadow-sm"
          >
            Check In
          </button>
          <button
            onClick={handleCheckOut}
            disabled={!stats.todayPresent}
            className="bg-red-600 text-white py-8 rounded-xl font-semibold text-lg hover:bg-red-700 transition disabled:opacity-50 disabled:cursor-not-allowed shadow-sm"
          >
            Check Out
          </button>
        </div>

        {/* Quick Links */}
        <div className="bg-white rounded-xl shadow-sm p-6">
          <h2 className="text-xl font-bold text-gray-900 mb-4">Quick Actions</h2>
          <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
            <a
              href="/employee/attendance"
              className="block p-4 bg-gray-50 rounded-lg hover:bg-gray-100 transition"
            >
              <h3 className="font-semibold text-gray-900">My Attendance</h3>
              <p className="text-sm text-gray-600">View attendance history</p>
            </a>
            <a
              href="/employee/leave"
              className="block p-4 bg-gray-50 rounded-lg hover:bg-gray-100 transition"
            >
              <h3 className="font-semibold text-gray-900">Leave Request</h3>
              <p className="text-sm text-gray-600">Apply for leave</p>
            </a>
            <a
              href="/employee/profile"
              className="block p-4 bg-gray-50 rounded-lg hover:bg-gray-100 transition"
            >
              <h3 className="font-semibold text-gray-900">My Profile</h3>
              <p className="text-sm text-gray-600">Update information</p>
            </a>
          </div>
        </div>
      </main>
    </div>
  );
}
