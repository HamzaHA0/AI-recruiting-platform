import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { User, FileText, Sparkles, Briefcase } from 'lucide-react';
import { useToast } from '../../components/ui/Toast';
import { candidates } from '../../api/candidates';
import { applications as applicationsApi } from '../../api/applications';
import { ai } from '../../api/ai';
import type { CandidateProfile, ResumeInfo } from '../../api/candidates';
import type { Application } from '../../api/applications';
import type { JobMatch } from '../../api/ai';
import ProfileForm from './ProfileForm';
import SkillsManager from './SkillsManager';
import ResumeUpload from './ResumeUpload';
import AIRecommendations from './AIRecommendations';
import ApplicationList from './ApplicationList';

export default function CandidateDashboard() {
  const navigate = useNavigate();
  const toast = useToast();
  const [activeTab, setActiveTab] = useState<string>('profile');

  const [profile, setProfile]               = useState<CandidateProfile | null>(null);
  const [firstName, setFirstName]           = useState<string>('');
  const [lastName, setLastName]             = useState<string>('');
  const [phone, setPhone]                   = useState<string>('');
  const [experienceSummary, setExperienceSummary] = useState<string>('');
  const [skillsList, setSkillsList]         = useState<string[]>([]);
  const [newSkill, setNewSkill]             = useState<string>('');

  const [file, setFile]                     = useState<File | null>(null);
  const [uploading, setUploading]           = useState<boolean>(false);
  const [resumeInfo, setResumeInfo]         = useState<ResumeInfo | null>(null);
  const [loadingResume, setLoadingResume]   = useState<boolean>(false);

  const [recommendations, setRecommendations] = useState<JobMatch[]>([]);
  const [matchingThreshold, setMatchingThreshold] = useState<number>(0.40);
  const [loadingAi, setLoadingAi]           = useState<boolean>(false);

  const [applications, setApplications]     = useState<Application[]>([]);
  const [savingProfile, setSavingProfile]   = useState<boolean>(false);

  const token      = localStorage.getItem('token');
  const candidateId = localStorage.getItem('profileId');

  useEffect(() => {
    if (!token || localStorage.getItem('role') !== 'CANDIDATE') { navigate('/auth'); return; }
    fetchProfile(); fetchApplications(); fetchResumeInfo();
  }, [token]);

  useEffect(() => {
    if (activeTab === 'recommendations' && candidateId) fetchRecommendations();
  }, [activeTab, matchingThreshold]);

  const fetchProfile = async () => {
    try {
      const d: CandidateProfile = await candidates.profile.get();
      setProfile(d);
      setFirstName(d.firstName || '');
      setLastName(d.lastName || '');
      setPhone(d.phone || '');
      setExperienceSummary(d.experienceSummary || '');
      try { setSkillsList(JSON.parse(d.skills || '[]')); } catch { setSkillsList([]); }
    } catch {
      toast('Failed to load profile', 'error');
    }
  };

  const fetchResumeInfo = async () => {
    setLoadingResume(true);
    try {
      const d: ResumeInfo = await candidates.resume.get();
      setResumeInfo(d.hasResume ? d : null);
    } catch {
      setResumeInfo(null);
    }
    finally { setLoadingResume(false); }
  };

  const handleUpdateProfile = async (e: React.FormEvent) => {
    e.preventDefault();
    setSavingProfile(true);
    try {
      await candidates.profile.update({ firstName, lastName, phone, experienceSummary, skills: JSON.stringify(skillsList) });
      toast('Profile saved!');
      fetchProfile();
    } catch (err: any) {
      toast(err.message, 'error');
    } finally {
      setSavingProfile(false);
    }
  };

  const handleFieldChange = (field: string, value: string) => {
    const setters: Record<string, React.Dispatch<React.SetStateAction<string>>> = { firstName: setFirstName, lastName: setLastName, phone: setPhone, experienceSummary: setExperienceSummary };
    setters[field]?.(value);
  };

  const handleAddSkill = () => {
    const s = newSkill.trim();
    if (s && !skillsList.includes(s)) { setSkillsList([...skillsList, s]); }
    setNewSkill('');
  };

  const handleFileUpload = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!file) return;
    setUploading(true);
    try {
      await candidates.resume.upload(file);
      toast('Resume uploaded & AI-parsed successfully!');
      setFile(null); fetchProfile(); fetchResumeInfo();
    } catch (err: any) {
      toast(err.message, 'error');
    }
    finally { setUploading(false); }
  };

  const handleDeleteResume = async () => {
    if (!window.confirm('Delete your resume? This will reset your AI match scores.')) return;
    try {
      await candidates.resume.delete();
      setResumeInfo(null); toast('Resume deleted.'); fetchProfile();
    } catch (err: any) {
      toast(err.message, 'error');
    }
  };

  const fetchRecommendations = async () => {
    setLoadingAi(true);
    try {
      const data: JobMatch[] = await ai.matchResumeToJobs(Number(candidateId), matchingThreshold);
      setRecommendations(data);
    } catch (e: any) {
      toast(e.message || 'Failed to fetch AI recommendations', 'error');
    }
    finally { setLoadingAi(false); }
  };

  const fetchApplications = async () => {
    try {
      const data: Application[] = await applicationsApi.myApplications();
      setApplications(data);
    } catch {
      toast('Failed to load applications', 'error');
    }
  };

  const handleApply = async (jobId: number) => {
    try {
      await applicationsApi.apply(jobId);
      toast('Applied successfully!');
      fetchApplications();
    } catch (err: any) {
      toast(err.message, 'error');
    }
  };

  const appliedJobIds = new Set(applications.map(a => a.job?.id).filter((id): id is number => id != null));

  const TABS: { id: string; icon: React.ComponentType<{ className?: string }>; label: string }[] = [
    { id: 'profile',         icon: User,       label: 'My Profile' },
    { id: 'recommendations', icon: Sparkles,   label: 'AI Jobs' },
    { id: 'applications',    icon: Briefcase,  label: 'Applications' },
  ];

  return (
    <div style={{ minHeight: '100vh', background: 'var(--bg-primary)' }}>
      <div className="max-w-6xl mx-auto px-4 py-8">
        <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4 mb-8">
          <div>
            <h1 className="text-2xl font-bold text-gray-900" style={{ fontFamily: 'Poppins, sans-serif' }}>
              {firstName ? `Welcome back, ${firstName}` : 'Candidate Dashboard'}
            </h1>
            <p className="text-sm mt-0.5" style={{ color: 'var(--text-secondary)' }}>
              {resumeInfo ? '✓ Resume active · AI matching enabled' : 'Upload your CV to unlock AI job matching'}
            </p>
          </div>
          <div className="flex gap-3">
            <div className="stat-card text-center" style={{ minWidth: 80 }}>
              <span className="text-2xl font-bold text-gray-900">{applications.length}</span>
              <span className="text-[10px]" style={{ color: 'var(--text-muted)' }}>Applied</span>
            </div>
            <div className="stat-card text-center" style={{ minWidth: 80 }}>
              <span className="text-2xl font-bold text-gray-900">{skillsList.length}</span>
              <span className="text-[10px]" style={{ color: 'var(--text-muted)' }}>Skills</span>
            </div>
          </div>
        </div>

        <div className="flex gap-1 p-1 rounded-xl mb-8"
             style={{ background: 'var(--bg-surface)', border: '1px solid var(--border)', display: 'inline-flex' }}>
          {TABS.map(t => (
            <button key={t.id} onClick={() => setActiveTab(t.id)}
                    className="flex items-center gap-2 px-4 py-2.5 rounded-xl text-sm font-medium transition-all duration-200 cursor-pointer"
                    style={{
                      background: activeTab === t.id ? 'var(--color-blue)' : 'transparent',
                      color: activeTab === t.id ? '#fff' : 'var(--text-secondary)',
                      boxShadow: activeTab === t.id ? '0 2px 12px rgba(59,130,246,0.3)' : 'none',
                    }}>
              <t.icon className="w-4 h-4" />
              <span className="hidden sm:inline">{t.label}</span>
            </button>
          ))}
        </div>

        {activeTab === 'profile' && (
          <div className="grid grid-cols-1 lg:grid-cols-3 gap-6 animate-fadeInUp">
            <div className="lg:col-span-3">
              <ResumeUpload
                resumeInfo={resumeInfo} loadingResume={loadingResume}
                file={file} uploading={uploading}
                onFileChange={setFile} onUpload={handleFileUpload} onDelete={handleDeleteResume}
              />
            </div>
            <div className="lg:col-span-2">
              <ProfileForm
                firstName={firstName} lastName={lastName} phone={phone}
                experienceSummary={experienceSummary} savingProfile={savingProfile}
                onFieldChange={handleFieldChange} onSubmit={handleUpdateProfile}
              />
            </div>
            <SkillsManager
              skillsList={skillsList} newSkill={newSkill}
              onNewSkillChange={(e: React.ChangeEvent<HTMLInputElement>) => setNewSkill(e.target.value)}
              onAddSkill={handleAddSkill} onRemoveSkill={(i: number) => setSkillsList(skillsList.filter((_, j) => j !== i))}
            />
          </div>
        )}

        {activeTab === 'recommendations' && (
          <AIRecommendations
            resumeInfo={resumeInfo} recommendations={recommendations}
            loadingAi={loadingAi} matchingThreshold={matchingThreshold}
            appliedJobIds={appliedJobIds}
            onThresholdChange={setMatchingThreshold}
            onApply={handleApply}
            onGoToProfile={() => setActiveTab('profile')}
          />
        )}

        {activeTab === 'applications' && (
          <ApplicationList applications={applications} />
        )}
      </div>
    </div>
  );
}
