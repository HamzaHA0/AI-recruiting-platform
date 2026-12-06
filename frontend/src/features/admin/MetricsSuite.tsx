import React from 'react';
import { Users, UserCheck, Briefcase, Sparkles } from 'lucide-react';
import type { AdminMetrics } from '../../api/admin';

interface MetricsSuiteProps {
  metrics: AdminMetrics | null;
}

export default function MetricsSuite({ metrics }: MetricsSuiteProps) {
  return (
    <section className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-5 gap-6">
      {/* Card 1: Candidates */}
      <div className="glass-panel p-6 rounded-3xl text-left space-y-4 relative overflow-hidden border border-slate-900">
        <div className="w-10 h-10 rounded-xl bg-indigo-500/10 text-indigo-400 flex items-center justify-center">
          <Users className="w-5 h-5" />
        </div>
        <div>
          <span className="text-xs text-slate-500 font-semibold block uppercase tracking-wider">Candidates</span>
          <span className="text-3xl font-extrabold text-gray-900 block mt-1 font-mono">
            {metrics ? metrics.totalCandidates : '-'}
          </span>
        </div>
      </div>

      {/* Card 2: Recruiters */}
      <div className="glass-panel p-6 rounded-3xl text-left space-y-4 relative overflow-hidden border border-slate-900">
        <div className="w-10 h-10 rounded-xl bg-teal-500/10 text-teal-400 flex items-center justify-center">
          <UserCheck className="w-5 h-5" />
        </div>
        <div>
          <span className="text-xs text-slate-500 font-semibold block uppercase tracking-wider">Recruiters</span>
          <span className="text-3xl font-extrabold text-gray-900 block mt-1 font-mono">
            {metrics ? metrics.totalRecruiters : '-'}
          </span>
        </div>
      </div>

      {/* Card 3: Postings */}
      <div className="glass-panel p-6 rounded-3xl text-left space-y-4 relative overflow-hidden border border-slate-900">
        <div className="w-10 h-10 rounded-xl bg-purple-500/10 text-purple-400 flex items-center justify-center">
          <Briefcase className="w-5 h-5" />
        </div>
        <div>
          <span className="text-xs text-slate-500 font-semibold block uppercase tracking-wider">Active Jobs</span>
          <span className="text-3xl font-extrabold text-gray-900 block mt-1 font-mono">
            {metrics ? metrics.activeJobPostings : '-'}
          </span>
        </div>
      </div>

      {/* Card 4: Applications */}
      <div className="glass-panel p-6 rounded-3xl text-left space-y-4 relative overflow-hidden border border-slate-900">
        <div className="w-10 h-10 rounded-xl bg-pink-500/10 text-pink-400 flex items-center justify-center">
          <Briefcase className="w-5 h-5" />
        </div>
        <div>
          <span className="text-xs text-slate-500 font-semibold block uppercase tracking-wider">Applications</span>
          <span className="text-3xl font-extrabold text-gray-900 block mt-1 font-mono">
            {metrics ? metrics.totalApplications : '-'}
          </span>
        </div>
      </div>

      {/* Card 5: AI Efficiency */}
      <div className="glass-panel p-6 rounded-3xl text-left space-y-4 relative overflow-hidden border border-indigo-500/20 bg-indigo-950/10">
        <div className="absolute top-0 right-0 w-16 h-16 bg-indigo-500/5 rounded-full blur-2xl"></div>
        <div className="w-10 h-10 rounded-xl bg-indigo-500/20 text-indigo-400 flex items-center justify-center border border-indigo-500/20">
          <Sparkles className="w-5 h-5" />
        </div>
        <div>
          <span className="text-xs text-indigo-300 font-semibold block uppercase tracking-wider">AI Score Avg</span>
          <span className="text-3xl font-extrabold text-gray-900 block mt-1 font-mono">
            {metrics ? `${Math.round(metrics.aiMatchingEfficiency)}%` : '-'}
          </span>
        </div>
      </div>
    </section>
  );
}
