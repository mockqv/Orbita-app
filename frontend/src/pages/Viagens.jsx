import { useQuery } from '@tanstack/react-query';
import { useState } from 'react';
import { Link } from 'react-router-dom';
import { Orbita } from '../api/orbita';
import { moeda, data } from '../lib/format';
import Card from '../components/ui/Card';
import Chip from '../components/ui/Chip';
import Selo from '../components/ui/Selo';
import Icon from '../components/ui/Icon';
import { Skeleton, EmptyState, ErroBox } from '../components/ui/Feedback';

function ViagemCard({ v }) {
  return (
    <Link to={`/viagens/${v.id}`}>
      <Card hover className="overflow-hidden">
        <div className="relative h-32 bg-gradient-to-br from-ink to-accent/70">
          <div className="absolute inset-0 flex items-end p-4">
            <div>
              <p className="font-display text-xl font-semibold text-white">{v.corpo?.nome}</p>
              <p className="text-xs text-white/70">{v.corpo?.classificacao}</p>
            </div>
          </div>
          <div className="absolute right-3 top-3">
            <Selo tom={v.temVaga ? 'ok' : 'perigo'}>
              {v.temVaga ? `${v.vagasDisponiveis} vagas` : 'Esgotada'}
            </Selo>
          </div>
        </div>
        <div className="p-4">
          <div className="flex items-center gap-2 text-xs text-ink/55">
            <Selo tom="neutro">{v.categoria?.nome}</Selo>
            <span>· {v.companhia?.nome}</span>
          </div>
          <div className="mt-3 flex items-end justify-between">
            <div>
              <p className="text-xs text-ink/45">a partir de</p>
              <p className="font-display text-lg font-semibold">{moeda(v.preco)}</p>
            </div>
            <div className="text-right text-xs text-ink/55">
              <p>Partida {data(v.dataPartida)}</p>
              <p>{v.duracaoDias} dias</p>
            </div>
          </div>
        </div>
      </Card>
    </Link>
  );
}

export default function Viagens() {
  const [cat, setCat] = useState(null);
  const categorias = useQuery({ queryKey: ['categorias'], queryFn: Orbita.catalogo.categorias });
  const viagens = useQuery({ queryKey: ['viagens', cat], queryFn: () => Orbita.catalogo.viagens(cat) });

  return (
    <section>
      <header className="mb-4">
        <h1 className="font-display text-2xl font-semibold">Viagens</h1>
        <p className="text-sm text-ink/55">Escolha seu destino além da órbita.</p>
      </header>

      {/* Filtros por categoria */}
      <div className="mb-5 flex gap-2 overflow-x-auto pb-1">
        <Chip ativo={cat === null} onClick={() => setCat(null)}>
          Todas
        </Chip>
        {categorias.data?.map((c) => (
          <Chip key={c.id} ativo={cat === c.id} onClick={() => setCat(c.id)}>
            {c.nome}
          </Chip>
        ))}
      </div>

      {viagens.isLoading && (
        <div className="grid gap-4 sm:grid-cols-2">
          {[0, 1, 2, 3].map((i) => (
            <Skeleton key={i} className="h-64 w-full" />
          ))}
        </div>
      )}
      {viagens.isError && <ErroBox onRetry={viagens.refetch}>Não foi possível carregar as viagens.</ErroBox>}
      {viagens.data?.length === 0 && (
        <EmptyState titulo="Nenhuma viagem nesta categoria" icon="rocket">
          Experimente outro filtro acima.
        </EmptyState>
      )}
      {viagens.data?.length > 0 && (
        <div className="grid gap-4 sm:grid-cols-2">
          {viagens.data.map((v) => (
            <ViagemCard key={v.id} v={v} />
          ))}
        </div>
      )}
    </section>
  );
}
