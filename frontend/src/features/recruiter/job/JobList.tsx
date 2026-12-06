import React from 'react';
import { Briefcase, MapPin, Plus, Sparkles } from 'lucide-react';
import type { JobSummary } from '../../../api';

interface JobListProps {
  jobs: JobSummary[];
  onSelectJob: (job: JobSummary) => void;
  onPostNew: () => void;
}

const CONTRACT_COLORS: Record<string, string> = {
  CDI: 'badge-green', CDD: 'badge-blue', Freelance: 'badge-indigo', Internship: 'badge-amber',
};

export default function JobList({ jobs, onSelectJob, onPostNew }: JobListProps) {
  return (
    <div className="space-y-6 animate-fadeInUp">
      <div className="card-flat p-5 flex items-center justify-between">
        <h2 className="text-base font-semibold text-gray-900" style={{ fontFamily: 'Poppins, sans-serif' }}>
          Active Job Postings
        </h2>
        <button onClick={onPostNew} className="btn-primary text-xs py-2 px-4">
          <Plus className="w-4 h-4" /> New Job
        </button>
      </div>

      {jobs.length === 0 ? (
        <div className="card-flat p-16 text-center">
          <Briefcase className="w-12 h-12 mx-auto mb-4" style={{ color: 'var(--text-muted)' }} />
          <p className="font-semibold text-gray-900 mb-1">No job postings yet</p>
          <p className="text-sm mb-6" style={{ color: 'var(--text-secondary)' }}>Post your first job to start receiving applications.</p>
          <button onClick={onPostNew} className="btn-primary px-5 py-2.5 text-sm">
            <Plus className="w-4 h-4" /> Post First Job
          </button>
        </div>
      ) : (
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4">
          {jobs.map(job => (
            <div key={job.id}
                 onClick={() => onSelectJob(job)}
                 className={`card p-5 cursor-pointer space-y-3 transition-all ${job.status === 'CLOSED' ? 'opacity-70 border-dashed' : ''}`}>
              <div className="flex items-start justify-between gap-2">
                <div>
                  <h3 className="font-semibold text-gray-900 text-sm leading-snug line-clamp-2"
                      style={{ fontFamily: 'Poppins, sans-serif' }}>{job.title}</h3>
                  <p className="text-xs mt-0.5" style={{ color: 'var(--text-secondary)' }}>{job.location}</p>
                </div>
                <div className="flex flex-col items-end gap-1.5 shrink-0">
                  <span className={`badge ${CONTRACT_COLORS[job.contractType] || 'badge-slate'}`}>{job.contractType}</span>
                  {job.status === 'CLOSED' ? (
                    <span className="badge badge-slate text-[10px] font-bold">Closed</span>
                  ) : (
                    <span className="badge badge-green text-[10px] font-bold">Active</span>
                  )}
                </div>
              </div>
              <p className="text-xs line-clamp-2" style={{ color: 'var(--text-muted)' }}>{job.description}</p>
              <div className="flex items-center justify-between pt-2 border-t text-xs"
                   style={{ borderColor: 'var(--border)', color: 'var(--text-muted)' }}>
                <span className="flex items-center gap-1"><MapPin className="w-3 h-3" />{job.location}</span>
                <span className="flex items-center gap-1 font-semibold" style={{ color: 'var(--color-indigo)' }}>
                  <Sparkles className="w-3 h-3 animate-pulse-slow" /> View Matches
                </span>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
