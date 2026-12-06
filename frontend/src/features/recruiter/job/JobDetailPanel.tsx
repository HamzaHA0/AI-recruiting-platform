import React from 'react';
import { ChevronLeft, MapPin, Edit, Trash2, Power } from 'lucide-react';
import type { JobSummary } from '../../../api/jobs';
import type { Application } from '../../../api/applications';
import type { CandidateMatch } from '../../../api/ai';
import CandidateMatches from './CandidateMatches';
import ApplicationPipeline from './ApplicationPipeline';

interface JobDetailPanelProps {
  selectedJob: JobSummary;
  onBack: () => void;
  onEdit: () => void;
  onToggleStatus: () => void;
  onDelete: () => void;
  threshold: number;
  onThresholdChange: (val: number) => void;
  loadingAi: boolean;
  matches: CandidateMatch[];
  applications: Application[];
  onUpdateStatus: (appId: number, status: string) => void;
  onViewCandidateProfile: (candidateId: number) => void;
  onDownloadCandidateCv: (candidateId: number, name: string) => void;
}

const CONTRACT_COLORS: Record<string, string> = {
  CDI: 'badge-green', CDD: 'badge-blue', Freelance: 'badge-indigo', Internship: 'badge-amber',
};

export default function JobDetailPanel({
  selectedJob,
  onBack,
  onEdit,
  onToggleStatus,
  onDelete,
  threshold,
  onThresholdChange,
  loadingAi,
  matches,
  applications,
  onUpdateStatus,
  onViewCandidateProfile,
  onDownloadCandidateCv,
}: JobDetailPanelProps) {
  return (
    <div className="space-y-6 animate-fadeInUp">
      <div className="card-flat p-5 text-left">
        <button onClick={onBack}
                className="flex items-center gap-1.5 text-sm btn-ghost py-1.5 px-3 mb-4 cursor-pointer border-0">
          <ChevronLeft className="w-4 h-4" /> All Openings
        </button>
        <div className="flex flex-col md:flex-row md:items-center justify-between gap-4">
          <div>
            <h2 className="text-xl font-bold text-gray-900 flex items-center gap-2" style={{ fontFamily: 'Poppins, sans-serif' }}>
              {selectedJob.title}
              {selectedJob.status === 'CLOSED' ? (
                <span className="badge badge-slate text-[10px] uppercase font-extrabold shrink-0">Closed</span>
              ) : (
                <span className="badge badge-green text-[10px] uppercase font-extrabold shrink-0">Active</span>
              )}
            </h2>
            <div className="flex flex-wrap gap-2 mt-2">
              <span className={`badge ${CONTRACT_COLORS[selectedJob.contractType] || 'badge-slate'}`}>{selectedJob.contractType}</span>
              <span className="badge badge-slate flex items-center gap-1"><MapPin className="w-3 h-3" />{selectedJob.location}</span>
            </div>
          </div>
          <div className="flex flex-wrap items-center gap-4">
            {/* Job Actions */}
            <div className="flex items-center gap-2">
              <button
                onClick={onEdit}
                className="px-4 py-2 rounded-xl border border-slate-900/20 bg-slate-900/10 hover:bg-indigo-500 text-indigo-300 hover:text-white font-semibold text-xs transition flex items-center gap-1 cursor-pointer"
              >
                <Edit className="w-3.5 h-3.5" /> Edit
              </button>
              <button
                onClick={onToggleStatus}
                className={`px-4 py-2 rounded-xl border font-semibold text-xs transition flex items-center gap-1 cursor-pointer ${
                  selectedJob.status === 'CLOSED'
                    ? 'border-emerald-950/20 bg-emerald-950/10 hover:bg-emerald-600 text-emerald-300 hover:text-white'
                    : 'border-amber-950/20 bg-amber-950/10 hover:bg-amber-600 text-amber-300 hover:text-white'
                }`}
              >
                <Power className="w-3.5 h-3.5" /> {selectedJob.status === 'CLOSED' ? 'Open Job' : 'Close Job'}
              </button>
              <button
                onClick={onDelete}
                className="px-4 py-2 rounded-xl border border-rose-950/20 bg-rose-950/10 hover:bg-rose-600 text-rose-300 hover:text-white font-semibold text-xs transition flex items-center gap-1 cursor-pointer"
              >
                <Trash2 className="w-3.5 h-3.5" /> Delete
              </button>
            </div>

            <div className="flex items-center gap-3 card-flat px-4 py-2.5 rounded-xl shrink-0">
              <span className="text-xs font-medium" style={{ color: 'var(--text-secondary)' }}>AI Threshold:</span>
              <input type="range" min="0.30" max="0.90" step="0.05" value={threshold}
                     onChange={e => onThresholdChange(parseFloat(e.target.value))}
                     className="w-24 accent-blue-500 cursor-pointer" />
              <span className="text-sm font-bold w-12 text-right font-mono" style={{ color: 'var(--color-blue)' }}>
                {Math.round(threshold * 100)}%
              </span>
            </div>
          </div>
        </div>
      </div>

      {loadingAi ? (
        <div className="card-flat p-10 text-center space-y-3">
          <span className="w-8 h-8 border-2 border-blue-500/20 border-t-blue-500 rounded-full animate-spin inline-block" />
          <p className="text-sm" style={{ color: 'var(--text-secondary)' }}>Running semantic search...</p>
        </div>
      ) : (
        <div className="grid grid-cols-1 xl:grid-cols-12 gap-6">
          <CandidateMatches matches={matches} />
          <ApplicationPipeline
            applications={applications}
            onUpdateStatus={onUpdateStatus}
            onViewCandidateProfile={onViewCandidateProfile}
            onDownloadCandidateCv={onDownloadCandidateCv}
          />
        </div>
      )}
    </div>
  );
}
