export function Spinner({ label = 'Cargando…' }: { label?: string }) {
  return (
    <div className="flex flex-col items-center justify-center gap-3 py-16" role="status">
      <span
        aria-hidden
        className="h-10 w-10 animate-spin rounded-full border-4 border-primary-200 border-t-primary-600"
      />
      <p className="text-sm text-gray-500">{label}</p>
    </div>
  );
}
