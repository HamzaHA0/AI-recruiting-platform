import api from './client';
import type { JobSummary } from './jobs';

export interface AdminMetrics {
  totalCandidates: number;
  totalRecruiters: number;
  activeJobPostings: number;
  totalApplications: number;
  aiMatchingEfficiency: number;
}

export interface AdminUser {
  id: number;
  name: string;
  email: string;
  role: string;
  createdAt: string;
}

export const admin = {
  metrics: {
    get: (): Promise<AdminMetrics> => api.get('/admin/metrics').then(r => r.data),
  },

  users: {
    list: (): Promise<AdminUser[]> => api.get('/admin/users').then(r => r.data),
    delete: (userId: number): Promise<{ message: string }> =>
      api.delete(`/admin/users/${userId}`).then(r => r.data),
    profile: (userId: number): Promise<any> =>
      api.get(`/admin/users/${userId}/profile`).then(r => r.data),
  },

  jobs: {
    list: (): Promise<JobSummary[]> => api.get('/admin/jobs').then(r => r.data),
    updateStatus: (jobId: number, status: string): Promise<JobSummary> =>
      api.put(`/admin/jobs/${jobId}/status`, { status }).then(r => r.data),
    delete: (jobId: number): Promise<{ message: string }> =>
      api.delete(`/admin/jobs/${jobId}`).then(r => r.data),
  },
};
