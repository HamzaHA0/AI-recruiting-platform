import React from 'react';
import { Sparkles, Mail, Phone } from 'lucide-react';
import type { CandidateMatch } from '../../../api';

interface CandidateMatchesProps {
  matches: CandidateMatch[];
}

export default function CandidateMatches({ matches }: CandidateMatchesProps) {
  return (
    <div className="xl:col-span-7 space-y-4">
      <h3 className="text-sm font-semibold text-gray-900 flex items-center gap-2">
        <Sparkles className="w-4 h-4" style={{ color: 'var(--color-indigo)' }} />
        Semantic Candidate Matches
        <span className="badge badge-indigo ml-1">{matches.length}</span>
      </h3>
      {matches.length === 0 ? (
        <div className="card-flat p-10 text-center text-sm" style={{ color: 'var(--text-secondary)' }}>
          No candidates matched above the threshold. Try lowering it.
        </div>
      ) : (
        matches.map(cand => (
          <div key={cand.id} className="card-flat p-5 space-y-3">
            <div className="flex items-start justify-between gap-4">
              <div>
                <p className="font-semibold text-gray-900 text-sm">{cand.firstName} {cand.lastName}</p>
                <div className="flex flex-wrap gap-3 text-xs mt-1" style={{ color: 'var(--text-secondary)' }}>
                  <span className="flex items-center gap-1"><Mail className="w-3 h-3" />{cand.email}</span>
                  {cand.phone && <span className="flex items-center gap-1"><Phone className="w-3 h-3" />{cand.phone}</span>}
                </div>
              </div>
              <div className="text-right shrink-0">
                <p className="text-xs font-bold mb-1" style={{ color: 'var(--color-emerald)' }}>
                  {Math.round(cand.matchScore * 100)}% Match
                </p>
                <div className="match-gauge w-20">
                  <div className="match-gauge-fill" style={{ width: `${cand.matchScore * 100}%` }} />
                </div>
              </div>
            </div>
            {cand.experienceSummary && (
              <p className="text-xs line-clamp-2 leading-relaxed" style={{ color: 'var(--text-secondary)' }}>{cand.experienceSummary}</p>
            )}
            <div className="flex flex-wrap gap-1.5">
              {(() => { try { return JSON.parse(cand.skills || '[]'); } catch { return []; } })()
                .slice(0, 5).map((s: string, i: number) => <span key={i} className="badge badge-slate">{s}</span>)}
            </div>
          </div>
        ))
      )}
    </div>
  );
}
