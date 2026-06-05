export default function Chip({ ativo = false, children, ...props }) {
  return (
    <button
      aria-pressed={ativo}
      className={`whitespace-nowrap rounded-full border px-4 py-1.5 text-sm font-medium transition
        focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-accent/40
        ${ativo ? 'border-accent bg-accent text-white' : 'border-line bg-surface text-ink/70 hover:border-ink/30'}`}
      {...props}
    >
      {children}
    </button>
  );
}
