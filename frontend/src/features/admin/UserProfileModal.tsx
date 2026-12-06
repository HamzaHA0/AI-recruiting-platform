import React from 'react';
import { X, Download } from 'lucide-react';

interface UserProfileModalProps {
  show: boolean;
  profile: any;
  onClose: () => void;
  onDownloadCv: (candidateId: number, name: string) => void;
}

export default function UserProfileModal({
  show,
  profile,
  onClose,
  onDownloadCv,
}: UserProfileModalProps) {
  if (!show || !profile) return null;

  return (
    <div className="fixed inset-0 bg-slate-950/40 backdrop-blur-sm flex items-center justify-center p-4 z-50 animate-fadeIn">
      <div className="bg-white max-w-lg w-full rounded-3xl p-6 relative flex flex-col gap-5 border border-slate-200/80 shadow-2xl text-left">
        <button
          onClick={onClose}
          className="absolute top-4 right-4 p-2 text-slate-400 hover:text-slate-700 rounded-xl hover:bg-slate-100 transition cursor-pointer bg-transparent border-0"
        >
          <X className="w-5 h-5" />
        </button>

        <header className="flex items-center gap-3">
          <div className="w-10 h-10 rounded-xl bg-indigo-500/10 text-indigo-600 flex items-center justify-center font-bold text-lg">
            {profile.role === 'CANDIDATE' ? 'C' : 'R'}
          </div>
          <div>
            <h3 className="font-extrabold text-slate-900 text-lg">
              {profile.role === 'CANDIDATE' 
                ? `${profile.firstName || ''} ${profile.lastName || ''}` 
                : profile.companyName || 'Recruiter Profile'}
            </h3>
            <span className="text-xs text-slate-400 uppercase font-bold tracking-wider">{profile.role} Account</span>
          </div>
        </header>

        <section className="space-y-4 text-sm">
          <div className="grid grid-cols-2 gap-4">
            <div>
              <span className="text-[10px] text-slate-400 font-bold block uppercase tracking-wider">Email</span>
              <span className="text-slate-800 font-semibold">{profile.email}</span>
            </div>
            <div>
              <span className="text-[10px] text-slate-400 font-bold block uppercase tracking-wider">Registered On</span>
              <span className="text-slate-800 font-semibold">{new Date(profile.createdAt).toLocaleDateString()}</span>
            </div>
          </div>

          {profile.role === 'CANDIDATE' ? (
            <div className="space-y-3 pt-3 border-t border-slate-100">
              <div className="grid grid-cols-2 gap-4">
                <div>
                  <span className="text-[10px] text-slate-400 font-bold block uppercase tracking-wider">Phone</span>
                  <span className="text-slate-800 font-semibold">{profile.phone || 'N/A'}</span>
                </div>
              </div>
              <div>
                <span className="text-[10px] text-slate-400 font-bold block uppercase tracking-wider">Experience Summary</span>
                <p className="text-slate-700 mt-1 bg-slate-50 border border-slate-100 p-4 rounded-2xl text-xs max-h-36 overflow-y-auto whitespace-pre-line leading-relaxed">
                  {profile.experienceSummary || 'No experience summary provided yet.'}
                </p>
              </div>
              <div>
                <span className="text-[10px] text-slate-400 font-bold block uppercase tracking-wider mb-1.5">Extracted Skills</span>
                <div className="flex flex-wrap gap-1.5">
                  {(() => {
                    try {
                      const skillsList = JSON.parse(profile.skills || '[]');
                      return Array.isArray(skillsList) && skillsList.length > 0
                        ? skillsList.map((s: string, idx: number) => (
                            <span key={idx} className="badge badge-indigo text-[10px]">{s}</span>
                          ))
                        : <span className="text-xs text-slate-400 italic">No skills extracted yet.</span>;
                    } catch {
                      return <span className="text-xs text-slate-400 italic">No skills extracted yet.</span>;
                    }
                  })()}
                </div>
              </div>
              {profile.resumeId && (
                <div className="pt-3 flex justify-end">
                  <button
                    onClick={() => onDownloadCv(profile.candidateId, `${profile.firstName} ${profile.lastName}`)}
                    className="btn-primary text-xs py-2 px-4 flex items-center gap-1.5 cursor-pointer text-white font-bold border-0 rounded-xl"
                  >
                    <Download className="w-4 h-4" /> Download CV
                  </button>
                </div>
              )}
            </div>
          ) : (
            <div className="space-y-3 pt-3 border-t border-slate-100">
              <div className="grid grid-cols-2 gap-4">
                <div>
                  <span className="text-[10px] text-slate-400 font-bold block uppercase tracking-wider">Sector</span>
                  <span className="text-slate-800 font-semibold">{profile.companySector || 'N/A'}</span>
                </div>
                <div>
                  <span className="text-[10px] text-slate-400 font-bold block uppercase tracking-wider">Location</span>
                  <span className="text-slate-800 font-semibold">{profile.companyLocation || 'N/A'}</span>
                </div>
              </div>
              <div>
                <span className="text-[10px] text-slate-400 font-bold block uppercase tracking-wider">Website</span>
                {profile.companyWebsite ? (
                  <a href={profile.companyWebsite} target="_blank" rel="noreferrer" className="text-indigo-600 hover:underline block font-semibold mt-0.5">
                    {profile.companyWebsite}
                  </a>
                ) : (
                  <span className="text-slate-400 block">N/A</span>
                )}
              </div>
              <div>
                <span className="text-[10px] text-slate-400 font-bold block uppercase tracking-wider">Description</span>
                <p className="text-slate-700 mt-1 bg-slate-50 border border-slate-100 p-4 rounded-2xl text-xs max-h-36 overflow-y-auto leading-relaxed">
                  {profile.companyDescription || 'No company description provided.'}
                </p>
              </div>
            </div>
          )}
        </section>
      </div>
    </div>
  );
}
