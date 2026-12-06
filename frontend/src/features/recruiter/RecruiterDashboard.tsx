import React from 'react';
import { Briefcase, Plus, Building } from 'lucide-react';
import CompanyProfile from './company/CompanyProfile';
import JobList from './job/JobList';
import JobPostForm from './job/JobPostForm';
import JobDetailPanel from './job/JobDetailPanel';
import CandidateProfileModal from './job/CandidateProfileModal';
import { useRecruiterDashboard } from './hooks/useRecruiterDashboard';

export default function RecruiterDashboard() {
  const {
    activeTab,
    setActiveTab,
    companyName,
    companySector,
    companyLocation,
    companyWebsite,
    companyDescription,
    jobTitle,
    jobDesc,
    jobSkills,
    jobLocation,
    jobContract,
    jobs,
    selectedJob,
    setSelectedJob,
    matches,
    applications,
    threshold,
    setThreshold,
    loadingAi,
    posting,
    selectedProfile,
    showProfileModal,
    setShowProfileModal,
    setSelectedProfile,
    handleUpdateCompany,
    handlePostJob,
    handleEditJobClick,
    handleUpdateJob,
    handleToggleJobStatus,
    handleDeleteJob,
    handleViewCandidateProfile,
    handleDownloadCv,
    handleUpdateStatus,
    handleCompanyFieldChange,
    handleJobFieldChange,
  } = useRecruiterDashboard();

  const TABS = [
    { id: 'jobs',     icon: Briefcase, label: 'Job Openings' },
    { id: 'post-job', icon: Plus,      label: 'Post a Job' },
    { id: 'company',  icon: Building,  label: 'Company' },
  ];

  return (
    <div style={{ minHeight: '100vh', background: 'var(--bg-primary)' }}>
      <div className="max-w-7xl mx-auto px-4 py-8">
        <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4 mb-8">
          <div>
            <h1 className="text-2xl font-bold text-gray-900" style={{ fontFamily: 'Poppins, sans-serif' }}>
              Recruiter Dashboard
            </h1>
            <p className="text-sm mt-0.5" style={{ color: 'var(--text-secondary)' }}>
              {companyName || 'Loading company...'} · {jobs.length} active posting{jobs.length !== 1 ? 's' : ''}
            </p>
          </div>
          <div className="flex gap-3">
            <div className="stat-card text-center" style={{ minWidth: 80 }}>
              <span className="text-2xl font-bold text-gray-900">{jobs.length}</span>
              <span className="text-[10px]" style={{ color: 'var(--text-muted)' }}>Jobs</span>
            </div>
          </div>
        </div>

        <div className="flex gap-1 p-1 rounded-xl mb-8"
             style={{ background: 'var(--bg-surface)', border: '1px solid var(--border)', display: 'inline-flex' }}>
          {TABS.map(t => (
            <button key={t.id}
                    onClick={() => { setActiveTab(t.id); setSelectedJob(null); }}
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

        {activeTab === 'company' && (
          <CompanyProfile
            companyName={companyName} companySector={companySector}
            companyLocation={companyLocation} companyWebsite={companyWebsite}
            companyDescription={companyDescription}
            onFieldChange={handleCompanyFieldChange} onSubmit={handleUpdateCompany}
          />
        )}

        {activeTab === 'post-job' && (
          <JobPostForm
            jobTitle={jobTitle} jobDesc={jobDesc} jobSkills={jobSkills}
            jobLocation={jobLocation} jobContract={jobContract} posting={posting}
            onFieldChange={handleJobFieldChange} onSubmit={handlePostJob}
          />
        )}

        {activeTab === 'edit-job' && (
          <JobPostForm
            jobTitle={jobTitle} jobDesc={jobDesc} jobSkills={jobSkills}
            jobLocation={jobLocation} jobContract={jobContract} posting={posting}
            isEdit={true}
            onFieldChange={handleJobFieldChange} onSubmit={handleUpdateJob}
            onCancel={() => { setActiveTab('jobs'); }}
          />
        )}

        {activeTab === 'jobs' && !selectedJob && (
          <JobList jobs={jobs} onSelectJob={setSelectedJob} onPostNew={() => setActiveTab('post-job')} />
        )}

        {activeTab === 'jobs' && selectedJob && (
          <JobDetailPanel
            selectedJob={selectedJob}
            onBack={() => setSelectedJob(null)}
            onEdit={handleEditJobClick}
            onToggleStatus={handleToggleJobStatus}
            onDelete={handleDeleteJob}
            threshold={threshold}
            onThresholdChange={setThreshold}
            loadingAi={loadingAi}
            matches={matches}
            applications={applications}
            onUpdateStatus={handleUpdateStatus}
            onViewCandidateProfile={handleViewCandidateProfile}
            onDownloadCandidateCv={handleDownloadCv}
          />
        )}
      </div>

      <CandidateProfileModal
        show={showProfileModal}
        profile={selectedProfile}
        onClose={() => { setShowProfileModal(false); setSelectedProfile(null); }}
        onDownloadCv={handleDownloadCv}
      />
    </div>
  );
}
