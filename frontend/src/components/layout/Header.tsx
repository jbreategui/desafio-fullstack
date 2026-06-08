import { Users } from 'lucide-react';

export function Header() {
  return (
    <header className="sticky top-0 z-30 border-b border-gray-200 bg-white/95 backdrop-blur">
      <div className="mx-auto flex h-16 max-w-6xl items-center gap-3 px-4 sm:px-6">
        <div className="flex h-9 w-9 items-center justify-center rounded-lg bg-gradient-to-br from-primary-500 to-primary-700 shadow-sm">
          <Users className="h-4.5 w-4.5 text-white" />
        </div>
        <div className="flex flex-col">
          <span className="text-base leading-tight font-semibold text-gray-900">
            Mantenedor de Usuarios
          </span>
          <span className="text-xs leading-tight text-gray-500">Administración</span>
        </div>
      </div>
    </header>
  );
}
