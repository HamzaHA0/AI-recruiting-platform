import api from './client';

export interface LoginPayload {
  email: string;
  password: string;
}

export interface LoginResponse {
  token: string;
  email: string;
  role: string;
  profileId: number;
  name: string;
}

export interface RegisterPayload {
  email: string;
  password: string;
  role: string;
  firstName?: string;
  lastName?: string;
  phone?: string;
  companyName?: string;
  companySector?: string;
  companyLocation?: string;
  companyWebsite?: string;
  companyDescription?: string;
}

export const auth = {
  login: (email: string, password: string): Promise<LoginResponse> =>
    api.post('/auth/login', { email, password }).then(r => r.data),

  register: (payload: RegisterPayload): Promise<{ message: string }> =>
    api.post('/auth/register', payload).then(r => r.data),
};
