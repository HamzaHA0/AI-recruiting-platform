import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { Shield } from 'lucide-react';
import { useToast } from '../../components/ui/Toast';
import { admin, candidates } from '../../api';
import type { AdminMetrics, AdminUser } from '../../api/admin';
import type { JobSummary } from '../../api/jobs';
import MetricsSuite from './MetricsSuite';
import UserModeration from './UserModeration';
import JobModeration from './JobModeration';
import UserProfileModal from './UserProfileModal';

export default function AdminDashboard() {
  const navigate = useNavigate();
  const [metrics, setMetrics] = useState<AdminMetrics | null>(null);
  const [users, setUsers] = useState<AdminUser[]>([]);
  const [adminJobs, setAdminJobs] = useState<JobSummary[]>([]);
  const [activeTab, setActiveTab] = useState<'users' | 'jobs'>('users');
  const [loading, setLoading] = useState<boolean>(false);

  const [selectedProfile, setSelectedProfile] = useState<any>(null);
  const [loadingProfile, setLoadingProfile] = useState<boolean>(false);
  const [showProfileModal, setShowProfileModal] = useState<boolean>(false);

  const toast = useToast();
  const token = localStorage.getItem('token');

  useEffect(() => {
    if (!token || localStorage.getItem('role') !== 'ADMINISTRATOR') {
      navigate('/auth');
      return;
    }
    fetchMetrics();
    if (activeTab === 'users') {
      fetchUsers();
    } else {
      fetchAdminJobs();
    }
  }, [token, activeTab]);

  const fetchMetrics = async () => {
    try {
      setMetrics(await admin.metrics.get());
    } catch (e: any) {
      console.error(e);
    }
  };

  const fetchUsers = async () => {
    setLoading(true);
    try {
      setUsers(await admin.users.list());
    } catch (e: any) {
      console.error(e);
    } finally {
      setLoading(false);
    }
  };

  const fetchAdminJobs = async () => {
    setLoading(true);
    try {
      setAdminJobs(await admin.jobs.list());
    } catch (e: any) {
      console.error(e);
      toast('Failed to load jobs list', 'error');
    } finally {
      setLoading(false);
    }
  };

  const handleDeleteUser = async (userId: number) => {
    if (!window.confirm(`Are you sure you want to delete/disable user account ID: ${userId}?`)) return;
    try {
      await admin.users.delete(userId);
      toast('User account successfully moderated/deleted!');
      fetchMetrics();
      fetchUsers();
    } catch (err: any) {
      toast(err.message, 'error');
    }
  };

  const handleToggleJobStatusAdmin = async (jobId: number, currentStatus: string) => {
    const newStatus = currentStatus === 'CLOSED' ? 'ACTIVE' : 'CLOSED';
    try {
      await admin.jobs.updateStatus(jobId, newStatus);
      toast(`Job status successfully set to ${newStatus}`);
      fetchAdminJobs();
      fetchMetrics();
    } catch (err: any) {
      toast(err.message, 'error');
    }
  };

  const handleDeleteJobAdmin = async (jobId: number) => {
    if (!window.confirm(`Are you sure you want to permanently delete Job ID #${jobId}? This will remove all associated applications.`)) return;
    try {
      await admin.jobs.delete(jobId);
      toast('Job offer deleted successfully');
      fetchAdminJobs();
      fetchMetrics();
    } catch (err: any) {
      toast(err.message, 'error');
    }
  };

  const handleViewUserProfile = async (userId: number) => {
    setLoadingProfile(true);
    try {
      const data = await admin.users.profile(userId);
      setSelectedProfile(data);
      setShowProfileModal(true);
    } catch (e: any) {
      toast(e.message || 'Failed to load user profile', 'error');
    } finally {
      setLoadingProfile(false);
    }
  };

  const handleDownloadCv = async (candidateId: number, name: string) => {
    try {
      const blob = await candidates.resume.download(candidateId);
      const url = window.URL.createObjectURL(blob);
      const link = document.createElement('a');
      link.href = url;
      link.setAttribute('download', `cv_${name.replace(/\s+/g, '_').toLowerCase()}.pdf`);
      document.body.appendChild(link);
      link.click();
      link.parentNode?.removeChild(link);
      window.URL.revokeObjectURL(url);
      toast('CV downloaded successfully');
    } catch (err: any) {
      toast(err.message || 'Failed to download CV', 'error');
    }
  };

  const handleLogout = () => {
    localStorage.removeItem('token');
    localStorage.removeItem('email');
    localStorage.removeItem('role');
    localStorage.removeItem('profileId');
    localStorage.removeItem('name');
    navigate('/');
  };

  return (
    <div className="max-w-7xl mx-auto px-4 py-8 z-10 w-full flex-grow flex flex-col gap-8">
      {/* Admin Header */}
      <header className="glass-panel p-6 rounded-3xl flex flex-col sm:flex-row justify-between sm:items-center gap-4 text-left">
        <div className="flex items-center gap-3">
          <div className="w-12 h-12 rounded-2xl bg-indigo-500/10 text-indigo-400 flex items-center justify-center border border-indigo-500/15">
            <Shield className="w-6 h-6" />
          </div>
          <div>
            <h2 className="font-extrabold text-gray-900 text-xl tracking-tight">System Administration</h2>
            <p className="text-xs text-slate-500">HireVibe Global Metrics & Account Moderation Console</p>
          </div>
        </div>
        <button
          onClick={handleLogout}
          className="px-5 py-2.5 rounded-xl border border-rose-950/20 bg-rose-950/10 hover:bg-rose-600 text-rose-300 hover:text-white font-semibold text-xs transition-all duration-300 cursor-pointer sm:self-center self-start"
        >
          Log Out
        </button>
      </header>

      {/* Metrics Suite */}
      <MetricsSuite metrics={metrics} />

      {/* Tabs Selector */}
      <div className="flex gap-2 p-1 rounded-2xl bg-white border border-slate-900 self-start">
        <button
          onClick={() => setActiveTab('users')}
          className={`px-5 py-2.5 rounded-xl text-xs font-bold transition-all duration-300 cursor-pointer ${activeTab === 'users' ? 'bg-indigo-500 text-white shadow-lg shadow-indigo-500/20' : 'text-slate-400 hover:text-[#0C4A6E]'
            }`}
        >
          User Accounts
        </button>
        <button
          onClick={() => setActiveTab('jobs')}
          className={`px-5 py-2.5 rounded-xl text-xs font-bold transition-all duration-300 cursor-pointer ${activeTab === 'jobs' ? 'bg-indigo-500 text-white shadow-lg shadow-indigo-500/20' : 'text-slate-400 hover:text-[#0C4A6E]'
            }`}
        >
          Job Postings
        </button>
      </div>

      {/* Moderation Panel List */}
      {activeTab === 'users' ? (
        <UserModeration
          users={users}
          loading={loading}
          onViewProfile={handleViewUserProfile}
          onDeleteUser={handleDeleteUser}
          loadingProfile={loadingProfile}
        />
      ) : (
        <JobModeration
          jobs={adminJobs}
          loading={loading}
          onToggleStatus={handleToggleJobStatusAdmin}
          onDeleteJob={handleDeleteJobAdmin}
        />
      )}

      {/* User Profile Modal */}
      <UserProfileModal
        show={showProfileModal}
        profile={selectedProfile}
        onClose={() => { setShowProfileModal(false); setSelectedProfile(null); }}
        onDownloadCv={handleDownloadCv}
      />
    </div>
  );
}
