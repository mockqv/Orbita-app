const variantes = {
  primary: 'bg-accent text-white hover:brightness-110 shadow-soft',
  secondary: 'bg-ink/[.04] text-ink hover:bg-ink/[.07]',
  ghost: 'text-ink/70 hover:bg-ink/[.05]',
  outline: 'border border-line text-ink hover:bg-ink/[.03]',
  danger: 'bg-red-500 text-white hover:bg-red-600',
};
const tamanhos = { sm: 'h-9 px-3 text-sm', md: 'h-11 px-5 text-sm', lg: 'h-12 px-6 text-base' };

export default function Button({
  variant = 'primary',
  size = 'md',
  loading = false,
  className = '',
  children,
  ...props
}) {
  return (
    <button
      className={`inline-flex items-center justify-center gap-2 rounded-full font-medium
        transition disabled:opacity-50 disabled:pointer-events-none
        focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-accent/40
        ${variantes[variant]} ${tamanhos[size]} ${className}`}
      disabled={loading || props.disabled}
      {...props}
    >
      {loading && (
        <span className="h-4 w-4 animate-spin rounded-full border-2 border-current border-t-transparent" />
      )}
      {children}
    </button>
  );
}
