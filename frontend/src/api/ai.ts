import api from './client';

export interface CandidateMatch {
  id: number;
  firstName: string;
  lastName: string;
  email: string;
  phone: string;
  skills: string;
  experienceSummary: string;
  matchScore: number;
}

export interface JobMatch {
  id: number;
  title: string;
  description: string;
  requiredSkills: string;
  location: string;
  contractType: string;
  companyName: string;
  matchScore: number;
}

export const ai = {
  matchResumeToJobs: (candidateId: number, threshold = 0.4): Promise<JobMatch[]> =>
    api.get('/ai/match/resume-to-jobs', { params: { candidateId, threshold } }).then(r => r.data),

  matchJobToResumes: (jobId: number, threshold = 0.6): Promise<CandidateMatch[]> =>
    api.get('/ai/match/job-to-resumes', { params: { jobId, threshold } }).then(r => r.data),
};
