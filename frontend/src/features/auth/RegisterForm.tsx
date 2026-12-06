import React from 'react';
import { Mail, Lock, User, Phone, Briefcase, Globe } from 'lucide-react';

interface RegisterFormProps {
  role: string;
  email: string;
  password: string;
  loading: boolean;
  error: string | null;
  success: string | null;
  firstName: string;
  lastName: string;
  phone: string;
  companyName: string;
  companySector: string;
  companyLocation: string;
  companyWebsite: string;
  companyDescription: string;
  onRoleChange: (role: string) => void;
  onEmailChange: (e: React.ChangeEvent<HTMLInputElement>) => void;
  onPasswordChange: (e: React.ChangeEvent<HTMLInputElement>) => void;
  onFieldChange: (field: string, value: string) => void;
  onSubmit: (e: React.FormEvent) => void;
  onSwitchToLogin: () => void;
}

export default function RegisterForm({
  role, email, password, loading, error, success,
  firstName, lastName, phone,
  companyName, companySector, companyLocation, companyWebsite, companyDescription,
  onRoleChange, onEmailChange, onPasswordChange,
  onFieldChange, onSubmit, onSwitchToLogin
}: RegisterFormProps) {
  return (
    <>
      <div className="text-center space-y-2">
        <h2 className="text-3xl font-extrabold text-gray-900 tracking-tight">Create Account</h2>
        <p className="text-sm text-slate-400">Join HireVibe and find semantic matches</p>
      </div>

      {error && (
        <div className="p-3 rounded-xl bg-rose-500/15 border border-rose-500/30 text-rose-300 text-xs text-center font-medium">
          {error}
        </div>
      )}
      {success && (
        <div className="p-3 rounded-xl bg-emerald-500/15 border border-emerald-500/30 text-emerald-300 text-xs text-center font-medium">
          {success}
        </div>
      )}

      <div className="space-y-1.5">
        <label className="text-xs text-slate-400 font-semibold block text-left">Registering As</label>
        <div className="grid grid-cols-2 p-1 rounded-xl bg-slate-100 border border-slate-200 text-xs font-semibold">
          <button type="button" onClick={() => onRoleChange('CANDIDATE')}
                  className={`py-2 rounded-lg transition-all duration-300 ${role === 'CANDIDATE' ? 'bg-indigo-100 text-indigo-700 border border-indigo-200' : 'text-slate-500'}`}>
            Candidate
          </button>
          <button type="button" onClick={() => onRoleChange('RECRUITER')}
                  className={`py-2 rounded-lg transition-all duration-300 ${role === 'RECRUITER' ? 'bg-indigo-100 text-indigo-700 border border-indigo-200' : 'text-slate-500'}`}>
            Recruiter
          </button>
        </div>
      </div>

      <form onSubmit={onSubmit} className="space-y-4 text-left">
        <div className="space-y-1.5">
          <label className="text-xs text-slate-400 font-semibold block">Email Address</label>
          <div className="relative">
            <span className="absolute inset-y-0 left-0 pl-3.5 flex items-center text-slate-500">
              <Mail className="w-4 h-4" />
            </span>
            <input type="email" required value={email} onChange={onEmailChange}
                   className="w-full pl-10 pr-4 py-2.5 rounded-xl text-sm glass-input" placeholder="you@domain.com" />
          </div>
        </div>

        <div className="space-y-1.5">
          <label className="text-xs text-slate-400 font-semibold block">Password</label>
          <div className="relative">
            <span className="absolute inset-y-0 left-0 pl-3.5 flex items-center text-slate-500">
              <Lock className="w-4 h-4" />
            </span>
            <input type="password" required value={password} onChange={onPasswordChange}
                   className="w-full pl-10 pr-4 py-2.5 rounded-xl text-sm glass-input" placeholder="••••••••" />
          </div>
        </div>

        {role === 'CANDIDATE' && (
          <div className="space-y-4 animate-fadeIn">
            <div className="grid grid-cols-2 gap-4">
              <div className="space-y-1.5">
                <label className="text-xs text-slate-400 font-semibold block">First Name</label>
                <input type="text" required value={firstName}
                       onChange={e => onFieldChange('firstName', e.target.value)}
                       className="w-full px-4 py-2.5 rounded-xl text-sm glass-input" placeholder="Fatima" />
              </div>
              <div className="space-y-1.5">
                <label className="text-xs text-slate-400 font-semibold block">Last Name</label>
                <input type="text" required value={lastName}
                       onChange={e => onFieldChange('lastName', e.target.value)}
                       className="w-full px-4 py-2.5 rounded-xl text-sm glass-input" placeholder="Zahra" />
              </div>
            </div>
            <div className="space-y-1.5">
              <label className="text-xs text-slate-400 font-semibold block">Phone Number</label>
              <div className="relative">
                <span className="absolute inset-y-0 left-0 pl-3.5 flex items-center text-slate-500">
                  <Phone className="w-4 h-4" />
                </span>
                <input type="text" required value={phone}
                       onChange={e => onFieldChange('phone', e.target.value)}
                       className="w-full pl-10 pr-4 py-2.5 rounded-xl text-sm glass-input" placeholder="+212 612-345678" />
              </div>
            </div>
          </div>
        )}

        {role === 'RECRUITER' && (
          <div className="space-y-4 animate-fadeIn">
            <div className="space-y-1.5">
              <label className="text-xs text-slate-400 font-semibold block">Company Name</label>
              <div className="relative">
                <span className="absolute inset-y-0 left-0 pl-3.5 flex items-center text-slate-500">
                  <Briefcase className="w-4 h-4" />
                </span>
                <input type="text" required value={companyName}
                       onChange={e => onFieldChange('companyName', e.target.value)}
                       className="w-full pl-10 pr-4 py-2.5 rounded-xl text-sm glass-input" placeholder="High-Tech Solutions" />
              </div>
            </div>
            <div className="grid grid-cols-2 gap-4">
              <div className="space-y-1.5">
                <label className="text-xs text-slate-400 font-semibold block">Sector</label>
                <input type="text" required value={companySector}
                       onChange={e => onFieldChange('companySector', e.target.value)}
                       className="w-full px-4 py-2.5 rounded-xl text-sm glass-input" placeholder="Technology / IT" />
              </div>
              <div className="space-y-1.5">
                <label className="text-xs text-slate-400 font-semibold block">Location</label>
                <input type="text" required value={companyLocation}
                       onChange={e => onFieldChange('companyLocation', e.target.value)}
                       className="w-full px-4 py-2.5 rounded-xl text-sm glass-input" placeholder="Rabat, Morocco" />
              </div>
            </div>
            <div className="space-y-1.5">
              <label className="text-xs text-slate-400 font-semibold block">Website URL</label>
              <div className="relative">
                <span className="absolute inset-y-0 left-0 pl-3.5 flex items-center text-slate-500">
                  <Globe className="w-4 h-4" />
                </span>
                <input type="text" value={companyWebsite}
                       onChange={e => onFieldChange('companyWebsite', e.target.value)}
                       className="w-full pl-10 pr-4 py-2.5 rounded-xl text-sm glass-input" placeholder="https://company.ma" />
              </div>
            </div>
            <div className="space-y-1.5">
              <label className="text-xs text-slate-400 font-semibold block">Description</label>
              <textarea value={companyDescription}
                        onChange={e => onFieldChange('companyDescription', e.target.value)}
                        className="w-full px-4 py-2 rounded-xl text-sm glass-input h-20 resize-none"
                        placeholder="Tell candidates about your company mission..." />
            </div>
          </div>
        )}

        <button type="submit" disabled={loading}
                className="w-full mt-4 py-3 rounded-xl bg-indigo-600 hover:bg-indigo-500 disabled:bg-slate-700 text-white font-semibold text-sm shadow-lg shadow-indigo-600/30 flex items-center justify-center gap-2 cursor-pointer transition-all duration-300">
          {loading ? (
            <span className="w-5 h-5 border-2 border-white/30 border-t-white rounded-full animate-spin" />
          ) : (
            <span>Sign Up</span>
          )}
        </button>
      </form>

      <p className="text-xs text-center text-slate-500">
        Already have an account?{' '}
        <button onClick={onSwitchToLogin} className="text-indigo-400 hover:text-indigo-300 font-semibold cursor-pointer">
          Sign in
        </button>
      </p>
    </>
  );
}
