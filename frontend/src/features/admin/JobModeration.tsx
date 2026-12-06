import React, { useState, useMemo } from 'react';
import { Briefcase, Power, Trash2, Search } from 'lucide-react';
import type { JobSummary } from '../../api/jobs';
import Pagination from '../../components/ui/Pagination';

interface JobModerationProps {
  jobs: JobSummary[];
  loading: boolean;
  onToggleStatus: (jobId: number, currentStatus: string) => void;
  onDeleteJob: (jobId: number) => void;
}

export default function JobModeration({
  jobs,
  loading,
  onToggleStatus,
  onDeleteJob,
}: JobModerationProps) {
  const [searchQuery, setSearchQuery] = useState('');
  const [currentPage, setCurrentPage] = useState(1);
  const itemsPerPage = 10;

  const filteredJobs = useMemo(() => {
    const q = searchQuery.toLowerCase();
    return jobs.filter((job) =>
      job.title.toLowerCase().includes(q) ||
      (job.companyName || '').toLowerCase().includes(q) ||
      (job.location || '').toLowerCase().includes(q)
    );
  }, [jobs, searchQuery]);

  React.useEffect(() => {
    setCurrentPage(1);
  }, [filteredJobs.length]);

  const totalPages = Math.max(1, Math.ceil(filteredJobs.length / itemsPerPage));
  const startIndex = (currentPage - 1) * itemsPerPage;
  const endIndex = Math.min(startIndex + itemsPerPage, filteredJobs.length);
  const paginatedJobs = filteredJobs.slice(startIndex, endIndex);

  return (
    <section className="glass-panel p-6 rounded-3xl text-left space-y-6">
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4">
        <div className="flex items-center gap-2">
          <Briefcase className="w-5 h-5 text-indigo-400" />
          <h3 className="font-extrabold text-gray-900 text-lg">Job Postings Moderation Console</h3>
        </div>

        {/* Search Input */}
        <div className="relative w-full sm:w-72">
          <Search className="w-4 h-4 text-slate-400 absolute left-3 top-1/2 -translate-y-1/2" />
          <input
            type="text"
            placeholder="Search jobs by title, company, location..."
            value={searchQuery}
            onChange={(e) => setSearchQuery(e.target.value)}
            className="input-field pl-9 pr-4 py-2 text-xs"
          />
        </div>
      </div>

      <div className="overflow-x-auto rounded-2xl border border-slate-900">
        <table className="w-full text-left border-collapse text-xs">
          <thead>
            <tr className="bg-slate-950/80 border-b border-slate-900 text-slate-400 uppercase font-extrabold tracking-wider">
              <th className="p-4">Job ID</th>
              <th className="p-4">Job Title</th>
              <th className="p-4">Company Name</th>
              <th className="p-4">Location</th>
              <th className="p-4">Status</th>
              <th className="p-4 text-center">Actions</th>
            </tr>
          </thead>
          <tbody className="divide-y divide-slate-900">
            {paginatedJobs.map((job) => (
              <tr key={job.id} className="hover:bg-slate-900/10 transition">
                <td className="p-4 text-slate-500 font-mono font-bold">#{job.id}</td>
                <td className="p-4 text-gray-900 text-sm font-semibold">{job.title}</td>
                <td className="p-4 text-slate-400">{job.companyName}</td>
                <td className="p-4 text-slate-500">{job.location} ({job.contractType})</td>
                <td className="p-4">
                  <span className={`inline-block px-2 py-0.5 rounded text-[10px] font-bold border uppercase ${
                    job.status === 'ACTIVE'
                      ? 'bg-emerald-500/10 text-emerald-300 border-emerald-500/20'
                      : 'bg-amber-500/10 text-amber-300 border-amber-500/20'
                  }`}>
                    {job.status}
                  </span>
                </td>
                <td className="p-4 flex items-center justify-center gap-2">
                  <button
                    onClick={() => onToggleStatus(job.id, job.status || 'ACTIVE')}
                    className={`p-2 rounded-xl border transition flex items-center gap-1 cursor-pointer ${
                      job.status === 'CLOSED'
                        ? 'bg-emerald-950/20 text-emerald-400 hover:text-white hover:bg-emerald-600 border-emerald-500/15'
                        : 'bg-amber-950/20 text-amber-400 hover:text-white hover:bg-amber-600 border-amber-500/15'
                    }`}
                    title={job.status === 'CLOSED' ? 'Activate Job' : 'Close Job'}
                  >
                    <Power className="w-3.5 h-3.5" />
                    <span className="text-[10px] font-bold">{job.status === 'CLOSED' ? 'Activate' : 'Close'}</span>
                  </button>
                  <button
                    onClick={() => onDeleteJob(job.id)}
                    className="p-2 bg-rose-950/20 text-rose-400 hover:text-white hover:bg-rose-600 border border-rose-500/15 hover:border-rose-600 rounded-xl transition flex items-center justify-center gap-1.5 cursor-pointer"
                    title="Permanently delete job"
                  >
                    <Trash2 className="w-3.5 h-3.5" />
                    <span className="text-[10px] font-bold">Delete</span>
                  </button>
                </td>
              </tr>
            ))}
            {loading && (
              <tr>
                <td colSpan={6} className="p-8 text-center text-slate-500">
                  <span className="w-5 h-5 border-2 border-indigo-500/20 border-t-indigo-500 rounded-full animate-spin inline-block mr-2 align-middle"></span>
                  Loading job postings...
                </td>
              </tr>
            )}
            {filteredJobs.length === 0 && !loading && (
              <tr>
                <td colSpan={6} className="p-8 text-center text-slate-500 italic">
                  No job postings found on the platform.
                </td>
              </tr>
            )}
          </tbody>
        </table>
      </div>

      {/* Pagination Controls */}
      <Pagination
        currentPage={currentPage}
        totalPages={totalPages}
        startIndex={startIndex}
        endIndex={endIndex}
        totalItems={filteredJobs.length}
        itemsLabel="jobs"
        onPageChange={setCurrentPage}
        loading={loading}
      />
    </section>
  );
}
