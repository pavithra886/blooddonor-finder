import type { ReactNode } from 'react';
import { Link } from 'react-router-dom';

interface AuthShellProps {
  title: string;
  subtitle: string;
  children: ReactNode;
  footer?: ReactNode;
}

export function AuthShell({ title, subtitle, children, footer }: AuthShellProps) {
  return (
    <div className="min-h-screen bg-[#FFF8F9] flex flex-col justify-center items-center px-4 py-8">
      <div className="w-full max-w-md space-y-6">
        <div className="text-center">
          <Link to="/login" className="inline-flex flex-col items-center gap-3">
            <img
              src="/app_logo.png"
              alt="Blood Donor Finder Logo"
              className="w-16 h-16 rounded-2xl object-contain shadow-xs"
            />
            <div>
              <p className="text-lg font-bold text-slate-900">Blood Donor Finder</p>
              <p className="text-xs font-semibold text-[#D32F2F]">Find. Connect. Save Lives.</p>
            </div>
          </Link>
        </div>

        <div className="rounded-3xl bg-white border border-slate-200 shadow-sm p-6 sm:p-8 space-y-5">
          <div>
            <h1 className="text-xl font-bold text-slate-900">{title}</h1>
            <p className="mt-1 text-sm text-slate-600">{subtitle}</p>
          </div>
          {children}
        </div>

        {footer && <div className="text-center text-sm text-slate-600">{footer}</div>}
      </div>
    </div>
  );
}
