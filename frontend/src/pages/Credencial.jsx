import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { useState } from 'react';
import { Link } from 'react-router-dom';
import { Orbita } from '../api/orbita';
import { msgErro } from '../api/client';
import { data } from '../lib/format';
import { useAuth } from '../auth/AuthContext';
import Card from '../components/ui/Card';
import Selo from '../components/ui/Selo';
import Button from '../components/ui/Button';
import Icon from '../components/ui/Icon';
import { Field, Input } from '../components/ui/Field';
import { Skeleton } from '../components/ui/Feedback';

const situacaoTom = { ATIVA: 'ok', PENDENTE: 'alerta', SUSPENSA: 'perigo', VENCIDA: 'perigo' };

function Protegido({ label }) {
  return (
    <div className="flex items-center justify-between rounded-xl2 bg-surface-2 px-4 py-3">
      <span className="text-sm text-ink/60">{label}</span>
      <span className="flex items-center gap-1.5 text-sm font-medium text-ink/40">
        <Icon name="lock" className="h-4 w-4" /> •••• protegido
      </span>
    </div>
  );
}

function Carteira({ c }) {
  const { usuario } = useAuth();
  return (
    <Card className="overflow-hidden">
      <div className="bg-gradient-to-br from-ink to-accent/80 p-6 text-white">
        <div className="flex items-start justify-between">
          <div>
            <p className="text-xs uppercase tracking-wide text-white/60">Credencial espacial</p>
            <p className="mt-1 font-display text-xl font-semibold">{usuario?.nome}</p>
          </div>
          <Selo tom={situacaoTom[c.situacao] || 'neutro'}>{c.situacao}</Selo>
        </div>
        <p className="mt-6 font-mono text-lg tracking-widest">{c.codigo}</p>
        <div className="mt-4 flex items-center justify-between text-xs text-white/70">
          <span>Validade {data(c.validade)}</span>
          <span>{c.profissional ? 'Profissional' : 'Convencional'}</span>
        </div>
      </div>
      <div className="space-y-4 p-5">
        <div>
          <p className="mb-2 text-sm font-medium text-ink/80">Categorias autorizadas</p>
          <div className="flex flex-wrap gap-2">
            {c.categorias?.length ? (
              c.categorias.map((nome) => <Selo key={nome}>{nome}</Selo>)
            ) : (
              <span className="text-sm text-ink/45">Nenhuma</span>
            )}
          </div>
        </div>
        <div className="space-y-2">
          <p className="text-sm font-medium text-ink/80">Dados sensíveis (criptografados)</p>
          {c.documentoProtegido && <Protegido label="Documento de identidade" />}
          {c.aptidaoProtegida && <Protegido label="Aptidão médica" />}
          {c.contatoProtegido && <Protegido label="Contato de emergência" />}
        </div>
      </div>
    </Card>
  );
}

function FormEmitir({ onPronto }) {
  const categorias = useQuery({ queryKey: ['categorias'], queryFn: Orbita.catalogo.categorias });
  const [form, setForm] = useState({ documento: '', aptidaoMedica: '', contatoEmergencia: '', profissional: false });
  const [cats, setCats] = useState([]);
  const set = (k) => (e) => setForm({ ...form, [k]: e.target.value });
  const toggleCat = (id) => setCats((l) => (l.includes(id) ? l.filter((x) => x !== id) : [...l, id]));

  const emitir = useMutation({
    mutationFn: () => Orbita.credencial.emitir({ ...form, categorias: cats }),
    onSuccess: onPronto,
  });

  return (
    <Card className="p-6">
      <h2 className="font-display text-lg font-semibold">Emitir sua credencial</h2>
      <p className="mt-1 text-sm text-ink/55">
        Os dados sensíveis são criptografados (AES-GCM) antes de sair do seu dispositivo de origem.
        Nunca são exibidos em texto puro.
      </p>
      <div className="mt-5 space-y-4">
        <Field label="Documento de identidade">
          <Input value={form.documento} onChange={set('documento')} placeholder="RG / passaporte" />
        </Field>
        <Field label="Aptidão médica">
          <Input value={form.aptidaoMedica} onChange={set('aptidaoMedica')} placeholder="Laudo / código do exame" />
        </Field>
        <Field label="Contato de emergência">
          <Input value={form.contatoEmergencia} onChange={set('contatoEmergencia')} placeholder="Nome e telefone" />
        </Field>
        <Field label="Categorias autorizadas">
          <div className="flex flex-wrap gap-2">
            {categorias.data?.map((c) => (
              <button
                type="button"
                key={c.id}
                onClick={() => toggleCat(c.id)}
                className={`rounded-full border px-3 py-1.5 text-sm transition ${
                  cats.includes(c.id) ? 'border-accent bg-accent/10 text-accent' : 'border-line text-ink/60'
                }`}
              >
                {c.nome}
                {c.exigeProfissional ? ' ★' : ''}
              </button>
            ))}
          </div>
        </Field>
        <label className="flex items-center gap-2 text-sm text-ink/70">
          <input
            type="checkbox"
            checked={form.profissional}
            onChange={(e) => setForm({ ...form, profissional: e.target.checked })}
            className="h-4 w-4 accent-accent"
          />
          Sou profissional (categorias com ★ exigem isto)
        </label>
        {emitir.isError && <p className="text-sm text-red-600">{msgErro(emitir.error)}</p>}
        <Button loading={emitir.isPending} onClick={() => emitir.mutate()} className="w-full">
          Emitir credencial
        </Button>
      </div>
    </Card>
  );
}

export default function Credencial() {
  const qc = useQueryClient();
  const { data: cred, isLoading } = useQuery({
    queryKey: ['credencial'],
    queryFn: async () => {
      try {
        return await Orbita.credencial.minha();
      } catch (e) {
        if (e?.response?.status === 404) return null;
        throw e;
      }
    },
  });

  const recarregar = () => qc.invalidateQueries({ queryKey: ['credencial'] });

  return (
    <section>
      <header className="mb-5 flex items-end justify-between gap-3">
        <div>
          <h1 className="font-display text-2xl font-semibold">Credencial</h1>
          <p className="text-sm text-ink/55">Sua carteira espacial — chave para reservar viagens.</p>
        </div>
        <Link to="/credencial/sobre" className="shrink-0 text-sm font-medium text-accent hover:underline">
          Sobre a carteira
        </Link>
      </header>
      {isLoading ? <Skeleton className="h-72 w-full" /> : cred ? <Carteira c={cred} /> : <FormEmitir onPronto={recarregar} />}
    </section>
  );
}
