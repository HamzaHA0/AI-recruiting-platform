import React from 'react';
import { User } from 'lucide-react';

interface ProfileFormProps {
  firstName: string;
  lastName: string;
  phone: string;
  experienceSummary: string;
  savingProfile: boolean;
  onFieldChange: (field: string, value: string) => void;
  onSubmit: (e: React.FormEvent) => void;
}

export default function ProfileForm({ firstName, lastName, phone, experienceSummary, savingProfile, onFieldChange, onSubmit }: ProfileFormProps) {
  return (
    <div className="card-flat p-6">
      <h2 className="text-base font-semibold text-gray-900 mb-5 flex items-center gap-2"
          style={{ fontFamily: 'Poppins, sans-serif' }}>
        <User className="w-5 h-5" style={{ color: 'var(--color-blue)' }} />
        Personal Information
      </h2>
      <form onSubmit={onSubmit} className="space-y-4">
        <div className="grid grid-cols-2 gap-4">
          <div>
            <label className="block text-xs font-medium mb-1.5" style={{ color: 'var(--text-secondary)' }}>First Name</label>
            <input value={firstName} onChange={e => onFieldChange('firstName', e.target.value)}
                   required className="input-field" placeholder="Yassine" />
          </div>
          <div>
            <label className="block text-xs font-medium mb-1.5" style={{ color: 'var(--text-secondary)' }}>Last Name</label>
            <input value={lastName} onChange={e => onFieldChange('lastName', e.target.value)}
                   required className="input-field" placeholder="Alami" />
          </div>
        </div>
        <div>
          <label className="block text-xs font-medium mb-1.5" style={{ color: 'var(--text-secondary)' }}>Phone</label>
          <input value={phone} onChange={e => onFieldChange('phone', e.target.value)}
                 className="input-field" placeholder="+212 6 12 34 56 78" />
        </div>
        <div>
          <label className="block text-xs font-medium mb-1.5" style={{ color: 'var(--text-secondary)' }}>Experience Summary</label>
          <textarea value={experienceSummary} onChange={e => onFieldChange('experienceSummary', e.target.value)}
                    className="input-field h-28 resize-none" placeholder="Describe your background, roles, and key achievements..." />
        </div>
        <div className="flex justify-end">
          <button type="submit" disabled={savingProfile} className="btn-primary px-5 py-2.5 text-sm">
            {savingProfile ? <span className="w-4 h-4 border-2 border-white/30 border-t-white rounded-full animate-spin" /> : 'Save Changes'}
          </button>
        </div>
      </form>
    </div>
  );
}
