import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import LoginForm from './LoginForm';
import RegisterForm from './RegisterForm';
import { auth } from '../../api/auth';
import type { LoginResponse } from '../../api/auth';

export default function AuthPage() {
  const navigate = useNavigate();
  const [isLogin, setIsLogin] = useState<boolean>(true);
  const [role, setRole] = useState<string>('CANDIDATE');

  const [email, setEmail] = useState<string>('');
  const [password, setPassword] = useState<string>('');
  const [error, setError] = useState<string>('');
  const [success, setSuccess] = useState<string>('');
  const [loading, setLoading] = useState<boolean>(false);

  const [firstName, setFirstName] = useState<string>('');
  const [lastName, setLastName] = useState<string>('');
  const [phone, setPhone] = useState<string>('');

  const [companyName, setCompanyName] = useState<string>('');
  const [companySector, setCompanySector] = useState<string>('');
  const [companyLocation, setCompanyLocation] = useState<string>('');
  const [companyWebsite, setCompanyWebsite] = useState<string>('');
  const [companyDescription, setCompanyDescription] = useState<string>('');

  const handleLogin = async (e: React.FormEvent) => {
    e.preventDefault();
    setError('');
    setSuccess('');
    setLoading(true);
    try {
      const data: LoginResponse = await auth.login(email, password);
      localStorage.setItem('token', data.token);
      localStorage.setItem('email', data.email);
      localStorage.setItem('role', data.role);
      localStorage.setItem('profileId', String(data.profileId));
      localStorage.setItem('name', data.name);
      if (data.role === 'CANDIDATE') navigate('/dashboard/candidate');
      else if (data.role === 'RECRUITER') navigate('/dashboard/recruiter');
      else if (data.role === 'ADMINISTRATOR') navigate('/dashboard/admin');
    } catch (err: any) {
      setError(err.message || 'An error occurred.');
    } finally {
      setLoading(false);
    }
  };

  const handleRegister = async (e: React.FormEvent) => {
    e.preventDefault();
    setError('');
    setSuccess('');
    setLoading(true);
    try {
      await auth.register({ email, password, role, firstName, lastName, phone, companyName, companySector, companyLocation, companyWebsite, companyDescription });
      setSuccess('Registration successful! Please sign in.');
      setIsLogin(true);
      setPassword('');
    } catch (err: any) {
      setError(err.message || 'An error occurred.');
    } finally {
      setLoading(false);
    }
  };

  const handleFieldChange = (field: string, value: string) => {
    const setters: Record<string, React.Dispatch<React.SetStateAction<string>>> = { firstName: setFirstName, lastName: setLastName, phone: setPhone, companyName: setCompanyName, companySector: setCompanySector, companyLocation: setCompanyLocation, companyWebsite: setCompanyWebsite, companyDescription: setCompanyDescription };
    setters[field]?.(value);
  };

  return (
    <div className="flex-grow flex items-center justify-center py-12 px-4 sm:px-6 lg:px-8 z-10">
      <div className="max-w-md w-full glass-panel p-8 rounded-3xl space-y-6 shadow-2xl relative">
        <div className="absolute top-0 left-0 w-24 h-24 bg-emerald-500/10 rounded-full blur-3xl" />

        <div className="grid grid-cols-2 p-1 rounded-xl bg-slate-100 border border-slate-200 text-sm font-semibold">
          <button onClick={() => { setIsLogin(true); setError(''); }}
                  className={`py-2 rounded-lg transition-all duration-300 ${isLogin ? 'bg-indigo-600 text-white shadow' : 'text-slate-400 hover:text-slate-200'}`}>
            Login
          </button>
          <button onClick={() => { setIsLogin(false); setError(''); }}
                  className={`py-2 rounded-lg transition-all duration-300 ${!isLogin ? 'bg-indigo-600 text-white shadow' : 'text-slate-400 hover:text-slate-200'}`}>
            Register
          </button>
        </div>

        {isLogin ? (
          <LoginForm
            email={email} password={password} loading={loading} error={error}
            onEmailChange={(e: React.ChangeEvent<HTMLInputElement>) => setEmail(e.target.value)}
            onPasswordChange={(e: React.ChangeEvent<HTMLInputElement>) => setPassword(e.target.value)}
            onSubmit={handleLogin}
            onSwitchToRegister={() => { setIsLogin(false); setError(''); }}
          />
        ) : (
          <RegisterForm
            role={role} email={email} password={password} loading={loading}
            error={error} success={success}
            firstName={firstName} lastName={lastName} phone={phone}
            companyName={companyName} companySector={companySector}
            companyLocation={companyLocation} companyWebsite={companyWebsite}
            companyDescription={companyDescription}
            onRoleChange={setRole}
            onEmailChange={(e: React.ChangeEvent<HTMLInputElement>) => setEmail(e.target.value)}
            onPasswordChange={(e: React.ChangeEvent<HTMLInputElement>) => setPassword(e.target.value)}
            onFieldChange={handleFieldChange}
            onSubmit={handleRegister}
            onSwitchToLogin={() => { setIsLogin(true); setError(''); }}
          />
        )}
      </div>
    </div>
  );
}
