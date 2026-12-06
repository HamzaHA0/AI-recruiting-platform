import React from 'react';
import { Plus, Sparkles } from 'lucide-react';

interface JobPostFormProps {
  jobTitle: string;
  jobDesc: string;
  jobSkills: string;
  jobLocation: string;
  jobContract: string;
  posting: boolean;
  onFieldChange: (field: string, value: string) => void;
  onSubmit: (e: React.FormEvent) => void;
  isEdit?: boolean;
  onCancel?: () => void;
}

export default function JobPostForm({
  jobTitle, jobDesc, jobSkills, jobLocation, jobContract, posting,
  onFieldChange, onSubmit, isEdit = false, onCancel
}: JobPostFormProps) {
  return (
    <div className="max-w-2xl animate-fadeInUp">
      <div className="card-flat p-7">
        <h2 className="text-base font-semibold text-gray-900 mb-5 flex items-center gap-2"
            style={{ fontFamily: 'Poppins, sans-serif' }}>
          <Plus className="w-5 h-5" style={{ color: 'var(--color-blue)' }} /> {isEdit ? 'Edit Job Opening' : 'Post New Job Opening'}
        </h2>
        <form onSubmit={onSubmit} className="space-y-4">
          <div>
            <label className="block text-xs font-medium mb-1.5" style={{ color: 'var(--text-secondary)' }}>Job Title</label>
            <input required value={jobTitle} onChange={e => onFieldChange('jobTitle', e.target.value)}
                   className="input-field" placeholder="e.g. Senior Backend Engineer" />
          </div>
          <div className="grid grid-cols-2 gap-4">
            <div>
              <label className="block text-xs font-medium mb-1.5" style={{ color: 'var(--text-secondary)' }}>Contract Type</label>
              <select value={jobContract} onChange={e => onFieldChange('jobContract', e.target.value)} className="input-field">
                <option value="CDI">CDI — Permanent</option>
                <option value="CDD">CDD — Fixed Term</option>
                <option value="Freelance">Freelance</option>
                <option value="Internship">Internship</option>
              </select>
            </div>
            <div>
              <label className="block text-xs font-medium mb-1.5" style={{ color: 'var(--text-secondary)' }}>Location</label>
              <input required value={jobLocation} onChange={e => onFieldChange('jobLocation', e.target.value)}
                     className="input-field" placeholder="Rabat, Morocco" />
            </div>
          </div>
          <div>
            <label className="block text-xs font-medium mb-1.5" style={{ color: 'var(--text-secondary)' }}>Required Skills (comma-separated)</label>
            <input required value={jobSkills} onChange={e => onFieldChange('jobSkills', e.target.value)}
                   className="input-field" placeholder="Java, Spring Boot, MySQL, Docker" />
          </div>
          <div>
            <label className="block text-xs font-medium mb-1.5" style={{ color: 'var(--text-secondary)' }}>Job Description</label>
            <textarea required value={jobDesc} onChange={e => onFieldChange('jobDesc', e.target.value)}
                      className="input-field h-36 resize-none"
                      placeholder="Describe the role, responsibilities, and requirements..." />
          </div>
          <div className="flex justify-end gap-3">
            {isEdit && onCancel && (
              <button type="button" onClick={onCancel} disabled={posting} className="btn-ghost px-5 py-2.5 text-sm">
                Cancel
              </button>
            )}
            <button type="submit" disabled={posting} className="btn-cta px-6 py-2.5 text-sm">
              {posting
                ? <span className="w-4 h-4 border-2 border-white/30 border-t-white rounded-full animate-spin" />
                : <>{isEdit ? 'Save Changes' : <><Sparkles className="w-4 h-4" /> Publish & Vectorize</>}</>}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}
