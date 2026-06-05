import Icon from './Icon';

const tons = {
  accent: 'bg-accent/10 text-accent',
  neutro: 'bg-ink/[.05] text-ink/70',
  ok: 'bg-emerald-500/12 text-emerald-700',
  alerta: 'bg-amber-500/15 text-amber-700',
  perigo: 'bg-red-500/12 text-red-600',
};

// Selo/badge: sempre com texto (e ícone opcional) — nunca depende só de cor (a11y).
export default function Selo({ tom = 'neutro', icon, children, className = '' }) {
  return (
    <span
      className={`inline-flex items-center gap-1 rounded-full px-2.5 py-0.5 text-xs font-medium
        ${tons[tom]} ${className}`}
    >
      {icon && <Icon name={icon} className="w-3.5 h-3.5" />}
      {children}
    </span>
  );
}
