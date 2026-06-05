import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { Orbita } from '../api/orbita';
import { msgErro } from '../api/client';
import { dataHora } from '../lib/format';
import { useToast } from '../components/ui/Toast';
import Card from '../components/ui/Card';
import Selo from '../components/ui/Selo';
import Button from '../components/ui/Button';
import Icon from '../components/ui/Icon';
import ConfirmDialog from '../components/ui/ConfirmDialog';
import { Skeleton, ErroBox } from '../components/ui/Feedback';

const tipoSelo = {
  NOTICIA: { tom: 'neutro', label: 'Notícia' },
  MISSAO: { tom: 'accent', label: 'Missão' },
  PLANO: { tom: 'ok', label: 'Plano' },
};

function AcaoPrimaria({ post }) {
  const toast = useToast();
  const qc = useQueryClient();
  const [confirmar, setConfirmar] = useState(false);

  const atualizar = () => {
    qc.invalidateQueries({ queryKey: ['post', String(post.id)] });
    qc.invalidateQueries({ queryKey: ['feed'] });
  };

  const entrar = useMutation({
    mutationFn: () => Orbita.feed.entrar(post.id),
    onSuccess: () => {
      toast('Você entrou no plano! 🎉');
      atualizar();
    },
    onError: (e) => toast(msgErro(e), 'erro'),
  });

  const sair = useMutation({
    mutationFn: () => Orbita.feed.sair(post.id),
    onSuccess: () => {
      toast('Você saiu do plano.');
      setConfirmar(false);
      atualizar();
    },
    onError: (e) => toast(msgErro(e), 'erro'),
  });

  const bilhete = useMutation({
    mutationFn: () => Orbita.feed.bilhete(post.id),
    onSuccess: (res) => toast(res?.mensagem || 'Bilhete enviado!'),
    onError: (e) => toast(msgErro(e), 'erro'),
  });

  if (post.tipo === 'NOTICIA') {
    return post.url ? (
      <a href={post.url} target="_blank" rel="noreferrer">
        <Button variant="outline">
          {post.acaoPrimaria} <Icon name="arrow" className="h-4 w-4" />
        </Button>
      </a>
    ) : null;
  }

  if (post.tipo === 'MISSAO') {
    return (
      <Button loading={bilhete.isPending} onClick={() => bilhete.mutate()}>
        {post.acaoPrimaria}
      </Button>
    );
  }

  // PLANO
  if (post.participando) {
    return (
      <div className="flex items-center gap-2">
        <span className="flex items-center gap-1.5 rounded-full bg-emerald-500/12 px-3 py-1.5 text-sm font-medium text-emerald-700">
          <Icon name="check" className="h-4 w-4" /> Você está no plano
        </span>
        <Button variant="outline" onClick={() => setConfirmar(true)}>
          Sair
        </Button>
        <ConfirmDialog
          aberto={confirmar}
          titulo="Sair do plano?"
          confirmarLabel="Sair"
          tom="danger"
          loading={sair.isPending}
          onConfirmar={() => sair.mutate()}
          onCancelar={() => setConfirmar(false)}
        >
          Você deixará de participar de <strong>“{post.titulo}”</strong>. Pode entrar de novo quando quiser.
        </ConfirmDialog>
      </div>
    );
  }

  return (
    <Button loading={entrar.isPending} onClick={() => entrar.mutate()}>
      {post.acaoPrimaria}
    </Button>
  );
}

