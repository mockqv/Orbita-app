const brl = new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL', maximumFractionDigits: 0 });
const dataFmt = new Intl.DateTimeFormat('pt-BR', { day: '2-digit', month: 'short', year: 'numeric' });
const dataHoraFmt = new Intl.DateTimeFormat('pt-BR', { day: '2-digit', month: 'short', hour: '2-digit', minute: '2-digit' });

export const moeda = (v) => (v == null ? '—' : brl.format(v));
export const data = (iso) => (iso ? dataFmt.format(new Date(iso)) : '—');
export const dataHora = (iso) => (iso ? dataHoraFmt.format(new Date(iso)) : '—');
export const iniciais = (nome = '') =>
  nome.split(' ').filter(Boolean).slice(0, 2).map((p) => p[0]?.toUpperCase()).join('');
