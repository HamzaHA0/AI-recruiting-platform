import api from './client';

export interface Application {
  id: number;
  candidate?: { id: number; firstName: string; lastName: string };
  job?: { id: number; title: string; company?: { name: string } };
  matchingScore?: number;
  status: string;
  appliedAt: string;
}

export const applications = {
  myApplications: (): Promise<Application[]> =>
    api.get('/applications/my-applications').then(r => r.data),

  apply: (jobId: number): Promise<Application> =>
    api.post('/applications/apply', null, { params: { jobId } }).then(r => r.data),

  forJob: (jobId: number): Promise<Application[]> =>
    api.get(`/applications/job/${jobId}`).then(r => r.data),

  updateStatus: (appId: number, status: string): Promise<Application> =>
    api.put(`/applications/${appId}/status`, { status }).then(r => r.data),
};
