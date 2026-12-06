import React from 'react';
import { Briefcase, X, MapPin, Calendar, CheckCircle } from 'lucide-react';
import type { JobSummary, JobDetail } from '../../api/jobs';

interface JobDetailViewProps {
  selectedJob: JobSummary | null;
  jobDetail: JobDetail | null;
  detailLoading: boolean;
  appliedIds: Set<number>;
  applyLoading: number | null;
  onApply: (jobId: number) => void;
  mobilePanel: boolean;
  onCloseMobile: () => void;
}

const CONTRACT_COLORS: Record<string, string> = {
  CDI: 'badge-green', CDD: 'badge-blue', Freelance: 'badge-indigo', Internship: 'badge-amber',
};

export default function JobDetailView({
  selectedJob,
  jobDetail,
  detailLoading,
  appliedIds,
  applyLoading,
  onApply,
  mobilePanel,
  onCloseMobile,
}: JobDetailViewProps) {
  const displayJob = jobDetail || selectedJob;

  const skills: string[] = React.useMemo(() => {
    if (!displayJob) return [];
    try { return JSON.parse(displayJob.requiredSkills || '[]'); } catch { return []; }
  }, [displayJob]);

  return (
    <div className={`${!selectedJob ? 'hidden lg:flex' : ''} flex-1 overflow-y-auto bg-white ${mobilePanel ? 'fixed inset-0 z-50 lg:static lg:z-auto' : ''}`}>
      {!selectedJob ? (
        <div className="hidden lg:flex flex-col items-center justify-center w-full text-center py-32">
          <Briefcase className="w-16 h-16 mb-4 text-slate-200" />
          <p className="text-lg font-semibold text-gray-900">Select a job to view details</p>
          <p className="text-sm text-slate-500 mt-1">Browse the list and click on a position</p>
        </div>
      ) : (
        <div className="p-6 lg:p-8 max-w-3xl mx-auto w-full">
          <button onClick={onCloseMobile}
                  className="lg:hidden btn-ghost text-sm py-1.5 px-3 mb-4 cursor-pointer border-0">
            <X className="w-4 h-4" /> Back to list
          </button>

          {detailLoading ? (
            <div className="space-y-4 animate-pulse py-8">
              <div className="skeleton h-8 w-2/3" />
              <div className="skeleton h-5 w-1/3" />
              <div className="skeleton h-32 w-full" />
            </div>
          ) : !displayJob ? null : (() => {
            const detail = displayJob as JobDetail;
            return (
            <>
              <div className="flex items-start gap-4 mb-6">
                <div className="shrink-0 w-14 h-14 rounded-xl bg-blue-100 flex items-center justify-center text-xl font-bold text-blue-700">
                  {detail.companyName?.charAt(0).toUpperCase()}
                </div>
                <div className="min-w-0">
                  <h1 className="text-xl font-bold text-gray-900 leading-tight">{detail.title}</h1>
                  <p className="font-semibold text-blue-700 mt-0.5">{detail.companyName}</p>
                  <div className="flex flex-wrap items-center gap-3 mt-2 text-sm text-slate-500">
                    {detail.location && <span className="flex items-center gap-1"><MapPin className="w-3.5 h-3.5" />{detail.location}</span>}
                    {detail.createdAt && <span className="flex items-center gap-1"><Calendar className="w-3.5 h-3.5" />{detail.createdAt}</span>}
                  </div>
                </div>
              </div>

              <div className="flex flex-wrap gap-2 mb-6">
                <span className={`badge ${CONTRACT_COLORS[detail.contractType] || 'badge-slate'}`}>{detail.contractType}</span>
                {detail.companySector && <span className="badge badge-indigo">{detail.companySector}</span>}
              </div>

              <div className="mb-6">
                {appliedIds.has(detail.id) ? (
                  <div className="inline-flex items-center gap-2 px-4 py-2 rounded-lg bg-green-50 border border-green-200 text-green-700 text-sm font-semibold">
                    <CheckCircle className="w-4 h-4" /> Applied
                  </div>
                ) : (
                  <button onClick={() => onApply(detail.id)} disabled={applyLoading === detail.id}
                          className="btn-cta px-6 py-2.5 text-sm cursor-pointer border-0 text-white bg-indigo-600 hover:bg-indigo-700 rounded-xl font-bold">
                    {applyLoading === detail.id ? <span className="w-4 h-4 border-2 border-white/30 border-t-white rounded-full animate-spin" /> : 'Apply Now'}
                  </button>
                )}
              </div>

              <div className="mb-6">
                <h2 className="text-base font-semibold text-gray-900 mb-3">Job Description</h2>
                <div className="text-sm leading-relaxed whitespace-pre-line text-slate-600" style={{ lineHeight: 1.8 }}>
                  {detail.description || 'No description provided.'}
                </div>
              </div>

              {skills.length > 0 && (
                <div>
                  <h2 className="text-base font-semibold text-gray-900 mb-3">Required Skills</h2>
                  <div className="flex flex-wrap gap-2">
                    {skills.map((s, i) => (
                      <span key={i} className="badge badge-blue" style={{ padding: '0.35rem 0.75rem', fontSize: '0.8rem' }}>
                        <CheckCircle className="w-3 h-3" /> {s}
                      </span>
                    ))}
                  </div>
                </div>
              )}
            </>
            );
          })()}
        </div>
      )}
    </div>
  );
}
