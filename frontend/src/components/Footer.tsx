import React from 'react';

export default function Footer() {
  return (
    <footer className="w-full border-t border-gray-200 bg-white py-8 px-6 mt-12 text-gray-500 text-xs z-10">
      <div className="max-w-7xl mx-auto flex flex-col md:flex-row justify-between items-center gap-4">
        <div className="text-center md:text-left space-y-1">
          <p className="font-semibold text-gray-700">© 2026 HireVibe Intelligent Recruitment Portal</p>
          <p>Graduation Project (PFE) - École High-Tech, Rabat (2025/2026)</p>
        </div>
        <div className="max-w-xl text-center md:text-right leading-relaxed font-light">
          <p>
            <strong>Regulatory Compliance Notice:</strong> This platform is designed to align with the Moroccan <strong>Loi n° 09-08</strong> related to the protection of individuals with regard to the processing of personal data (supervised by the CNDP) and the <strong>GDPR</strong>. Candidate uploads, text extraction, and vector matching are processed securely. Our AI models explicitly exclude demographic identifiers to ensure ethical, fair, and objective talent matching.
          </p>
        </div>
      </div>
    </footer>
  );
}