export default function PostDetalhe() {
  const { id } = useParams();
  const navigate = useNavigate();
  const qc = useQueryClient();
  const toast = useToast();
  const [texto, setTexto] = useState('');

  const post = useQuery({ queryKey: ['post', id], queryFn: () => Orbita.feed.detalhe(id) });
  const comentarios = useQuery({ queryKey: ['comentarios', id], queryFn: () => Orbita.feed.comentarios(id) });

  const comentar = useMutation({
    mutationFn: () => Orbita.feed.comentar(Number(id), texto.trim()),
    onSuccess: () => {
      setTexto('');
      qc.invalidateQueries({ queryKey: ['comentarios', id] });
      qc.invalidateQueries({ queryKey: ['post', id] });
      qc.invalidateQueries({ queryKey: ['feed'] });
      toast('Comentário publicado.');
    },
    onError: (e) => toast(msgErro(e), 'erro'),
  });

  if (post.isLoading) return <Skeleton className="h-64 w-full" />;
  if (post.isError) return <ErroBox onRetry={post.refetch}>Post não encontrado.</ErroBox>;

  const p = post.data;
  const s = tipoSelo[p.tipo] || tipoSelo.NOTICIA;

  return (
    <section className="space-y-5">
      <button onClick={() => navigate(-1)} className="flex items-center gap-1 text-sm text-ink/55 hover:text-ink">
        <Icon name="arrow" className="h-4 w-4 rotate-180" /> Voltar
      </button>

      {p.imagemUrl && (
        <img src={p.imagemUrl} alt="" className="h-56 w-full rounded-xl2 object-cover" />
      )}

      <Card className="p-6">
        <div className="flex items-center justify-between text-sm text-ink/55">
          <span className="flex items-center gap-2">
            <Selo tom={s.tom}>{s.label}</Selo> · {p.autorNome}
          </span>
          <span className="text-xs text-ink/40">{dataHora(p.dataPub)}</span>
        </div>
        <h1 className="mt-3 font-display text-2xl font-semibold">{p.titulo}</h1>
        {p.texto && <p className="mt-2 leading-relaxed text-ink/75">{p.texto}</p>}
        {p.fonte && <p className="mt-3 text-xs text-ink/45">Fonte: {p.fonte}</p>}
        {p.tipo === 'PLANO' && p.participantesNomes && (
          <div className="mt-4 flex flex-wrap items-center gap-2">
            {p.participantesNomes.split(' · ').filter(Boolean).map((n) => (
              <span key={n} className="flex items-center gap-1.5 rounded-full bg-accent/[.08] py-1 pl-1 pr-3 text-sm">
                <span className="grid h-6 w-6 place-items-center rounded-full bg-accent/20 text-[10px] font-semibold text-accent">
                  {n.split(' ').filter(Boolean).slice(0, 2).map((x) => x[0]).join('')}
                </span>
                {n}
              </span>
            ))}
          </div>
        )}
        <div className="mt-5 flex items-center gap-4">
          <span className="flex items-center gap-1.5 text-sm text-ink/55">
            <Icon name="heart" className="h-4 w-4" /> {p.curtidas}
          </span>
          <span className="flex items-center gap-1.5 text-sm text-ink/55">
            <Icon name="comment" className="h-4 w-4" /> {p.comentarios}
          </span>
          <div className="ml-auto">
            <AcaoPrimaria post={p} />
          </div>
        </div>
      </Card>

      {/* Comentários */}
      <div>
        <h2 className="mb-3 font-display text-lg font-semibold">Comentários</h2>
        <Card className="mb-4 p-4">
          <textarea
            value={texto}
            onChange={(e) => setTexto(e.target.value)}
            placeholder="Escreva um comentário…"
            rows={2}
            className="w-full resize-none rounded-xl2 border border-line bg-surface px-4 py-2.5 text-sm
              focus:border-accent focus:outline-none focus:ring-4 focus:ring-accent/15"
          />
          <div className="mt-2 flex justify-end">
            <Button
              size="sm"
              loading={comentar.isPending}
              disabled={!texto.trim()}
              onClick={() => comentar.mutate()}
            >
              Comentar
            </Button>
          </div>
        </Card>

        {comentarios.data?.length ? (
          <ul className="space-y-3">
            {comentarios.data.map((c) => (
              <Card as="li" key={c.id} className="p-4">
                <div className="flex items-center justify-between text-sm">
                  <span className="font-medium">{c.autorNome || `Viajante #${c.idUsuario}`}</span>
                  <span className="text-xs text-ink/40">{dataHora(c.data)}</span>
                </div>
                <p className="mt-1 text-sm text-ink/75">{c.texto}</p>
              </Card>
            ))}
          </ul>
        ) : (
          <p className="text-sm text-ink/45">Seja o primeiro a comentar.</p>
        )}
      </div>
    </section>
  );
}
