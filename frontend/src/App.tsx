import React from 'react';
import { BrowserRouter as Router, Routes, Route, Navigate } from 'react-router-dom';
import { ToastProvider } from './components/ui/Toast';
import Navbar from './components/Navbar';
import Footer from './components/Footer';
import HomePage from './features/home/HomePage';
import JobsPage from './features/jobs/JobsPage';
import AuthPage from './features/auth/AuthPage';
import CandidateDashboard from './features/candidate/CandidateDashboard';
import RecruiterDashboard from './features/recruiter/RecruiterDashboard';
import AdminDashboard from './features/admin/AdminDashboard';
import './App.css';

// Route guard — redirect if not authenticated or wrong role
const ProtectedRoute = ({ children, allowedRole }: { children: React.ReactNode; allowedRole?: string }) => {
  const token = localStorage.getItem('token');
  const role  = localStorage.getItem('role');
  if (!token) return <Navigate to="/auth" replace />;
  if (allowedRole && role !== allowedRole) return <Navigate to="/" replace />;
  return children;
};

function App() {
  return (
    <ToastProvider>
    <Router>
      <div className="min-h-screen flex flex-col" style={{ background: 'var(--bg-primary)', color: 'var(--text-primary)' }}>
        <Navbar />
        <main className="flex-grow">
          <Routes>
            {/* Public */}
            <Route path="/"         element={<HomePage />} />
            <Route path="/jobs"     element={<JobsPage />} />
            <Route path="/jobs/:id" element={<JobsPage />} />
            <Route path="/auth"     element={<AuthPage />} />

            {/* Candidate Dashboard */}
            <Route
              path="/dashboard/candidate"
              element={
                <ProtectedRoute allowedRole="CANDIDATE">
                  <CandidateDashboard />
                </ProtectedRoute>
              }
            />

            {/* Recruiter Dashboard */}
            <Route
              path="/dashboard/recruiter"
              element={
                <ProtectedRoute allowedRole="RECRUITER">
                  <RecruiterDashboard />
                </ProtectedRoute>
              }
            />

            {/* Admin Dashboard */}
            <Route
              path="/dashboard/admin"
              element={
                <ProtectedRoute allowedRole="ADMINISTRATOR">
                  <AdminDashboard />
                </ProtectedRoute>
              }
            />

            {/* Catch-all */}
            <Route path="*" element={<Navigate to="/" replace />} />
          </Routes>
        </main>

        <Footer />
      </div>
    </Router>
    </ToastProvider>
  );
}

export default App;
