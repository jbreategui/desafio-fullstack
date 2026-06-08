import type { ReactNode } from 'react';
import { UserX } from 'lucide-react';

interface EmptyStateProps {
  title: string;
  description?: string;
  action?: ReactNode;
}

export function EmptyState({ title, description, action }: EmptyStateProps) {
  return (
    <div className="animate-fade-up flex flex-col items-center justify-center gap-1.5 px-6 py-20 text-center">
      <div className="mb-2 flex h-12 w-12 items-center justify-center rounded-full bg-gray-100 ring-8 ring-gray-50">
        <UserX className="h-5 w-5 text-gray-400" />
      </div>
      <h3 className="text-sm font-semibold text-gray-900">{title}</h3>
      {description && <p className="max-w-sm text-sm text-gray-500">{description}</p>}
      {action && <div className="mt-4">{action}</div>}
    </div>
  );
}
