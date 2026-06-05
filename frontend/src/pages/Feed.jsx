import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { Link } from 'react-router-dom';
import { Orbita } from '../api/orbita';
import { dataHora, iniciais } from '../lib/format';
import Card from '../components/ui/Card';
import Selo from '../components/ui/Selo';
import Button from '../components/ui/Button';
import Icon from '../components/ui/Icon';
import { Skeleton, EmptyState, ErroBox } from '../components/ui/Feedback';

const tipoSelo = {
  NOTICIA: { tom: 'neutro', label: 'Notícia' },
  MISSAO: { tom: 'accent', label: 'Missão' },
  PLANO: { tom: 'ok', label: 'Plano' },
};

function Avatar({ nome, size = 'h-7 w-7 text-[11px]', ring = false }) {
  return (
    <span
      className={`grid ${size} shrink-0 place-items-center rounded-full bg-accent/15 font-semibold text-accent
        ${ring ? 'ring-2 ring-surface' : ''}`}
      title={nome}
    >
      {iniciais(nome)}
    </span>
  );
}

/** Trilho "Amigos viajando" — mostra os envolvidos com reserva confirmada. */
function AmigosViajando() {
  const { data } = useQuery({ queryKey: ['amigosViajando'], queryFn: Orbita.perfil.amigosViajando });
  if (!data?.length) return null;
  return (
    <Card className="mb-5 flex items-center gap-3 p-4">
      <span className="grid h-9 w-9 shrink-0 place-items-center rounded-full bg-accent/10 text-accent">
        <Icon name="rocket" className="h-4 w-4" />
      </span>
      <div className="min-w-0 flex-1">
        <p className="text-sm font-medium">
          {data.length} {data.length === 1 ? 'amigo está' : 'amigos estão'} viajando agora
        </p>
        <p className="truncate text-xs text-ink/55">{data.map((a) => a.nome).join(', ')}</p>
      </div>
      <div className="flex -space-x-2">
        {data.slice(0, 4).map((a) => (
          <Avatar key={a.id} nome={a.nome} ring />
        ))}
      </div>
    </Card>
  );
}

function Envolvidos({ nomes }) {
  if (!nomes) return null;
  const lista = nomes.split(' · ').filter(Boolean);
  return (
    <div className="mt-3 flex items-center gap-2 rounded-xl2 bg-accent/[.06] px-3 py-2">
      <div className="flex -space-x-2">
        {lista.slice(0, 4).map((n) => (
          <Avatar key={n} nome={n} size="h-6 w-6 text-[10px]" ring />
        ))}
      </div>
      <span className="text-xs text-ink/70">
        <strong className="font-medium text-ink/80">{lista.join(' · ')}</strong> no plano
      </span>
    </div>
  );
}

function PostCard({ post }) {
  const qc = useQueryClient();
  const s = tipoSelo[post.tipo] || tipoSelo.NOTICIA;

  // Curtida com atualização otimista do cache do feed (reverte em erro).
  const like = useMutation({
    mutationFn: () => (post.curtiu ? Orbita.feed.descurtir(post.id) : Orbita.feed.curtir(post.id)),
    onMutate: async () => {
      await qc.cancelQueries({ queryKey: ['feed'] });
      const prev = qc.getQueryData(['feed']);
      qc.setQueryData(['feed'], (old) =>
        old?.map((p) =>
          p.id === post.id ? { ...p, curtiu: !p.curtiu, curtidas: p.curtidas + (p.curtiu ? -1 : 1) } : p,
        ),
      );
      return { prev };
    },
    onError: (_e, _v, ctx) => ctx?.prev && qc.setQueryData(['feed'], ctx.prev),
  });

  return (
    <Card className="overflow-hidden">
      {post.imagemUrl && (
        <Link to={`/post/${post.id}`} className="block">
          <img
            src={post.imagemUrl}
            alt=""
            loading="lazy"
            className="h-44 w-full object-cover"
          />
        </Link>
      )}
      <div className="p-5">
        <div className="flex items-center justify-between gap-3">
          <div className="flex items-center gap-2 text-sm text-ink/55">
            <Selo tom={s.tom}>{s.label}</Selo>
            <span>·</span>
            <span>{post.autorNome}</span>
            {post.verificada && <Icon name="check" className="h-4 w-4 text-accent" />}
          </div>
          <span className="text-xs text-ink/40">{dataHora(post.dataPub)}</span>
        </div>

        <Link to={`/post/${post.id}`} className="group mt-3 block">
          <h3 className="font-display text-lg font-semibold text-ink group-hover:text-accent">{post.titulo}</h3>
          {post.texto && <p className="mt-1.5 text-sm leading-relaxed text-ink/70">{post.texto}</p>}
        </Link>

        {post.tipo === 'PLANO' && <Envolvidos nomes={post.participantesNomes} />}

        <div className="mt-4 flex items-center gap-1">
          <button
            onClick={() => like.mutate()}
            aria-label={post.curtiu ? 'Remover curtida' : 'Curtir'}
            aria-pressed={!!post.curtiu}
            className={`flex items-center gap-1.5 rounded-full px-3 py-1.5 text-sm transition
              focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-accent/40
              ${post.curtiu ? 'text-accent' : 'text-ink/55 hover:bg-ink/[.05]'}`}
          >
            <Icon name="heart" className="h-4 w-4" />
            {post.curtidas}
          </button>
          <span className="flex items-center gap-1.5 rounded-full px-3 py-1.5 text-sm text-ink/55">
            <Icon name="comment" className="h-4 w-4" />
            {post.comentarios}
          </span>
          <Link to={`/post/${post.id}`} className="ml-auto">
            <Button variant="ghost" size="sm">
              {post.acaoPrimaria}
              <Icon name="arrow" className="h-4 w-4" />
            </Button>
          </Link>
        </div>
      </div>
    </Card>
  );
}

export default function Feed() {
  const { data, isLoading, isError, refetch } = useQuery({ queryKey: ['feed'], queryFn: Orbita.feed.lista });

  return (
    <section>
      <header className="mb-5">
        <h1 className="font-display text-2xl font-semibold">Feed</h1>
        <p className="text-sm text-ink/55">Notícias, missões e planos da comunidade.</p>
      </header>

      <AmigosViajando />

      {isLoading && (
        <div className="space-y-4">
          {[0, 1, 2].map((i) => (
            <Skeleton key={i} className="h-72 w-full" />
          ))}
        </div>
      )}

      {isError && <ErroBox onRetry={refetch}>Não foi possível carregar o feed.</ErroBox>}

      {data && data.length === 0 && (
        <EmptyState titulo="Tudo quieto por aqui" icon="feed">
          Quando houver novidades, elas aparecem neste espaço.
        </EmptyState>
      )}

      {data && data.length > 0 && (
        <div className="space-y-4">
          {data.map((p) => (
            <PostCard key={p.id} post={p} />
          ))}
        </div>
      )}
    </section>
  );
}
