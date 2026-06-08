import type { ButtonHTMLAttributes, ReactNode } from 'react';

type Tone = 'default' | 'danger';

interface IconButtonProps extends ButtonHTMLAttributes<HTMLButtonElement> {
  label: string;
  tone?: Tone;
  children: ReactNode;
}

const TONE_STYLES: Record<Tone, string> = {
  default: 'text-gray-400 hover:bg-primary-50 hover:text-primary-700 focus-visible:ring-primary-500',
  danger: 'text-gray-400 hover:bg-red-50 hover:text-red-600 focus-visible:ring-red-500',
};

export function IconButton({ label, tone = 'default', children, className = '', ...rest }: IconButtonProps) {
  return (
    <button
      type="button"
      title={label}
      aria-label={label}
      className={`inline-flex h-9 w-9 items-center justify-center rounded-lg transition-colors focus-visible:ring-2 focus-visible:ring-offset-1 focus-visible:outline-none ${TONE_STYLES[tone]} ${className}`}
      {...rest}
    >
      {children}
    </button>
  );
}
