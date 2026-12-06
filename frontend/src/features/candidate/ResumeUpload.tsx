import React from 'react';
import { FileText, Upload, CheckCircle, X, Send, Check, Loader2 } from 'lucide-react';
import type { ResumeInfo } from '../../api';

interface ResumeUploadProps {
  resumeInfo: ResumeInfo | null;
  loadingResume: boolean;
  file: File | null;
  uploading: boolean;
  onFileChange: (file: File | null) => void;
  onUpload: (e: React.FormEvent) => void;
  onDelete: () => void;
}

function ResumeParsingLoader() {
  const [currentStep, setCurrentStep] = React.useState(0);
  const [progress, setProgress] = React.useState(0);

  const steps = [
    { label: 'Uploading document to secure server...', duration: 1200 },
    { label: 'Processing document layout & content...', duration: 1800 },
    { label: 'Analyzing professional experience & history...', duration: 2800 },
    { label: 'Extracting key skills & qualifications...', duration: 2200 },
    { label: 'Structuring profile data for analysis...', duration: 2500 },
    { label: 'Optimizing profile compatibility...', duration: 1800 },
    { label: 'Finding compatible job openings...', duration: 1500 }
  ];

  React.useEffect(() => {
    let elapsed = 0;
    const intervalTime = 100;
    const totalDuration = steps.reduce((sum, s) => sum + s.duration, 0);

    const timer = setInterval(() => {
      elapsed += intervalTime;
      
      // Calculate current active step based on accumulated durations
      let accumulated = 0;
      let activeIndex = steps.length - 1;
      for (let i = 0; i < steps.length; i++) {
        accumulated += steps[i].duration;
        if (elapsed < accumulated) {
          activeIndex = i;
          break;
        }
      }
      
      setCurrentStep(activeIndex);

      // Smooth progress calculation, cap at 98% until backend responds fully
      const calculatedProgress = Math.min(98, Math.round((elapsed / totalDuration) * 98));
      setProgress(calculatedProgress);
    }, intervalTime);

    return () => clearInterval(timer);
  }, []);

  return (
    <div className="flex flex-col md:flex-row items-center md:items-start gap-6 py-4 animate-fadeIn">
      {/* Visual Scan Container */}
      <div className="relative w-32 h-40 bg-slate-50 border border-slate-200 rounded-xl flex flex-col items-center justify-center shrink-0 overflow-hidden shadow-inner">
        <div className="absolute inset-0 bg-gradient-to-b from-blue-500/5 to-transparent pointer-events-none" />
        
        {/* Glowing Laser Scan Bar */}
        <div className="absolute left-0 right-0 h-1 bg-gradient-to-r from-transparent via-blue-500 to-transparent shadow-[0_0_8px_rgba(59,130,246,0.8)] animate-scan z-10" />

        {/* Decorative Document Layout Lines */}
        <div className="flex flex-col gap-2.5 w-20">
          <div className="h-2 bg-slate-200 rounded w-2/3" />
          <div className="h-2 bg-slate-200 rounded w-full" />
          <div className="h-2 bg-slate-200 rounded w-5/6" />
          <div className="h-2 bg-slate-200 rounded w-1/2" />
          <div className="h-2 bg-slate-200 rounded w-3/4" />
          <div className="h-2 bg-slate-200 rounded w-full" />
        </div>
        
        {/* Pulsing AI Chip indicator */}
        <div className="absolute bottom-3 right-3 w-5 h-5 rounded bg-blue-100 flex items-center justify-center">
          <div className="w-2 h-2 rounded bg-blue-600 animate-ping" />
        </div>
      </div>

      {/* Stepper & Text Details */}
      <div className="flex-1 w-full flex flex-col gap-4">
        <div>
          <div className="flex justify-between items-center mb-1.5">
            <span className="text-sm font-semibold text-blue-900 animate-pulse-slow">Analyzing your CV...</span>
            <span className="text-xs font-semibold text-blue-700">{progress}%</span>
          </div>
          {/* Progress Bar */}
          <div className="w-full bg-slate-100 rounded-full h-2 overflow-hidden border border-slate-200/50">
            <div 
              className="bg-gradient-to-r from-blue-500 to-blue-700 h-full rounded-full transition-all duration-300 ease-out shadow-[0_1px_2px_rgba(59,130,246,0.2)]"
              style={{ width: `${progress}%` }}
            />
          </div>
        </div>

        {/* Step List */}
        <div className="flex flex-col gap-2.5">
          {steps.map((step, idx) => {
            const isCompleted = idx < currentStep;
            const isActive = idx === currentStep;

            return (
              <div 
                key={idx} 
                className={`flex items-start gap-3 transition-opacity duration-300 ${
                  isCompleted ? 'opacity-100' : isActive ? 'opacity-100 font-medium' : 'opacity-40'
                }`}
              >
                <div className="mt-0.5 shrink-0">
                  {isCompleted ? (
                    <div className="w-4 h-4 rounded-full bg-emerald-100 border border-emerald-300 flex items-center justify-center">
                      <Check className="w-2.5 h-2.5 text-emerald-600 stroke-[3]" />
                    </div>
                  ) : isActive ? (
                    <div className="w-4 h-4 rounded-full bg-blue-100 border border-blue-400 flex items-center justify-center">
                      <Loader2 className="w-2.5 h-2.5 text-blue-600 animate-spin" />
                    </div>
                  ) : (
                    <div className="w-4 h-4 rounded-full bg-slate-100 border border-slate-200 flex items-center justify-center">
                      <div className="w-1.5 h-1.5 rounded-full bg-slate-400" />
                    </div>
                  )}
                </div>
                <span className={`text-xs ${isCompleted ? 'text-slate-500 line-through decoration-slate-200' : isActive ? 'text-blue-900' : 'text-slate-500'}`}>
                  {step.label}
                </span>
              </div>
            );
          })}
        </div>
      </div>
    </div>
  );
}

