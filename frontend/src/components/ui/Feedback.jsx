import Icon from './Icon';

export function Skeleton({ className = '' }) {
  return <div className={`skeleton rounded-xl2 ${className}`} />;
}

export function EmptyState({ icon = 'sparkle', titulo, children, acao }) {
  return (
    <div className="flex flex-col items-center justify-center gap-3 rounded-xl2 border border-dashed border-line bg-surface/60 px-6 py-14 text-center">
      <span className="grid h-12 w-12 place-items-center rounded-full bg-accent/10 text-accent">
        <Icon name={icon} />
      </span>
      <h3 className="font-display text-lg font-semibold text-ink">{titulo}</h3>
      {children && <p className="max-w-sm text-sm text-ink/55">{children}</p>}
      {acao}
    </div>
  );
}

export function ErroBox({ children, onRetry }) {
  return (
    <div className="rounded-xl2 border border-red-200 bg-red-50 px-5 py-4 text-sm text-red-700">
      {children}
      {onRetry && (
        <button onClick={onRetry} className="ml-2 font-semibold underline">
          tentar de novo
        </button>
      )}
    </div>
  );
}
