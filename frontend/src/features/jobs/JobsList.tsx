import React from 'react';
import { Briefcase, MapPin } from 'lucide-react';
import type { JobSummary } from '../../api/jobs';

interface JobsListProps {
  jobs: JobSummary[];
  selectedJobId: number | undefined;
  onSelectJob: (job: JobSummary) => void;
  initialLoading: boolean;
  mobilePanel: boolean;
}

const CONTRACT_COLORS: Record<string, string> = {
  CDI: 'badge-green', CDD: 'badge-blue', Freelance: 'badge-indigo', Internship: 'badge-amber',
};

export default function JobsList({
  jobs,
  selectedJobId,
  onSelectJob,
  initialLoading,
  mobilePanel,
}: JobsListProps) {
  const timeAgo = (dateStr: string): string => {
    if (!dateStr) return '';
    const diff = Date.now() - new Date(dateStr).getTime();
    const days = Math.floor(diff / 86400000);
    if (days === 0) return 'Today';
    if (days === 1) return 'Yesterday';
    if (days < 7) return `${days}d ago`;
    if (days < 30) return `${Math.floor(days / 7)}w ago`;
    return `${Math.floor(days / 30)}mo ago`;
  };

  return (
    <div className={`${selectedJobId && !mobilePanel ? 'hidden lg:block' : ''} lg:w-[420px] xl:w-[480px] border-r overflow-y-auto flex-shrink-0 px-3 py-4 w-full`}
         style={{ borderColor: 'var(--border)' }}>
      {initialLoading ? (
        <div className="space-y-3">
          {Array.from({ length: 8 }).map((_, i) => (
            <div key={i} className="card-flat p-4 space-y-3">
              <div className="skeleton h-5 w-3/4" />
              <div className="skeleton h-4 w-1/2" />
              <div className="skeleton h-4 w-1/4" />
            </div>
          ))}
        </div>
      ) : jobs.length === 0 ? (
        <div className="flex flex-col items-center justify-center py-20 text-center">
          <Briefcase className="w-10 h-10 mb-3 text-slate-300" />
          <p className="font-semibold text-gray-900 mb-1">No jobs found</p>
          <p className="text-sm text-slate-500">Try different keywords or filters</p>
        </div>
      ) : (
        <div className="space-y-2">
          {jobs.map((job: JobSummary) => (
            <button key={job.id}
                    onClick={() => onSelectJob(job)}
                    className={`w-full text-left p-4 rounded-xl transition-all cursor-pointer
                      ${selectedJobId === job.id ? 'bg-blue-50 border border-blue-200 shadow-sm' : 'card-flat hover:border-blue-200'}`}
                    style={selectedJobId !== job.id ? { border: '1px solid var(--border)' } : {}}>
              <div className="flex items-start gap-3">
                <div className="shrink-0 w-10 h-10 rounded-lg bg-blue-100 flex items-center justify-center font-bold text-sm text-blue-700">
                  {job.companyName?.charAt(0).toUpperCase()}
                </div>
                <div className="min-w-0 flex-1">
                  <p className="font-semibold text-gray-900 text-sm leading-snug line-clamp-2">{job.title}</p>
                  <p className="text-xs font-medium text-blue-700 mt-0.5">{job.companyName}</p>
                  <div className="flex flex-wrap items-center gap-2 mt-1.5 text-xs text-slate-500">
                    {job.location && <span className="flex items-center gap-0.5"><MapPin className="w-3 h-3" />{job.location}</span>}
                    <span className={`badge ${CONTRACT_COLORS[job.contractType] || 'badge-slate'}`} style={{ fontSize: '0.6rem', padding: '0.1rem 0.4rem' }}>{job.contractType}</span>
                    {job.createdAt && <span>{timeAgo(job.createdAt)}</span>}
                  </div>
                </div>
              </div>
            </button>
          ))}
        </div>
      )}
    </div>
  );
}
