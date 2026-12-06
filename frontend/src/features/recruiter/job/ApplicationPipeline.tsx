import React from 'react';
import { Users, Eye, Download } from 'lucide-react';
import type { Application } from '../../../api';

interface ApplicationPipelineProps {
  applications: Application[];
  onUpdateStatus: (appId: number, status: string) => void;
  onViewCandidateProfile: (candidateId: number) => void;
  onDownloadCandidateCv: (candidateId: number, name: string) => void;
}

const STATUS_STYLES: Record<string, { class: string; label: string }> = {
  RECEIVED:    { class: 'badge-blue',   label: 'Received' },
  SHORTLISTED: { class: 'badge-amber',  label: 'Shortlisted' },
  ACCEPTED:    { class: 'badge-green',  label: 'Accepted' },
  REJECTED:    { class: 'badge-rose',   label: 'Rejected' },
};

export default function ApplicationPipeline({
  applications, onUpdateStatus, onViewCandidateProfile, onDownloadCandidateCv
}: ApplicationPipelineProps) {
  return (
    <div className="xl:col-span-5 space-y-4">
      <h3 className="text-sm font-semibold text-gray-900 flex items-center gap-2">
        <Users className="w-4 h-4" style={{ color: 'var(--color-blue)' }} />
        Submitted Applications
        <span className="badge badge-blue ml-1">{applications.length}</span>
      </h3>
      {applications.length === 0 ? (
        <div className="card-flat p-10 text-center text-sm" style={{ color: 'var(--text-secondary)' }}>
          No applications submitted yet.
        </div>
      ) : (
        applications.map(app => {
          const st = STATUS_STYLES[app.status] || { class: 'badge-slate', label: app.status };
          return (
            <div key={app.id} className="card-flat p-5 space-y-3">
              <div className="flex items-start justify-between gap-3">
                <div>
                  <p className="font-semibold text-gray-900 text-sm">
                    {app.candidate?.firstName} {app.candidate?.lastName}
                  </p>
                  <p className="text-xs mt-0.5" style={{ color: 'var(--text-secondary)' }}>
                    Applied {new Date(app.appliedAt).toLocaleDateString()}
                  </p>
                  <div className="flex items-center gap-4 mt-2">
                    {(() => {
                      const cand = app.candidate;
                      if (!cand) return null;
                      return (
                        <>
                          <button
                            onClick={() => onViewCandidateProfile(cand.id)}
                            className="text-xs text-blue-400 hover:text-blue-300 font-semibold flex items-center gap-1 cursor-pointer bg-transparent border-0 p-0"
                          >
                            <Eye className="w-3.5 h-3.5" /> View Profile
                          </button>
                          <button
                            onClick={() => onDownloadCandidateCv(cand.id, `${cand.firstName} ${cand.lastName}`)}
                            className="text-xs text-emerald-400 hover:text-emerald-300 font-semibold flex items-center gap-1 cursor-pointer bg-transparent border-0 p-0"
                          >
                            <Download className="w-3.5 h-3.5" /> Download CV
                          </button>
                        </>
                      );
                    })()}
                  </div>
                </div>
                <div className="text-right shrink-0">
                  {app.matchingScore != null && (
                    <p className="text-xs font-bold" style={{ color: 'var(--color-blue)' }}>
                      {Math.round(app.matchingScore)}% match
                    </p>
                  )}
                </div>
              </div>
              <div className="flex items-center justify-between pt-2 border-t" style={{ borderColor: 'var(--border)' }}>
                <span className={`badge ${st.class}`}>{st.label}</span>
                <div className="flex gap-1">
                  {['SHORTLISTED', 'ACCEPTED', 'REJECTED'].map(s => (
                    <button key={s}
                            onClick={() => onUpdateStatus(app.id, s)}
                            className="text-[10px] px-2 py-1 rounded-lg border transition-colors cursor-pointer"
                            style={{
                              border: '1px solid var(--border)',
                              color: s === 'ACCEPTED' ? '#34D399' : s === 'REJECTED' ? '#FB7185' : '#FCD34D',
                              background: 'transparent'
                            }}
                            onMouseEnter={e => e.currentTarget.style.background = 'var(--bg-surface-3)'}
                            onMouseLeave={e => e.currentTarget.style.background = 'transparent'}>
                      {s.charAt(0) + s.slice(1).toLowerCase()}
                    </button>
                  ))}
                </div>
              </div>
            </div>
          );
        })
      )}
    </div>
  );
}
