import { Droplets, MapPin, ShieldCheck } from 'lucide-react';
import { API_BASE_URL } from '../api/client';

export function HomePlaceholder() {
  return (
    <div className="min-h-screen bg-[var(--color-surface-pink)] flex items-center justify-center p-6">
      <div className="w-full max-w-lg rounded-3xl bg-white border border-[var(--color-border-light)] shadow-sm p-8 text-center">
        <img
          src="/app_logo.png"
          alt="Blood Donor Finder Logo"
          className="w-24 h-24 mx-auto rounded-2xl object-contain"
        />
        <h1 className="mt-5 text-2xl font-bold text-[var(--color-neutral-dark)]">
          Blood Donor Finder
        </h1>
        <p className="mt-1 text-sm font-semibold text-[var(--color-blood-red)]">
          Find. Connect. Save Lives.
        </p>
        <p className="mt-4 text-sm text-[var(--color-neutral-medium)]">
          Web application initialized with React, Vite, TypeScript, Tailwind CSS, React Router, Axios, Lucide React, and MapLibre GL.
        </p>

        <div className="mt-6 grid grid-cols-3 gap-3 text-xs font-medium">
          <div className="rounded-xl bg-[var(--color-blood-red-light)] text-[var(--color-blood-red)] p-3 flex flex-col items-center gap-1">
            <Droplets className="w-4 h-4" />
            <span>Blood Network</span>
          </div>
          <div className="rounded-xl bg-[var(--color-search-blue-light)] text-[var(--color-search-blue)] p-3 flex flex-col items-center gap-1">
            <MapPin className="w-4 h-4" />
            <span>MapLibre Ready</span>
          </div>
          <div className="rounded-xl bg-slate-50 text-[var(--color-neutral-dark)] border border-[var(--color-border-light)] p-3 flex flex-col items-center gap-1">
            <ShieldCheck className="w-4 h-4 text-emerald-600" />
            <span>PHP API Linked</span>
          </div>
        </div>

        <div className="mt-6 rounded-xl bg-slate-50 border border-[var(--color-border-light)] px-4 py-2.5 text-xs text-[var(--color-neutral-medium)] break-all">
          API Base URL: <span className="font-mono text-[var(--color-neutral-dark)]">{API_BASE_URL}</span>
        </div>
      </div>
    </div>
  );
}
