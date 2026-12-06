import React from 'react';
import { useNavigate } from 'react-router-dom';
import { MapPin, Clock, Building, Sparkles } from 'lucide-react';
import type { JobSummary } from '../api';

const CONTRACT_COLORS: Record<string, string> = {
  CDI:        'badge-green',
  CDD:        'badge-blue',
  Freelance:  'badge-indigo',
  Internship: 'badge-amber',
};

function timeAgo(dateStr?: string): string {
  if (!dateStr) return '';
  const diff = Date.now() - new Date(dateStr).getTime();
  const days = Math.floor(diff / 86400000);
  if (days === 0) return 'Today';
  if (days === 1) return 'Yesterday';
  if (days < 7)  return `${days}d ago`;
  if (days < 30) return `${Math.floor(days / 7)}w ago`;
  return `${Math.floor(days / 30)}mo ago`;
}

interface JobCardProps {
  job: JobSummary;
  matchScore?: number;
  onApply?: (jobId: number) => void;
  alreadyApplied?: boolean;
}

export default function JobCard({ job, matchScore, onApply, alreadyApplied }: JobCardProps) {
  const navigate = useNavigate();

  const handleClick = () => navigate(`/jobs/${job.id}`);

  const skills: string[] = React.useMemo(() => {
    try { return JSON.parse(job.requiredSkills || '[]').slice(0, 4); }
    catch { return []; }
  }, [job.requiredSkills]);

  const contractColor = CONTRACT_COLORS[job.contractType] || 'badge-slate';
  const pct = matchScore != null ? Math.round(matchScore * 100) : null;

  return (
    <div
      className="card-flat p-4 flex flex-col gap-3 cursor-pointer group"
      onClick={handleClick}
      role="article"
      aria-label={`${job.title} at ${job.companyName}`}
    >
      <div className="flex items-start justify-between gap-3">
        <div className="shrink-0 w-10 h-10 rounded-lg bg-blue-100 flex items-center justify-center font-bold text-sm text-blue-700">
          {job.companyName ? job.companyName.charAt(0).toUpperCase() : <Building className="w-5 h-5" />}
        </div>
        {pct != null && (
          <div className="shrink-0 text-right">
            <div className="flex items-center gap-1 mb-1 justify-end">
              <Sparkles className="w-3 h-3 text-indigo-400 animate-pulse-slow" />
              <span className="text-[10px] font-bold text-indigo-300 uppercase tracking-widest">{pct}% Match</span>
            </div>
            <div className="match-gauge w-20">
              <div className="match-gauge-fill" style={{ width: `${pct}%` }} />
            </div>
          </div>
        )}
      </div>

      <div className="space-y-0.5 flex-grow">
        <h3 className="font-semibold text-gray-900 text-sm leading-snug group-hover:text-blue-600 transition-colors line-clamp-2">
          {job.title}
        </h3>
        <p className="text-xs font-medium text-blue-700">{job.companyName}</p>
      </div>

      <div className="flex flex-wrap items-center gap-2 text-xs text-slate-500">
        {job.location && (
          <span className="flex items-center gap-0.5"><MapPin className="w-3.5 h-3.5" />{job.location}</span>
        )}
        {job.createdAt && (
          <span className="flex items-center gap-0.5"><Clock className="w-3.5 h-3.5" />{timeAgo(job.createdAt)}</span>
        )}
      </div>

      {skills.length > 0 && (
        <div className="flex flex-wrap gap-1.5">
          {skills.map((s, i) => (
            <span key={i} className="badge badge-slate">{s}</span>
          ))}
        </div>
      )}

      <div className="flex items-center justify-between gap-2 pt-1 border-t border-gray-100">
        <span className={`badge ${contractColor}`}>{job.contractType}</span>
        {onApply && (
          <button
            onClick={e => { e.stopPropagation(); onApply(job.id); }}
            disabled={alreadyApplied}
            className={alreadyApplied ? 'badge badge-slate cursor-not-allowed' : 'btn-cta py-1.5 px-3 text-xs'}
          >
            {alreadyApplied ? '✓ Applied' : 'Easy Apply'}
          </button>
        )}
      </div>
    </div>
  );
}
