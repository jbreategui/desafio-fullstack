import { ChevronLeft, ChevronRight } from 'lucide-react';
import type { PageResponse } from '../../types/user';

interface PaginationProps {
  data: PageResponse<unknown>;
  onPageChange: (page: number) => void;
}

export function Pagination({ data, onPageChange }: PaginationProps) {
  if (data.totalPages <= 1) return null;

  const from = data.page * data.size + 1;
  const to = Math.min((data.page + 1) * data.size, data.totalElements);

  const navButton =
    'inline-flex h-9 items-center gap-1 rounded-lg border border-gray-300 bg-white px-3 text-sm font-medium text-gray-700 shadow-sm transition-colors hover:bg-gray-50 disabled:cursor-not-allowed disabled:text-gray-300 disabled:hover:bg-white';

  return (
    <nav
      aria-label="Paginación"
      className="flex flex-col items-center justify-between gap-3 border-t border-gray-200 bg-gray-50/60 px-6 py-3.5 sm:flex-row"
    >
      <p className="text-sm text-gray-500">
        <span className="font-medium text-gray-900">{from}</span>-
        <span className="font-medium text-gray-900">{to}</span> de{' '}
        <span className="font-medium text-gray-900">{data.totalElements}</span> usuarios
      </p>
      <div className="flex items-center gap-3">
        <button
          type="button"
          className={navButton}
          disabled={data.first}
          onClick={() => onPageChange(data.page - 1)}
          aria-label="Página anterior"
        >
          <ChevronLeft className="h-4 w-4" />
          Anterior
        </button>
        <span className="text-sm text-gray-500">
          <span className="font-semibold text-gray-900">{data.page + 1}</span> / {data.totalPages}
        </span>
        <button
          type="button"
          className={navButton}
          disabled={data.last}
          onClick={() => onPageChange(data.page + 1)}
          aria-label="Página siguiente"
        >
          Siguiente
          <ChevronRight className="h-4 w-4" />
        </button>
      </div>
    </nav>
  );
}
