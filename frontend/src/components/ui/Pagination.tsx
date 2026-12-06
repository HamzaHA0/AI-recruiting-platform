import React from 'react';
import { ChevronLeft, ChevronRight } from 'lucide-react';

interface PaginationProps {
  currentPage: number;
  totalPages: number;
  startIndex: number;
  endIndex: number;
  totalItems: number;
  itemsLabel: string; // e.g. "users", "jobs", "applications"
  onPageChange: (page: number) => void;
  loading?: boolean;
}

export default function Pagination({
  currentPage,
  totalPages,
  startIndex,
  endIndex,
  totalItems,
  itemsLabel,
  onPageChange,
  loading = false,
}: PaginationProps) {
  if (totalItems === 0) return null;

  return (
    <div className="flex flex-col sm:flex-row items-center justify-between gap-4 pt-4 border-t border-slate-200 text-xs">
      {/* Counters */}
      <div className="text-slate-500 font-medium">
        Showing <span className="font-bold text-gray-900">{startIndex + 1}</span> to{' '}
        <span className="font-bold text-gray-900">{endIndex}</span> of{' '}
        <span className="font-bold text-gray-900">{totalItems}</span> {itemsLabel}
      </div>
      
      {/* Buttons */}
      <div className="flex items-center gap-1.5 font-sans">
        <button
          onClick={() => onPageChange(Math.max(1, currentPage - 1))}
          disabled={currentPage === 1 || loading}
          className="p-2 bg-slate-100 hover:bg-slate-200 text-slate-600 hover:text-slate-900 rounded-lg border border-slate-200 disabled:opacity-40 disabled:hover:bg-slate-100 disabled:hover:text-slate-600 transition cursor-pointer"
        >
          <ChevronLeft className="w-3.5 h-3.5" />
        </button>

        {/* Page Buttons with Ellipses */}
        {Array.from({ length: totalPages }, (_, i) => i + 1).map((page) => {
          if (
            totalPages > 5 &&
            page !== 1 &&
            page !== totalPages &&
            Math.abs(page - currentPage) > 1
          ) {
            if (page === 2 && currentPage > 3) {
              return (
                <span key={page} className="px-2 text-slate-400 font-bold">
                  ...
                </span>
              );
            }
            if (page === totalPages - 1 && currentPage < totalPages - 2) {
              return (
                <span key={page} className="px-2 text-slate-400 font-bold">
                  ...
                </span>
              );
            }
            return null;
          }

          return (
            <button
              key={page}
              onClick={() => onPageChange(page)}
              className={`px-3 py-1.5 rounded-lg border font-bold text-xs transition cursor-pointer ${
                currentPage === page
                  ? 'bg-indigo-500 text-white border-indigo-500 shadow-sm shadow-indigo-500/20'
                  : 'bg-slate-100 hover:bg-slate-200 text-slate-600 hover:text-slate-900 border-slate-200'
              }`}
            >
              {page}
            </button>
          );
        })}

        <button
          onClick={() => onPageChange(Math.min(totalPages, currentPage + 1))}
          disabled={currentPage === totalPages || loading}
          className="p-2 bg-slate-100 hover:bg-slate-200 text-slate-600 hover:text-slate-900 rounded-lg border border-slate-200 disabled:opacity-40 disabled:hover:bg-slate-100 disabled:hover:text-slate-600 transition cursor-pointer"
        >
          <ChevronRight className="w-3.5 h-3.5" />
        </button>
      </div>
    </div>
  );
}