export default function ResumeUpload({ resumeInfo, loadingResume, file, uploading, onFileChange, onUpload, onDelete }: ResumeUploadProps) {
  return (
    <div className="card-flat p-6">
      <h2 className="text-base font-semibold text-gray-900 mb-4 flex items-center gap-2"
          style={{ fontFamily: 'Poppins, sans-serif' }}>
        <FileText className="w-5 h-5" style={{ color: 'var(--color-blue)' }} />
        Resume / CV
      </h2>

      {uploading ? (
        <ResumeParsingLoader />
      ) : loadingResume ? (
        <div className="skeleton h-20 rounded-xl" />
      ) : resumeInfo ? (
        <div className="flex flex-col sm:flex-row items-start sm:items-center justify-between gap-4 p-4 rounded-xl"
             style={{ background: 'rgba(16,185,129,0.07)', border: '1px solid rgba(16,185,129,0.2)' }}>
          <div className="flex items-center gap-3">
            <CheckCircle className="w-8 h-8 shrink-0" style={{ color: 'var(--color-emerald)' }} />
            <div>
              <p className="font-semibold text-gray-900 text-sm">CV Uploaded & AI-Parsed</p>
              <p className="text-xs mt-0.5" style={{ color: 'var(--text-secondary)' }}>
                {resumeInfo.fileName || 'resume.pdf'} · Skills auto-extracted
              </p>
            </div>
          </div>
          <div className="flex gap-2 shrink-0">
            <label htmlFor="replace-file" className="btn-ghost text-xs py-2 px-3 cursor-pointer">
              <Upload className="w-3.5 h-3.5" /> Replace
              <input id="replace-file" type="file" accept=".pdf,.docx,.txt" className="sr-only"
                     onChange={e => onFileChange(e.target.files?.[0] || null)} />
            </label>
            {file && (
              <button onClick={onUpload} disabled={uploading}
                      className="btn-primary text-xs py-2 px-3">
                {uploading ? <span className="w-3.5 h-3.5 border-2 border-white/30 border-t-white rounded-full animate-spin" /> : 'Upload'}
              </button>
            )}
            <button onClick={onDelete}
                    className="btn-ghost text-xs py-2 px-3"
                    style={{ color: '#FB7185', borderColor: 'rgba(244,63,94,0.2)' }}>
              <X className="w-3.5 h-3.5" /> Remove
            </button>
          </div>
        </div>
      ) : (
        <form onSubmit={onUpload}>
          <label htmlFor="upload-file"
                 className="flex flex-col items-center justify-center gap-3 p-8 rounded-xl border-2 border-dashed cursor-pointer transition-colors"
                 style={{ borderColor: file ? 'var(--color-blue)' : 'var(--border)',
                          background: file ? 'rgba(59,130,246,0.05)' : 'transparent' }}>
            <input id="upload-file" type="file" accept=".pdf,.docx,.txt" required className="sr-only"
                   onChange={e => onFileChange(e.target.files?.[0] || null)} />
            <div className="w-12 h-12 rounded-2xl flex items-center justify-center"
                 style={{ background: 'rgba(59,130,246,0.1)' }}>
              <Upload className="w-6 h-6" style={{ color: 'var(--color-blue)' }} />
            </div>
            <div className="text-center">
              <p className="font-semibold text-gray-900 text-sm">{file ? file.name : 'Drag & drop or click to upload'}</p>
              <p className="text-xs mt-1" style={{ color: 'var(--text-muted)' }}>PDF, DOCX or TXT · Max 5MB</p>
            </div>
          </label>
          {file && (
            <div className="flex justify-end gap-2 mt-3">
              <button type="button" onClick={() => onFileChange(null)} className="btn-ghost text-xs py-2 px-4">Clear</button>
              <button type="submit" disabled={uploading} className="btn-cta text-xs py-2 px-4">
                {uploading ? <span className="w-4 h-4 border-2 border-white/30 border-t-white rounded-full animate-spin" />
                           : <><Send className="w-3.5 h-3.5" /> Parse with AI</>}
              </button>
            </div>
          )}
        </form>
      )}
    </div>
  );
}
