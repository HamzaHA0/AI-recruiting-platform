import React from 'react';
import { Building } from 'lucide-react';

interface CompanyProfileProps {
  companyName: string;
  companySector: string;
  companyLocation: string;
  companyWebsite: string;
  companyDescription: string;
  onFieldChange: (field: string, value: string) => void;
  onSubmit: (e: React.FormEvent) => void;
}

export default function CompanyProfile({
  companyName, companySector, companyLocation, companyWebsite, companyDescription,
  onFieldChange, onSubmit
}: CompanyProfileProps) {
  return (
    <div className="max-w-2xl animate-fadeInUp">
      <div className="card-flat p-7">
        <h2 className="text-base font-semibold text-gray-900 mb-5 flex items-center gap-2"
            style={{ fontFamily: 'Poppins, sans-serif' }}>
          <Building className="w-5 h-5" style={{ color: 'var(--color-blue)' }} /> Company Profile
        </h2>
        <form onSubmit={onSubmit} className="space-y-4">
          <div>
            <label className="block text-xs font-medium mb-1.5" style={{ color: 'var(--text-secondary)' }}>Company Name</label>
            <input required value={companyName} onChange={e => onFieldChange('companyName', e.target.value)} className="input-field" />
          </div>
          <div className="grid grid-cols-2 gap-4">
            <div>
              <label className="block text-xs font-medium mb-1.5" style={{ color: 'var(--text-secondary)' }}>Sector</label>
              <input value={companySector} onChange={e => onFieldChange('companySector', e.target.value)} className="input-field" />
            </div>
            <div>
              <label className="block text-xs font-medium mb-1.5" style={{ color: 'var(--text-secondary)' }}>Location</label>
              <input value={companyLocation} onChange={e => onFieldChange('companyLocation', e.target.value)} className="input-field" />
            </div>
          </div>
          <div>
            <label className="block text-xs font-medium mb-1.5" style={{ color: 'var(--text-secondary)' }}>Website</label>
            <input value={companyWebsite} onChange={e => onFieldChange('companyWebsite', e.target.value)} className="input-field" placeholder="https://" />
          </div>
          <div>
            <label className="block text-xs font-medium mb-1.5" style={{ color: 'var(--text-secondary)' }}>Description</label>
            <textarea value={companyDescription} onChange={e => onFieldChange('companyDescription', e.target.value)}
                      className="input-field h-28 resize-none" />
          </div>
          <div className="flex justify-end">
            <button type="submit" className="btn-primary px-5 py-2.5 text-sm">Save Profile</button>
          </div>
        </form>
      </div>
    </div>
  );
}
