import React from 'react';
import { Mail, Lock, Info } from 'lucide-react';

interface LoginFormProps {
  email: string;
  password: string;
  loading: boolean;
  error: string | null;
  onEmailChange: (e: React.ChangeEvent<HTMLInputElement>) => void;
  onPasswordChange: (e: React.ChangeEvent<HTMLInputElement>) => void;
  onSubmit: (e: React.FormEvent) => void;
  onSwitchToRegister: () => void;
}

export default function LoginForm({ email, password, loading, error, onEmailChange, onPasswordChange, onSubmit, onSwitchToRegister }: LoginFormProps) {
  return (
    <>
      <div className="text-center space-y-2">
        <h2 className="text-3xl font-extrabold text-gray-900 tracking-tight">Welcome Back</h2>
        <p className="text-sm text-slate-400">Sign in to access your talent dashboard</p>
      </div>

      {error && (
        <div className="p-3 rounded-xl bg-rose-500/15 border border-rose-500/30 text-rose-300 text-xs text-center font-medium">
          {error}
        </div>
      )}

      <div className="p-3.5 rounded-2xl bg-indigo-50 border border-indigo-100 text-xs text-slate-500 flex items-start gap-2.5 text-left">
        <Info className="w-4.5 h-4.5 text-indigo-400 shrink-0 mt-0.5" />
        <p>
          Admins can log in with credential: <code className="font-mono bg-slate-100 px-1 py-0.5 rounded text-slate-800">admin@HireVibe.com</code> / <code className="font-mono bg-slate-100 px-1 py-0.5 rounded text-slate-800">admin123</code>.
        </p>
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

        <button type="submit" disabled={loading}
                className="w-full mt-4 py-3 rounded-xl bg-indigo-600 hover:bg-indigo-500 disabled:bg-slate-700 text-white font-semibold text-sm shadow-lg shadow-indigo-600/30 flex items-center justify-center gap-2 cursor-pointer transition-all duration-300">
          {loading ? (
            <span className="w-5 h-5 border-2 border-white/30 border-t-white rounded-full animate-spin" />
          ) : (
            <span>Sign In</span>
          )}
        </button>
      </form>

      <p className="text-xs text-center text-slate-500">
        Don't have an account?{' '}
        <button onClick={onSwitchToRegister} className="text-indigo-400 hover:text-indigo-300 font-semibold cursor-pointer">
          Sign up
        </button>
      </p>
    </>
  );
}
