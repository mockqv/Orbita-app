export function Field({ label, erro, hint, children }) {
  return (
    <label className="block">
      {label && <span className="mb-1.5 block text-sm font-medium text-ink/80">{label}</span>}
      {children}
      {erro ? (
        <span className="mt-1 block text-xs text-red-600">{erro}</span>
      ) : hint ? (
        <span className="mt-1 block text-xs text-ink/45">{hint}</span>
      ) : null}
    </label>
  );
}

export function Input({ className = '', ...props }) {
  return (
    <input
      className={`h-11 w-full rounded-xl2 border border-line bg-surface px-4 text-sm text-ink
        placeholder:text-ink/35 transition
        focus:border-accent focus:outline-none focus:ring-4 focus:ring-accent/15 ${className}`}
      {...props}
    />
  );
}

export function Select({ className = '', children, ...props }) {
  return (
    <select
      className={`h-11 w-full rounded-xl2 border border-line bg-surface px-4 text-sm text-ink
        focus:border-accent focus:outline-none focus:ring-4 focus:ring-accent/15 ${className}`}
      {...props}
    >
      {children}
    </select>
  );
}
