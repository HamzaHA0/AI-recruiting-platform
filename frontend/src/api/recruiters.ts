import api from './client';

export interface Company {
  id?: number;
  name: string;
  sector: string;
  location: string;
  website: string;
  description: string;
}

export const recruiters = {
  company: {
    get: (): Promise<Company> => api.get('/recruiters/company').then(r => r.data),
    update: (data: Partial<Company>): Promise<Company> =>
      api.put('/recruiters/company', data).then(r => r.data),
  },
};
