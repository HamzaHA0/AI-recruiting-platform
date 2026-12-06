import React from 'react';
import { useNavigate, Link } from 'react-router-dom';
import { Briefcase } from 'lucide-react';
import type { Application } from '../../api';

interface ApplicationListProps {
  applications: Application[];
}

const STATUS_STYLES: Record<string, { class: string; label: string }> = {
  RECEIVED:    { class: 'badge-blue',   label: 'Received' },
  SHORTLISTED: { class: 'badge-amber',  label: 'Shortlisted' },
  ACCEPTED:    { class: 'badge-green',  label: 'Accepted' },
  REJECTED:    { class: 'badge-rose',   label: 'Rejected' },
};

export default function ApplicationList({ applications }: ApplicationListProps) {
  const navigate = useNavigate();

  return (
    <div className="space-y-4 animate-fadeInUp">
      <div className="card-flat p-5 flex items-center justify-between">
        <h2 className="text-base font-semibold text-gray-900" style={{ fontFamily: 'Poppins, sans-serif' }}>
          My Applications
        </h2>
        <span className="badge badge-blue">{applications.length} total</span>
      </div>

      {applications.length === 0 ? (
        <div className="card-flat p-14 text-center">
          <Briefcase className="w-12 h-12 mx-auto mb-4" style={{ color: 'var(--text-muted)' }} />
          <p className="font-semibold text-gray-900 mb-1">No applications yet</p>
          <p className="text-sm mb-6" style={{ color: 'var(--text-secondary)' }}>Browse jobs and apply to start tracking your progress.</p>
          <Link to="/jobs" className="btn-primary text-sm px-5 py-2.5">Browse Jobs</Link>
        </div>
      ) : (
        <div className="space-y-3">
          {applications.map(app => {
            const st = STATUS_STYLES[app.status] || { class: 'badge-slate', label: app.status };
            return (
              <div key={app.id} className="card-flat p-5 flex flex-col sm:flex-row sm:items-center justify-between gap-4"
                   onClick={() => navigate(`/jobs/${app.job?.id}`)}
                   style={{ cursor: 'pointer' }}>
                <div className="flex items-center gap-4">
                  <div className="w-10 h-10 rounded-xl shrink-0 flex items-center justify-center font-bold text-sm"
                       style={{ background: 'var(--bg-surface-3)', color: 'var(--color-blue)', border: '1px solid var(--border)' }}>
                    {app.job?.company?.name?.charAt(0) || '?'}
                  </div>
                  <div>
                    <p className="font-semibold text-gray-900 text-sm">{app.job?.title || 'Unknown position'}</p>
                    <p className="text-xs" style={{ color: 'var(--text-secondary)' }}>
                      {app.job?.company?.name || ''}
                      {app.appliedAt && ` · Applied ${new Date(app.appliedAt).toLocaleDateString()}`}
                    </p>
                  </div>
                </div>
                <div className="flex items-center gap-3 shrink-0">
                  {app.matchingScore != null && (
                    <div className="text-right">
                      <p className="text-xs font-bold" style={{ color: 'var(--color-emerald)' }}>
                        {Math.round(app.matchingScore)}% match
                      </p>
                      <div className="match-gauge w-16 mt-1">
                        <div className="match-gauge-fill" style={{ width: `${app.matchingScore}%` }} />
                      </div>
                    </div>
                  )}
                  <span className={`badge ${st.class}`}>{st.label}</span>
                </div>
              </div>
            );
          })}
        </div>
      )}
    </div>
  );
}
