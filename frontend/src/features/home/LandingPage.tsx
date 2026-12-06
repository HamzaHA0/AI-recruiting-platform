import React from 'react';
import { useNavigate } from 'react-router-dom';
import { Sparkles, FileText, CheckCircle, Shield, Briefcase, Users, ArrowRight } from 'lucide-react';

export default function LandingPage() {
  const navigate = useNavigate();

  return (
    <div className="min-h-screen flex flex-col justify-between">
      {/* Header */}
      <header className="w-full max-w-7xl mx-auto px-6 py-5 flex justify-between items-center z-10">
        <div className="flex items-center gap-2 cursor-pointer" onClick={() => navigate('/')}>
          <div className="w-10 h-10 rounded-xl bg-gradient-to-tr from-indigo-500 to-emerald-400 flex items-center justify-center shadow-lg shadow-indigo-500/25">
            <span className="font-extrabold text-gray-900 text-lg">P</span>
          </div>
          <span className="font-extrabold text-xl tracking-tight bg-gradient-to-r from-white to-slate-400 bg-clip-text text-transparent">HireVibe</span>
          <span className="text-[10px] uppercase tracking-widest text-emerald-400 font-bold border border-emerald-400/20 px-1.5 py-0.5 rounded bg-emerald-950/30">Intelligent Recruitment Portal</span>
        </div>
        <button
          onClick={() => navigate('/auth')}
          className="px-5 py-2 rounded-xl text-sm font-semibold border border-slate-200 bg-white hover:bg-indigo-600 hover:text-white transition-all duration-300"
        >
          Sign In
        </button>
      </header>

      {/* Hero Section */}
      <main className="flex-grow flex items-center justify-center py-12 px-6">
        <div className="max-w-6xl w-full grid grid-cols-1 lg:grid-cols-12 gap-12 items-center">
          
          {/* Left Text */}
          <div className="lg:col-span-7 text-left space-y-6">
            <div className="inline-flex items-center gap-1.5 px-3 py-1 rounded-full text-xs font-medium bg-indigo-500/10 text-indigo-300 border border-indigo-500/20">
              <Sparkles className="w-3.5 h-3.5" />
              <span>Next-Gen Semantic Recruitment Matching</span>
            </div>
            <h1 className="text-4xl md:text-5xl lg:text-6xl font-extrabold tracking-tight leading-none text-gray-900 font-sans">
              Connect Resumes to Jobs <br />
              <span className="bg-gradient-to-r from-indigo-400 via-purple-400 to-emerald-400 bg-clip-text text-transparent">
                With Unbiased AI
              </span>
            </h1>
            <p className="text-slate-400 text-lg leading-relaxed max-w-2xl font-light">
              HireVibe is an intelligent recruitment portal designed for École High-Tech, Rabat. By leveraging dense multilingual embeddings from Google Gemini, we match candidates to job offers with high semantic precision, eliminating demographic biases.
            </p>
            <div className="flex flex-wrap gap-4 pt-4">
              <button
                onClick={() => navigate('/auth')}
                className="px-8 py-4 rounded-2xl bg-indigo-600 hover:bg-indigo-500 text-white font-semibold flex items-center gap-2 shadow-lg shadow-indigo-600/30 hover:shadow-indigo-600/50 hover:-translate-y-0.5 transition-all duration-300"
              >
                <span>Find Your Match</span>
                <ArrowRight className="w-5 h-5" />
              </button>
              <button
                onClick={() => {
                  const element = document.getElementById('features');
                  element?.scrollIntoView({ behavior: 'smooth' });
                }}
                className="px-8 py-4 rounded-xl border border-slate-200 bg-white hover:bg-slate-50 text-slate-600 font-semibold transition-all duration-300"
              >
                Learn More
              </button>
            </div>
          </div>

          {/* Right Cards Widget */}
          <div className="lg:col-span-5 flex justify-center">
            <div className="w-full max-w-sm glass-panel p-8 rounded-2xl space-y-6 relative overflow-hidden shadow-md">
              <div className="absolute top-0 right-0 w-32 h-32 bg-indigo-500/10 rounded-full blur-3xl"></div>
              
              <h3 className="font-bold text-gray-900 text-lg border-b border-slate-200 pb-3 flex items-center gap-2">
                <Sparkles className="w-5 h-5 text-indigo-400" />
                Live Matching Index
              </h3>

              {/* Match Card 1 */}
              <div className="p-4 rounded-2xl bg-slate-50 border border-slate-200 flex items-center justify-between gap-4">
                <div className="flex items-center gap-3">
                  <div className="w-10 h-10 rounded-xl bg-indigo-500/20 text-indigo-400 flex items-center justify-center">
                    <FileText className="w-5 h-5" />
                  </div>
                  <div>
                    <h4 className="font-semibold text-sm text-gray-900">Yassine Alami</h4>
                    <p className="text-xs text-slate-600">Java Developer</p>
                  </div>
                </div>
                <div className="text-right">
                  <span className="text-xs uppercase font-extrabold tracking-widest text-emerald-400">96%</span>
                  <div className="w-12 h-1.5 rounded-full bg-slate-200 mt-1 overflow-hidden">
                    <div className="h-full bg-emerald-400 rounded-full" style={{ width: '96%' }}></div>
                  </div>
                </div>
              </div>

              {/* Match Card 2 */}
              <div className="p-4 rounded-2xl bg-slate-50 border border-slate-200 flex items-center justify-between gap-4">
                <div className="flex items-center gap-3">
                  <div className="w-10 h-10 rounded-xl bg-purple-500/20 text-purple-400 flex items-center justify-center">
                    <FileText className="w-5 h-5" />
                  </div>
                  <div>
                    <h4 className="font-semibold text-sm text-gray-900">Fatima Zahra</h4>
                    <p className="text-xs text-slate-600">NLP Scientist</p>
                  </div>
                </div>
                <div className="text-right">
                  <span className="text-xs uppercase font-extrabold tracking-widest text-indigo-400 font-bold">88%</span>
                  <div className="w-12 h-1.5 rounded-full bg-slate-200 mt-1 overflow-hidden">
                    <div className="h-full bg-indigo-400 rounded-full" style={{ width: '88%' }}></div>
                  </div>
                </div>
              </div>

              <div className="text-center pt-2">
                <span className="text-xs text-slate-600">Real-time similarity metrics using Cosine Distance</span>
              </div>
            </div>
          </div>
        </div>
      </main>

      {/* Features Grid */}
      <section id="features" className="max-w-7xl mx-auto px-6 py-16 border-t border-slate-200 w-full">
        <h2 className="text-2xl md:text-3xl font-bold text-center text-gray-900 mb-12">
          Engineered for Modern Talent Acquisition
        </h2>
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6">
          
          <div className="glass-card p-6 rounded-2xl space-y-3">
            <div className="w-12 h-12 rounded-xl bg-indigo-500/10 text-indigo-400 flex items-center justify-center mb-4">
              <FileText className="w-6 h-6" />
            </div>
            <h3 className="font-bold text-gray-900 text-lg">Resume Parsing</h3>
            <p className="text-slate-400 text-sm leading-relaxed">
              Auto-extract structured skills and backgrounds from PDF/DOCX layouts using Gemini Flash.
            </p>
          </div>

          <div className="glass-card p-6 rounded-2xl space-y-3">
            <div className="w-12 h-12 rounded-xl bg-emerald-500/10 text-emerald-400 flex items-center justify-center mb-4">
              <Sparkles className="w-6 h-6" />
            </div>
            <h3 className="font-bold text-gray-900 text-lg">Dense Vector Search</h3>
            <p className="text-slate-400 text-sm leading-relaxed">
              Compute semantic matches via cosine similarity using 768-dimensional dense embeddings.
            </p>
          </div>

          <div className="glass-card p-6 rounded-2xl space-y-3">
            <div className="w-12 h-12 rounded-xl bg-purple-500/10 text-purple-400 flex items-center justify-center mb-4">
              <Shield className="w-6 h-6" />
            </div>
            <h3 className="font-bold text-gray-900 text-lg">Bias Mitigation</h3>
            <p className="text-slate-400 text-sm leading-relaxed">
              Matching relies purely on skills and qualifications, ignoring demographic markers to ensure equity.
            </p>
          </div>

          <div className="glass-card p-6 rounded-2xl space-y-3">
            <div className="w-12 h-12 rounded-xl bg-pink-500/10 text-pink-400 flex items-center justify-center mb-4">
              <CheckCircle className="w-6 h-6" />
            </div>
            <h3 className="font-bold text-gray-900 text-lg">Pipeline Tracking</h3>
            <p className="text-slate-400 text-sm leading-relaxed">
              Stateless security controls recruiter review pipelines from Received to Accepted/Rejected.
            </p>
          </div>

        </div>
      </section>
    </div>
  );
}
