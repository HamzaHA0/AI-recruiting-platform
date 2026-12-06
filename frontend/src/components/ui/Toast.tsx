import React, { createContext, useContext, useState, useCallback, useEffect, type ReactNode } from 'react';

type ToastType = 'success' | 'error' | 'warning';

interface Toast {
  id: number;
  message: string;
  type: ToastType;
}

type AddToastFn = (message: string, type?: ToastType, duration?: number) => number;

const ToastContext = createContext<AddToastFn | null>(null);

let toastId = 0;

export function ToastProvider({ children }: { children: ReactNode }) {
  const [toasts, setToasts] = useState<Toast[]>([]);

  const addToast: AddToastFn = useCallback((message, type = 'success', duration = 3500) => {
    const id = ++toastId;
    setToasts(prev => [...prev, { id, message, type }]);
    if (duration > 0) {
      setTimeout(() => setToasts(prev => prev.filter(t => t.id !== id)), duration);
    }
    return id;
  }, []);

  const removeToast = useCallback((id: number) => {
    setToasts(prev => prev.filter(t => t.id !== id));
  }, []);

  return (
    <ToastContext.Provider value={addToast}>
      {children}
      <div className="fixed top-20 right-4 z-50 flex flex-col gap-2" style={{ maxWidth: 380 }}>
        {toasts.map(t => (
          <div key={t.id}
               className="px-5 py-3 rounded-xl text-sm font-medium shadow-xl animate-fadeIn flex items-center gap-2 cursor-pointer"
               style={{
                 background: t.type === 'error' ? 'rgba(244,63,94,0.15)' : t.type === 'warning' ? 'rgba(245,158,11,0.15)' : 'rgba(16,185,129,0.15)',
                 border: `1px solid ${t.type === 'error' ? 'rgba(244,63,94,0.3)' : t.type === 'warning' ? 'rgba(245,158,11,0.3)' : 'rgba(16,185,129,0.3)'}`,
                 color: t.type === 'error' ? '#FB7185' : t.type === 'warning' ? '#FBBF24' : '#34D399',
               }}
               onClick={() => removeToast(t.id)}>
            {t.message}
          </div>
        ))}
      </div>
    </ToastContext.Provider>
  );
}

export function useToast(): AddToastFn {
  const ctx = useContext(ToastContext);
  if (!ctx) throw new Error('useToast must be used within ToastProvider');
  return ctx;
}
