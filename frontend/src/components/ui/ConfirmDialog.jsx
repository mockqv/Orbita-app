import { useEffect } from 'react';
import Button from './Button';

/** Diálogo de confirmação acessível (overlay, Esc para fechar, foco no conteúdo). */
export default function ConfirmDialog({
  aberto,
  titulo,
  children,
  confirmarLabel = 'Confirmar',
  cancelarLabel = 'Cancelar',
  tom = 'danger',
  loading = false,
  onConfirmar,
  onCancelar,
}) {
  useEffect(() => {
    if (!aberto) return;
    const onKey = (e) => e.key === 'Escape' && onCancelar?.();
    window.addEventListener('keydown', onKey);
    return () => window.removeEventListener('keydown', onKey);
  }, [aberto, onCancelar]);

  if (!aberto) return null;

  return (
    <div className="fixed inset-0 z-50 grid place-items-center p-4" role="dialog" aria-modal="true" aria-label={titulo}>
      <div className="absolute inset-0 bg-ink/40 backdrop-blur-sm" onClick={onCancelar} />
      <div className="relative w-full max-w-sm animate-fade-up rounded-xl2 border border-line bg-surface p-6 shadow-lift">
        <h3 className="font-display text-lg font-semibold">{titulo}</h3>
        {children && <div className="mt-2 text-sm text-ink/65">{children}</div>}
        <div className="mt-6 flex justify-end gap-2">
          <Button variant="ghost" onClick={onCancelar}>
            {cancelarLabel}
          </Button>
          <Button variant={tom} loading={loading} onClick={onConfirmar}>
            {confirmarLabel}
          </Button>
        </div>
      </div>
    </div>
  );
}
