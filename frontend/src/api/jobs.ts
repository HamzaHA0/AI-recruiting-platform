import api from './client';

export interface JobSummary {
  id: number;
  title: string;
  description?: string;
  companyName: string;
  companyLocation: string;
  location: string;
  contractType: string;
  requiredSkills: string;
  createdAt: string;
  status?: string;
}

export interface JobDetail extends JobSummary {
  description: string;
  companySector: string;
  companyWebsite: string;
  companyDescription: string;
}

export interface CreateJobPayload {
  title: string;
  description: string;
  requiredSkills: string;
  location: string;
  contractType: string;
}

export const jobs = {
  list: (params?: Record<string, string>): Promise<JobSummary[]> =>
    api.get('/jobs', { params }).then(r => r.data),

  detail: (id: number): Promise<JobDetail> =>
    api.get(`/jobs/${id}`).then(r => r.data),

  create: (data: CreateJobPayload): Promise<JobDetail> =>
    api.post('/recruiters/jobs', data).then(r => r.data),

  recruiterList: (): Promise<JobSummary[]> =>
    api.get('/recruiters/jobs').then(r => r.data),

  update: (id: number, data: CreateJobPayload): Promise<JobDetail> =>
    api.put(`/recruiters/jobs/${id}`, data).then(r => r.data),

  updateStatus: (id: number, status: string): Promise<JobDetail> =>
    api.put(`/recruiters/jobs/${id}/status`, { status }).then(r => r.data),

  delete: (id: number): Promise<{ message: string }> =>
    api.delete(`/recruiters/jobs/${id}`).then(r => r.data),
};
