import api from './client';

export interface CandidateProfile {
  id: number;
  firstName: string;
  lastName: string;
  phone: string;
  skills: string;
  experienceSummary: string;
  user?: {
    id: number;
    email: string;
    role: string;
    createdAt: string;
  };
}

export interface ResumeInfo {
  hasResume: boolean;
  fileName?: string;
  filePath?: string;
}

export const candidates = {
  get: (id: number): Promise<CandidateProfile> => api.get(`/candidates/${id}`).then(r => r.data),

  profile: {
    get: (): Promise<CandidateProfile> => api.get('/candidates/profile').then(r => r.data),
    update: (data: Partial<CandidateProfile>): Promise<CandidateProfile> =>
      api.put('/candidates/profile', data).then(r => r.data),
  },

  skills: {
    update: (skills: string): Promise<CandidateProfile> =>
      api.put('/candidates/skills', { skills }).then(r => r.data),
  },

  resume: {
    upload: (file: File): Promise<ResumeInfo> => {
      const formData = new FormData();
      formData.append('file', file);
      return api.post('/candidates/upload-resume', formData, {
        headers: { 'Content-Type': 'multipart/form-data' },
      }).then(r => r.data);
    },
    get: (): Promise<ResumeInfo> => api.get('/candidates/resume').then(r => r.data),
    delete: (): Promise<void> => api.delete('/candidates/resume').then(r => r.data),
    download: (candidateId: number): Promise<Blob> =>
      api.get(`/candidates/${candidateId}/download`, { responseType: 'blob' }).then(r => r.data),
  },
};
