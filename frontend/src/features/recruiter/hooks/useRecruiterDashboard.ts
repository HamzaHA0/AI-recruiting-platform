import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { useToast } from '../../../components/ui/Toast';
import { recruiters } from '../../../api/recruiters';
import { jobs as jobsApi } from '../../../api/jobs';
import { applications as applicationsApi } from '../../../api/applications';
import { candidates } from '../../../api/candidates';
import { ai } from '../../../api/ai';
import type { Company } from '../../../api/recruiters';
import type { JobSummary } from '../../../api/jobs';
import type { Application } from '../../../api/applications';
import type { CandidateProfile } from '../../../api/candidates';
import type { CandidateMatch } from '../../../api/ai';

export function useRecruiterDashboard() {
  const navigate = useNavigate();
  const toast = useToast();
  const [activeTab, setActiveTab] = useState<string>('jobs');

  const [companyName, setCompanyName]       = useState<string>('');
  const [companySector, setCompanySector]   = useState<string>('');
  const [companyLocation, setCompanyLocation] = useState<string>('');
  const [companyWebsite, setCompanyWebsite] = useState<string>('');
  const [companyDescription, setCompanyDescription] = useState<string>('');

  const [jobTitle, setJobTitle]     = useState<string>('');
  const [jobDesc, setJobDesc]       = useState<string>('');
  const [jobSkills, setJobSkills]   = useState<string>('');
  const [jobLocation, setJobLocation] = useState<string>('');
  const [jobContract, setJobContract] = useState<string>('CDI');

  const [jobs, setJobs]               = useState<JobSummary[]>([]);
  const [selectedJob, setSelectedJob] = useState<JobSummary | null>(null);
  const [matches, setMatches]         = useState<CandidateMatch[]>([]);
  const [applications, setApplications] = useState<Application[]>([]);
  const [threshold, setThreshold]     = useState<number>(0.60);
  const [loadingAi, setLoadingAi]     = useState<boolean>(false);
  const [posting, setPosting]         = useState<boolean>(false);

  const [selectedProfile, setSelectedProfile] = useState<CandidateProfile | null>(null);
  const [loadingProfile, setLoadingProfile] = useState<boolean>(false);
  const [showProfileModal, setShowProfileModal] = useState<boolean>(false);

  const token = localStorage.getItem('token');

  useEffect(() => {
    if (!token || localStorage.getItem('role') !== 'RECRUITER') { navigate('/auth'); return; }
    fetchCompany(); fetchJobs();
  }, [token]);

  useEffect(() => {
    if (selectedJob) fetchJobDetails(selectedJob.id);
  }, [selectedJob, threshold]);

  const fetchCompany = async () => {
    try {
      const d: Company = await recruiters.company.get();
      setCompanyName(d.name || ''); setCompanySector(d.sector || '');
      setCompanyLocation(d.location || ''); setCompanyWebsite(d.website || '');
      setCompanyDescription(d.description || '');
    } catch {
      toast('Failed to load company profile', 'error');
    }
  };

  const handleUpdateCompany = async (e: React.FormEvent) => {
    e.preventDefault();
    try {
      await recruiters.company.update({ name: companyName, sector: companySector, location: companyLocation, website: companyWebsite, description: companyDescription });
      toast('Company profile updated!');
      fetchCompany();
    } catch (err: any) { toast(err.message, 'error'); }
  };

  const fetchJobs = async () => {
    try {
      const data: JobSummary[] = await jobsApi.recruiterList();
      setJobs(data);
    } catch {
      toast('Failed to load jobs', 'error');
    }
  };

  const handlePostJob = async (e: React.FormEvent) => {
    e.preventDefault(); setPosting(true);
    try {
      const skillsArray: string[] = jobSkills.split(',').map(s => s.trim()).filter(Boolean);
      await jobsApi.create({ title: jobTitle, description: jobDesc, requiredSkills: JSON.stringify(skillsArray), location: jobLocation, contractType: jobContract });
      toast('Job offer published and vectorized!');
      setJobTitle(''); setJobDesc(''); setJobSkills(''); setJobLocation('');
      fetchJobs(); setActiveTab('jobs');
    } catch (err: any) { toast(err.message, 'error'); }
    finally { setPosting(false); }
  };

  const handleEditJobClick = () => {
    if (!selectedJob) return;
    setJobTitle(selectedJob.title);
    setJobDesc(selectedJob.description || '');
    try {
      const skillsArray = JSON.parse(selectedJob.requiredSkills);
      setJobSkills(Array.isArray(skillsArray) ? skillsArray.join(', ') : selectedJob.requiredSkills);
    } catch {
      setJobSkills(selectedJob.requiredSkills || '');
    }
    setJobLocation(selectedJob.location);
    setJobContract(selectedJob.contractType);
    setActiveTab('edit-job');
  };

  const handleUpdateJob = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!selectedJob) return;
    setPosting(true);
    try {
      const skillsArray: string[] = jobSkills.split(',').map(s => s.trim()).filter(Boolean);
      await jobsApi.update(selectedJob.id, {
        title: jobTitle,
        description: jobDesc,
        requiredSkills: JSON.stringify(skillsArray),
        location: jobLocation,
        contractType: jobContract
      });
      toast('Job offer updated and re-vectorized!');
      setJobTitle(''); setJobDesc(''); setJobSkills(''); setJobLocation('');
      setSelectedJob(null);
      fetchJobs();
      setActiveTab('jobs');
    } catch (err: any) { toast(err.message, 'error'); }
    finally { setPosting(false); }
  };

  const handleToggleJobStatus = async () => {
    if (!selectedJob) return;
    const newStatus = selectedJob.status === 'CLOSED' ? 'ACTIVE' : 'CLOSED';
    try {
      await jobsApi.updateStatus(selectedJob.id, newStatus);
      toast(`Job status updated to ${newStatus}`);
      setSelectedJob({ ...selectedJob, status: newStatus });
      fetchJobs();
    } catch (err: any) { toast(err.message, 'error'); }
  };

  const handleDeleteJob = async () => {
    if (!selectedJob) return;
    if (!window.confirm("Are you sure you want to permanently delete this job offer? This action cannot be undone.")) return;
    try {
      await jobsApi.delete(selectedJob.id);
      toast('Job offer deleted successfully');
      setSelectedJob(null);
      fetchJobs();
    } catch (err: any) { toast(err.message, 'error'); }
  };

  const handleViewCandidateProfile = async (candidateId: number) => {
    setLoadingProfile(true);
    try {
      const data = await candidates.get(candidateId);
      setSelectedProfile(data);
      setShowProfileModal(true);
    } catch (e: any) {
      toast(e.message || 'Failed to load candidate profile', 'error');
    } finally {
      setLoadingProfile(false);
    }
  };

  const handleDownloadCv = async (candidateId: number, name: string) => {
    try {
      const blob = await candidates.resume.download(candidateId);
      const url = window.URL.createObjectURL(blob);
      const link = document.createElement('a');
      link.href = url;
      link.setAttribute('download', `cv_${name.replace(/\s+/g, '_').toLowerCase()}.pdf`);
      document.body.appendChild(link);
      link.click();
      link.parentNode?.removeChild(link);
      window.URL.revokeObjectURL(url);
      toast('CV downloaded successfully');
    } catch (err: any) {
      toast(err.message || 'Failed to download CV', 'error');
    }
  };

  const fetchJobDetails = async (jobId: number) => {
    setLoadingAi(true);
    try {
      const [mData, aData]: [CandidateMatch[], Application[]] = await Promise.all([
        ai.matchJobToResumes(jobId, threshold),
        applicationsApi.forJob(jobId),
      ]);
      setMatches(mData);
      setApplications(aData);
    } catch {
      toast('Failed to fetch job details', 'error');
    } finally { setLoadingAi(false); }
  };

  const handleUpdateStatus = async (appId: number, newStatus: string) => {
    try {
      await applicationsApi.updateStatus(appId, newStatus);
      toast(`Status changed to ${newStatus}`);
      if (selectedJob) fetchJobDetails(selectedJob.id);
    } catch (err: any) { toast(err.message, 'error'); }
  };

  const handleCompanyFieldChange = (field: string, value: string) => {
    const setters: Record<string, React.Dispatch<React.SetStateAction<string>>> = { companyName: setCompanyName, companySector: setCompanySector, companyLocation: setCompanyLocation, companyWebsite: setCompanyWebsite, companyDescription: setCompanyDescription };
    setters[field]?.(value);
  };

  const handleJobFieldChange = (field: string, value: string) => {
    const setters: Record<string, React.Dispatch<React.SetStateAction<string>>> = { jobTitle: setJobTitle, jobDesc: setJobDesc, jobSkills: setJobSkills, jobLocation: setJobLocation, jobContract: setJobContract };
    setters[field]?.(value);
  };

  return {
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
    loadingProfile,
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
  };
}
