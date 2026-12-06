import React, { useState, useEffect } from 'react';
import { useNavigate, Link } from 'react-router-dom';
import { Search, MapPin, Briefcase, Sparkles, Users, TrendingUp, ArrowRight, Building, Zap, Monitor, BarChart2, Megaphone, Paintbrush, Bot, Settings2 } from 'lucide-react';
import { jobs } from '../../api/jobs';
import type { JobSummary } from '../../api/jobs';
import JobCard from '../../components/JobCard';

const CATEGORIES: { label: string; Icon: React.ComponentType<{ className?: string }>; keyword: string }[] = [
  { label: 'Technology',  Icon: Monitor,    keyword: 'java python react developer' },
  { label: 'Finance',     Icon: BarChart2,  keyword: 'finance banking analyst' },
  { label: 'Marketing',   Icon: Megaphone,  keyword: 'marketing digital seo' },
  { label: 'Design',      Icon: Paintbrush, keyword: 'design ui ux figma' },
  { label: 'Data & AI',   Icon: Bot,        keyword: 'machine learning data science nlp' },
  { label: 'Engineering', Icon: Settings2,  keyword: 'engineering devops docker' },
];

export default function HomePage() {
  const navigate = useNavigate();
  const [keyword, setKeyword]   = useState<string>('');
  const [location, setLocation] = useState<string>('');
  const [featuredJobs, setFeaturedJobs] = useState<JobSummary[]>([]);
  const [loading, setLoading]   = useState<boolean>(true);
  const [stats, setStats]       = useState<{ jobs: number; companies: number }>({ jobs: 0, companies: 0 });

  const token = localStorage.getItem('token');

  useEffect(() => {
    jobs.list()
      .then((data: JobSummary[]) => {
        if (Array.isArray(data)) {
          setFeaturedJobs(data.slice(0, 6));
          const companies = new Set(data.map(j => j.companyName)).size;
          setStats({ jobs: data.length, companies });
        }
      })
      .catch(console.error)
      .finally(() => setLoading(false));
  }, []);

  const handleSearch = (e: React.FormEvent) => {
    e.preventDefault();
    const params = new URLSearchParams();
    if (keyword.trim())  params.set('keyword', keyword.trim());
    if (location.trim()) params.set('location', location.trim());
    navigate(`/jobs?${params.toString()}`);
  };

  return (
    <div className="min-h-screen" style={{ background: 'var(--bg-primary)' }}>

      {/* ── Hero ── */}
      <section className="relative pt-16 pb-20 px-4 overflow-hidden">
        {/* Background decoration */}
        <div className="absolute inset-0 pointer-events-none" aria-hidden>
          <div style={{
            position: 'absolute', top: '-5%', left: '50%', transform: 'translateX(-50%)',
            width: '900px', height: '600px',
            background: 'radial-gradient(ellipse, rgba(59,130,246,0.1) 0%, transparent 70%)',
          }} />
        </div>

        <div className="relative max-w-4xl mx-auto text-center">
          {/* Eyebrow badge */}
          <div className="inline-flex items-center gap-2 badge badge-indigo mb-6 py-1.5 px-4 text-xs">
            <Sparkles className="w-3.5 h-3.5" />
            AI-Powered Semantic Job Matching
          </div>

          <h1 className="text-5xl md:text-6xl font-bold text-gray-900 mb-6 leading-tight"
              style={{ fontFamily: 'Poppins, sans-serif', letterSpacing: '-0.03em' }}>
            Find Your Next <br />
            <span style={{ background: 'linear-gradient(90deg, #3B82F6, #6366F1)', WebkitBackgroundClip: 'text', WebkitTextFillColor: 'transparent' }}>
              Dream Job
            </span>
          </h1>

          <p className="text-lg mb-10 max-w-2xl mx-auto" style={{ color: 'var(--text-secondary)', lineHeight: 1.7 }}>
            Upload your CV once. Our AI reads it, understands your skills, and surfaces roles that truly match — not just keyword hits.
          </p>

          {/* Search box */}
          <form onSubmit={handleSearch}
                className="flex flex-col md:flex-row gap-3 max-w-2xl mx-auto p-2 rounded-2xl"
                style={{ background: 'var(--bg-surface)', border: '1px solid var(--border)' }}>
            <div className="relative flex-1">
              <Search className="absolute left-3 top-1/2 -translate-y-1/2 w-4 h-4" style={{ color: 'var(--text-muted)' }} />
              <input
                type="text"
                value={keyword}
                onChange={e => setKeyword(e.target.value)}
                placeholder="Job title, skills, company..."
                className="input-field pl-9 border-none bg-transparent focus:ring-0"
                style={{ boxShadow: 'none' }}
              />
            </div>
            <div className="w-px hidden md:block" style={{ background: 'var(--border)' }} />
            <div className="relative flex-1">
              <MapPin className="absolute left-3 top-1/2 -translate-y-1/2 w-4 h-4" style={{ color: 'var(--text-muted)' }} />
              <input
                type="text"
                value={location}
                onChange={e => setLocation(e.target.value)}
                placeholder="City, country..."
                className="input-field pl-9 border-none bg-transparent focus:ring-0"
                style={{ boxShadow: 'none' }}
              />
            </div>
            <button type="submit" className="btn-primary px-6 py-2.5">
              Search Jobs
            </button>
          </form>

          {/* Popular searches */}
          <div className="flex flex-wrap justify-center gap-2 mt-5">
            <span className="text-xs" style={{ color: 'var(--text-muted)' }}>Popular:</span>
            {['Java Developer', 'React Engineer', 'Data Scientist', 'Internship'].map(s => (
              <button key={s} onClick={() => navigate(`/jobs?keyword=${encodeURIComponent(s)}`)}
                      className="text-xs px-2.5 py-1 rounded-full border cursor-pointer transition-colors"
                      style={{ borderColor: 'var(--border)', color: 'var(--text-secondary)' }}
                       onMouseEnter={(e: React.MouseEvent<HTMLButtonElement>) => { e.currentTarget.style.borderColor = 'var(--color-blue)'; e.currentTarget.style.color = '#60A5FA'; }}
                       onMouseLeave={(e: React.MouseEvent<HTMLButtonElement>) => { e.currentTarget.style.borderColor = 'var(--border)'; e.currentTarget.style.color = 'var(--text-secondary)'; }}>
                {s}
              </button>
            ))}
          </div>
        </div>
      </section>

      {/* ── Stats Bar ── */}
      <section className="border-y py-8 px-4" style={{ borderColor: 'var(--border)', background: 'var(--bg-surface)' }}>
        <div className="max-w-4xl mx-auto grid grid-cols-2 md:grid-cols-4 gap-6 text-center">
          {[
            { icon: <Briefcase className="w-5 h-5" />, value: loading ? '—' : stats.jobs, label: 'Active Jobs' },
            { icon: <Building  className="w-5 h-5" />, value: loading ? '—' : stats.companies, label: 'Companies' },
            { icon: <Users     className="w-5 h-5" />, value: '3+',  label: 'Candidates' },
            { icon: <Zap       className="w-5 h-5" />, value: 'AI',  label: 'Vector Matching' },
          ].map((s, i) => (
            <div key={i} className="flex flex-col items-center gap-1">
              <div className="w-9 h-9 rounded-xl mb-1 flex items-center justify-center" style={{ background: 'rgba(59,130,246,0.1)', color: 'var(--color-blue)' }}>
                {s.icon}
              </div>
              <div className="text-2xl font-bold text-gray-900" style={{ fontFamily: 'Poppins, sans-serif' }}>{s.value}</div>
              <div className="text-xs" style={{ color: 'var(--text-muted)' }}>{s.label}</div>
            </div>
          ))}
        </div>
      </section>

      {/* ── Categories ── */}
      <section className="py-16 px-4">
        <div className="max-w-6xl mx-auto">
          <div className="flex items-end justify-between mb-8">
            <div>
              <p className="section-label mb-1">Explore by category</p>
              <h2 className="text-2xl font-bold text-gray-900" style={{ fontFamily: 'Poppins, sans-serif' }}>Browse by field</h2>
            </div>
          </div>
          <div className="grid grid-cols-2 sm:grid-cols-3 md:grid-cols-6 gap-3">
            {CATEGORIES.map(cat => (
              <button
                key={cat.label}
                onClick={() => navigate(`/jobs?keyword=${encodeURIComponent(cat.keyword)}`)}
                className="card-flat p-4 flex flex-col items-center gap-2 cursor-pointer group transition-all duration-200 hover:border-blue-500/30 hover:bg-blue-500/5 text-center"
              >
                <span className="text-2xl"><cat.Icon className="w-6 h-6 text-gray-900" /></span>
                <span className="text-xs font-semibold text-slate-600 group-hover:text-blue-600 transition-colors">{cat.label}</span>
              </button>
            ))}
          </div>
        </div>
      </section>

      {/* ── Featured Jobs ── */}
      <section className="py-4 pb-20 px-4">
        <div className="max-w-6xl mx-auto">
          <div className="flex items-end justify-between mb-8">
            <div>
              <p className="section-label mb-1">Latest opportunities</p>
              <h2 className="text-2xl font-bold text-gray-900" style={{ fontFamily: 'Poppins, sans-serif' }}>Featured Jobs</h2>
            </div>
            <Link to="/jobs" className="btn-ghost text-sm py-2 px-3 gap-1">
              View all <ArrowRight className="w-3.5 h-3.5" />
            </Link>
          </div>

          {loading ? (
            <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4">
              {[1,2,3,4,5,6].map(i => (
                <div key={i} className="card-flat p-5 space-y-4 animate-pulse">
                  <div className="skeleton h-10 w-10 rounded-xl" />
                  <div className="skeleton h-5 w-3/4" />
                  <div className="skeleton h-4 w-1/2" />
                  <div className="flex gap-2">
                    <div className="skeleton h-4 w-16 rounded-full" />
                    <div className="skeleton h-4 w-12 rounded-full" />
                  </div>
                </div>
              ))}
            </div>
          ) : featuredJobs.length > 0 ? (
            <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4">
              {featuredJobs.map(job => (
                <div key={job.id} className="animate-fadeInUp">
                  <JobCard job={job} />
                </div>
              ))}
            </div>
          ) : (
            <div className="card-flat p-12 text-center" style={{ color: 'var(--text-muted)' }}>
              No jobs available yet. Check back soon!
            </div>
          )}
        </div>
      </section>

      {/* ── CTA Banner ── */}
      {!token && (
        <section className="py-16 px-4 mb-8">
          <div className="max-w-3xl mx-auto text-center card-flat p-12 rounded-3xl relative overflow-hidden">
            <div className="absolute inset-0 pointer-events-none" aria-hidden
                 style={{ background: 'radial-gradient(ellipse 80% 60% at 50% 100%, rgba(99,102,241,0.08) 0%, transparent 70%)' }} />
            <div className="relative">
              <div className="inline-flex items-center gap-2 badge badge-indigo mb-4">
                <TrendingUp className="w-3.5 h-3.5" /> AI-Powered Matching
              </div>
              <h2 className="text-3xl font-bold text-gray-900 mb-3" style={{ fontFamily: 'Poppins, sans-serif' }}>
                Let AI find the right job for you
              </h2>
              <p className="mb-8 max-w-lg mx-auto" style={{ color: 'var(--text-secondary)' }}>
                Upload your resume, and our semantic engine matches your skills against hundreds of job descriptions — far beyond keyword matching.
              </p>
              <div className="flex flex-col sm:flex-row gap-3 justify-center">
                <Link to="/auth?tab=register" className="btn-cta px-6 py-3 text-sm">
                  Create free account
                </Link>
                <Link to="/jobs" className="btn-ghost px-6 py-3 text-sm">
                  Browse as visitor
                </Link>
              </div>
            </div>
          </div>
        </section>
      )}
    </div>
  );
}
