import React from 'react';
import { Sparkles, AlertCircle } from 'lucide-react';
import JobCard from '../../components/JobCard';
import type { ResumeInfo } from '../../api';
import type { JobMatch } from '../../api';

interface AIRecommendationsProps {
  resumeInfo: ResumeInfo | null;
  recommendations: JobMatch[];
  loadingAi: boolean;
  matchingThreshold: number;
  appliedJobIds: Set<number>;
  onThresholdChange: (val: number) => void;
  onApply: (jobId: number) => void;
  onGoToProfile: () => void;
}

export default function AIRecommendations({
  resumeInfo, recommendations, loadingAi, matchingThreshold, appliedJobIds,
  onThresholdChange, onApply, onGoToProfile
}: AIRecommendationsProps) {
  return (
    <div className="space-y-6 animate-fadeInUp">
      <div className="card-flat p-5 flex flex-col sm:flex-row sm:items-center justify-between gap-4">
        <div>
          <h2 className="text-base font-semibold text-gray-900" style={{ fontFamily: 'Poppins, sans-serif' }}>
            AI Job Recommendations
          </h2>
          <p className="text-xs mt-0.5" style={{ color: 'var(--text-secondary)' }}>
            Semantic cosine distance matching against all active job offers
          </p>
        </div>
        <div className="flex items-center gap-3 shrink-0">
          <label className="text-xs font-medium" style={{ color: 'var(--text-secondary)' }}>Min Match:</label>
          <input type="range" min="0.20" max="0.90" step="0.05"
                 value={matchingThreshold}
                 onChange={e => onThresholdChange(parseFloat(e.target.value))}
                 className="w-28 accent-blue-500" />
          <span className="text-xs font-bold w-10 text-right" style={{ color: 'var(--color-blue)', fontFamily: 'monospace' }}>
            {Math.round(matchingThreshold * 100)}%
          </span>
        </div>
      </div>

      {!resumeInfo && (
        <div className="card-flat p-8 flex items-center gap-4"
             style={{ borderColor: 'rgba(245,158,11,0.2)', background: 'rgba(245,158,11,0.03)' }}>
          <AlertCircle className="w-7 h-7 shrink-0" style={{ color: 'var(--color-amber)' }} />
          <div>
            <p className="font-semibold text-gray-900 text-sm">No resume uploaded</p>
            <p className="text-xs mt-0.5" style={{ color: 'var(--text-secondary)' }}>
              Upload your CV on the Profile tab to enable semantic AI matching.
            </p>
          </div>
          <button onClick={onGoToProfile} className="btn-primary text-xs py-2 px-4 ml-auto shrink-0">
            Upload CV
          </button>
        </div>
      )}

      {loadingAi ? (
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4">
          {[1,2,3].map(i => (
            <div key={i} className="card-flat p-5 space-y-4">
              <div className="skeleton h-10 w-10 rounded-xl" />
              <div className="skeleton h-5 w-3/4" /><div className="skeleton h-4 w-1/2" />
            </div>
          ))}
        </div>
      ) : recommendations.length === 0 ? (
        <div className="card-flat p-14 text-center">
          <Sparkles className="w-12 h-12 mx-auto mb-4 animate-pulse-slow" style={{ color: 'var(--text-muted)' }} />
          <p className="font-semibold text-gray-900 mb-1">No matches above {Math.round(matchingThreshold * 100)}%</p>
          <p className="text-sm" style={{ color: 'var(--text-secondary)' }}>Try lowering the threshold or uploading a more detailed CV.</p>
        </div>
      ) : (
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4">
          {recommendations.map((match, i) => (
            <div key={match.id} className="animate-fadeInUp" style={{ animationDelay: `${i * 40}ms` }}>
              <JobCard
                job={{ ...match, companyName: match.companyName, requiredSkills: match.requiredSkills } as any}
                matchScore={match.matchScore}
                onApply={onApply}
                alreadyApplied={appliedJobIds.has(match.id)}
              />
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
