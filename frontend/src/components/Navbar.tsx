import React, { useState, useEffect } from 'react';
import { useNavigate, useLocation, Link } from 'react-router-dom';
import { Briefcase, Search, User, LayoutDashboard, LogOut, Menu, X } from 'lucide-react';

export default function Navbar() {
  const navigate = useNavigate();
  const location = useLocation();
  const [searchQuery, setSearchQuery] = useState('');
  const [scrolled, setScrolled] = useState(false);
  const [mobileOpen, setMobileOpen] = useState(false);

  const token = localStorage.getItem('token');
  const role = localStorage.getItem('role');
  const name = localStorage.getItem('name');

  useEffect(() => {
    const handler = () => setScrolled(window.scrollY > 10);
    window.addEventListener('scroll', handler);
    return () => window.removeEventListener('scroll', handler);
  }, []);

  useEffect(() => setMobileOpen(false), [location.pathname]);

  const handleSearch = (e: React.FormEvent) => {
    e.preventDefault();
    if (searchQuery.trim()) {
      navigate(`/jobs?keyword=${encodeURIComponent(searchQuery.trim())}`);
      setSearchQuery('');
    } else {
      navigate('/jobs');
    }
  };

  const getDashboardPath = () => {
    if (role === 'CANDIDATE') return '/dashboard/candidate';
    if (role === 'RECRUITER') return '/dashboard/recruiter';
    if (role === 'ADMINISTRATOR') return '/dashboard/admin';
    return '/';
  };

  const handleLogout = () => {
    localStorage.removeItem('token');
    localStorage.removeItem('email');
    localStorage.removeItem('role');
    localStorage.removeItem('profileId');
    localStorage.removeItem('name');
    navigate('/');
  };

  const isJobsPage = location.pathname.startsWith('/jobs');

  return (
    <header
      className="navbar sticky top-0 z-50 transition-shadow duration-300"
      style={{ boxShadow: scrolled ? '0 1px 3px rgba(0,0,0,0.08)' : 'none' }}
    >
      <div className="max-w-7xl mx-auto px-4 h-16 flex items-center gap-4">

        <Link to="/" className="flex items-center gap-2 shrink-0 group">
          <div className="w-9 h-9 rounded-lg bg-blue-700 flex items-center justify-center">
            <Briefcase className="w-5 h-5 text-white" />
          </div>
          <span className="font-bold text-slate-800 text-lg tracking-tight">
            Hire<span className="text-blue-600">Vibe</span>
          </span>
        </Link>

        {!isJobsPage && (
          <form onSubmit={handleSearch} className="hidden md:flex flex-1 max-w-md">
            <div className="relative w-full">
              <Search className="absolute left-3 top-1/2 -translate-y-1/2 w-4 h-4 text-slate-400" />
              <input
                type="text"
                value={searchQuery}
                onChange={e => setSearchQuery(e.target.value)}
                placeholder="Search jobs, skills, companies..."
                className="input-field pl-9 h-10 text-sm"
              />
            </div>
          </form>
        )}

        <div className="flex-1" />

        <nav className="hidden md:flex items-center gap-1">
          <Link
            to="/jobs"
            className={`btn-ghost text-sm py-2 px-3 ${location.pathname.startsWith('/jobs') ? 'text-blue-700 bg-blue-50 border-blue-200' : ''}`}
          >
            Browse Jobs
          </Link>

          {token ? (
            <>
              <Link to={getDashboardPath()} className="btn-ghost text-sm py-2 px-3">
                <LayoutDashboard className="w-4 h-4" />
                Dashboard
              </Link>
              <button onClick={handleLogout} className="btn-ghost text-sm py-2 px-3 text-red-600 hover:text-red-700 hover:border-red-200">
                <LogOut className="w-4 h-4" />
                Log out
              </button>
              <div className="flex items-center gap-2 px-3 py-2 rounded-lg bg-blue-50 border border-blue-100 ml-2">
                <div className="w-7 h-7 rounded-full bg-blue-700 flex items-center justify-center text-xs font-bold text-white">
                  {name ? name.charAt(0).toUpperCase() : <User className="w-3.5 h-3.5" />}
                </div>
                <span className="text-sm font-medium text-blue-800 max-w-[100px] truncate">{name || 'Account'}</span>
              </div>
            </>
          ) : (
            <>
              <Link to="/auth" className="btn-ghost text-sm py-2 px-3">Sign In</Link>
              <Link to="/auth?tab=register" className="btn-primary text-sm py-2 px-4">Get Started</Link>
            </>
          )}
        </nav>

        <button
          onClick={() => setMobileOpen(v => !v)}
          className="md:hidden btn-ghost p-2 ml-auto"
          aria-label="Toggle menu"
        >
          {mobileOpen ? <X className="w-5 h-5" /> : <Menu className="w-5 h-5" />}
        </button>
      </div>

      {mobileOpen && (
        <div className="md:hidden border-t border-gray-200 bg-white px-4 py-4 space-y-2">
          {!isJobsPage && (
            <form onSubmit={handleSearch} className="mb-3">
              <div className="relative">
                <Search className="absolute left-3 top-1/2 -translate-y-1/2 w-4 h-4 text-slate-400" />
                <input
                  type="text"
                  value={searchQuery}
                  onChange={e => setSearchQuery(e.target.value)}
                  placeholder="Search jobs..."
                  className="input-field pl-9 h-10 text-sm"
                />
              </div>
            </form>
          )}

          <Link to="/jobs" className="flex items-center gap-2 px-3 py-2.5 rounded-lg text-sm text-slate-600 hover:bg-slate-50">
            <Briefcase className="w-4 h-4" /> Browse Jobs
          </Link>

          {token ? (
            <>
              <Link to={getDashboardPath()} className="flex items-center gap-2 px-3 py-2.5 rounded-lg text-sm text-slate-600 hover:bg-slate-50">
                <LayoutDashboard className="w-4 h-4" /> Dashboard
              </Link>
              <button onClick={handleLogout} className="flex items-center gap-2 px-3 py-2.5 rounded-lg text-sm text-red-600 hover:bg-slate-50 w-full text-left">
                <LogOut className="w-4 h-4" /> Log out
              </button>
            </>
          ) : (
            <>
              <Link to="/auth" className="flex items-center gap-2 px-3 py-2.5 rounded-lg text-sm text-slate-600 hover:bg-slate-50">
                <User className="w-4 h-4" /> Sign In
              </Link>
              <Link to="/auth?tab=register" className="btn-primary w-full justify-center text-sm py-2.5">
                Get Started
              </Link>
            </>
          )}
        </div>
      )}
    </header>
  );
}
