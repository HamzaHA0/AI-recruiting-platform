import React, { useState, useEffect, useCallback } from 'react';
import { useSearchParams, useNavigate, useParams } from 'react-router-dom';
import { Search, MapPin, X } from 'lucide-react';
import { useToast } from '../../components/ui/Toast';
import { jobs as jobsApi } from '../../api/jobs';
import { applications } from '../../api/applications';
import type { JobSummary, JobDetail } from '../../api/jobs';
import type { Application } from '../../api/applications';
import JobsList from './JobsList';
import JobDetailView from './JobDetailView';

const CONTRACT_TYPES: string[] = ['All', 'CDI', 'CDD', 'Freelance', 'Internship'];

export default function JobsPage() {
  const toast = useToast();
  const [searchParams, setSearchParams] = useSearchParams();
  const navigate = useNavigate();
  const token = localStorage.getItem('token');
  const role = localStorage.getItem('role');

  const { id: routeJobId } = useParams<{ id: string }>();
  const [jobs, setJobs] = useState<JobSummary[]>([]);
  const [initialLoading, setInitialLoading] = useState<boolean>(true);
  const [selectedJob, setSelectedJob] = useState<JobSummary | null>(null);
  const [jobDetail, setJobDetail] = useState<JobDetail | null>(null);
  const [detailLoading, setDetailLoading] = useState<boolean>(false);
  const [keyword, setKeyword] = useState<string>(searchParams.get('keyword') || '');
  const [location, setLocation] = useState<string>(searchParams.get('location') || '');
  const [contract, setContract] = useState<string>(searchParams.get('contractType') || 'All');
  const [appliedIds, setAppliedIds] = useState<Set<number>>(new Set());
  const [applyLoading, setApplyLoading] = useState<number | null>(null);
  const [mobilePanel, setMobilePanel] = useState<boolean>(false);

  useEffect(() => {
    if (token && role === 'CANDIDATE') {
      applications.myApplications()
        .then((data: Application[]) => {
          if (Array.isArray(data)) setAppliedIds(new Set(data.map(a => a.job?.id).filter((id): id is number => id != null)));
        })
        .catch(() => toast('Failed to load your applications', 'warning'));
    }
  }, [token, role]);

  const fetchJobs = useCallback(() => {
    const params = new URLSearchParams();
    if (keyword.trim()) params.set('keyword', keyword.trim());
    if (location.trim()) params.set('location', location.trim());
    if (contract !== 'All') params.set('contractType', contract);

    jobsApi.list(Object.fromEntries(params))
      .then((data: JobSummary[]) => { setJobs(Array.isArray(data) ? data : []); setInitialLoading(false); })
      .catch(() => { setInitialLoading(false); toast('Failed to load jobs', 'error'); });
  }, [keyword, location, contract]);

  useEffect(() => {
    setKeyword(searchParams.get('keyword') || '');
    setLocation(searchParams.get('location') || '');
    setContract(searchParams.get('contractType') || 'All');
  }, [searchParams]);

  useEffect(() => { if (jobs.length === 0) setInitialLoading(true); fetchJobs(); }, [fetchJobs]);

  // Auto-select job from route param
  useEffect(() => {
    if (routeJobId && jobs.length > 0) {
      const found = jobs.find(j => String(j.id) === routeJobId);
      if (found) { setSelectedJob(found); setMobilePanel(true); }
    }
  }, [routeJobId, jobs]);

  // Fetch full job detail when selected
  useEffect(() => {
    if (!selectedJob) { setJobDetail(null); return; }
    setDetailLoading(true);
    jobsApi.detail(selectedJob.id)
      .then((data: JobDetail) => setJobDetail(data))
      .catch(() => toast('Failed to load job details', 'error'))
      .finally(() => setDetailLoading(false));
  }, [selectedJob]);

  const handleSearch = (e: React.FormEvent) => {
    e.preventDefault();
    const p: Record<string, string> = {};
    if (keyword.trim()) p.keyword = keyword.trim();
    if (location.trim()) p.location = location.trim();
    if (contract !== 'All') p.contractType = contract;
    setSearchParams(p);
  };

  const clearFilters = () => {
    setKeyword(''); setLocation(''); setContract('All'); setSearchParams({});
  };

  const handleApply = async (jobId: number) => {
    if (!token) { navigate('/auth'); return; }
    setApplyLoading(jobId);
    try {
      await applications.apply(jobId);
      setAppliedIds(prev => new Set([...prev, jobId]));
      toast('Application submitted!');
    } catch (err: any) { toast(err.message, 'error'); }
    finally { setApplyLoading(null); }
  };

  const hasFilters = keyword || location || contract !== 'All';

  return (
    <div className="min-h-screen flex flex-col" style={{ background: 'var(--bg-primary)' }}>
      {/* ── Search Header ── */}
      <div className="border-b py-5 px-4 sticky top-16 z-40" style={{ borderColor: 'var(--border)', background: 'var(--bg-surface)' }}>
        <div className="max-w-7xl mx-auto space-y-3">
          <h1 className="text-xl font-bold text-gray-900">
            {initialLoading ? 'Searching...' : `${jobs.length} Job${jobs.length !== 1 ? 's' : ''} Found`}
          </h1>
          <form onSubmit={handleSearch} className="flex gap-2">
            <div className="relative flex-1">
              <Search className="absolute left-3 top-1/2 -translate-y-1/2 w-4 h-4 text-slate-400" />
              <input type="text" value={keyword} onChange={e => setKeyword(e.target.value)}
                     placeholder="Job title, skills, company..." className="input-field pl-9 h-10 text-sm" />
            </div>
            <div className="relative w-48 hidden md:block">
              <MapPin className="absolute left-3 top-1/2 -translate-y-1/2 w-4 h-4 text-slate-400" />
              <input type="text" value={location} onChange={e => setLocation(e.target.value)}
                     placeholder="Location..." className="input-field pl-9 h-10 text-sm" />
            </div>
            <button type="submit" className="btn-primary px-5 h-10">Search</button>
          </form>
          <div className="flex flex-wrap gap-1.5">
            {CONTRACT_TYPES.map(c => (
              <button key={c} onClick={() => setContract(c)}
                      className={`badge cursor-pointer transition-all ${contract === c ? 'badge-blue' : 'badge-slate'}`}
                      style={{ padding: '0.25rem 0.7rem', fontSize: '0.7rem' }}>
                {c}
              </button>
            ))}
            {hasFilters && (
              <button onClick={clearFilters} className="badge text-rose-600 cursor-pointer"
                      style={{ padding: '0.25rem 0.7rem', fontSize: '0.7rem', background: '#FFF1F2', border: '1px solid #FECDD3' }}>
                <X className="w-3 h-3" /> Clear
              </button>
            )}
          </div>
        </div>
      </div>

      {/* ── Indeed-like Split Layout ── */}
      <div className="flex-1 flex max-w-7xl mx-auto w-full" style={{ height: 'calc(100vh - 180px)' }}>
        {/* LEFT: Job List */}
        <JobsList
          jobs={jobs}
          selectedJobId={selectedJob?.id}
          onSelectJob={(job) => { setSelectedJob(job); setMobilePanel(true); }}
          initialLoading={initialLoading}
          mobilePanel={mobilePanel}
        />

        {/* RIGHT: Job Detail */}
        <JobDetailView
          selectedJob={selectedJob}
          jobDetail={jobDetail}
          detailLoading={detailLoading}
          appliedIds={appliedIds}
          applyLoading={applyLoading}
          onApply={handleApply}
          mobilePanel={mobilePanel}
          onCloseMobile={() => setMobilePanel(false)}
        />
      </div>
    </div>
  );
}
