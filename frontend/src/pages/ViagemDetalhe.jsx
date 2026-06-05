import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { useState } from 'react';
import { useParams, useNavigate, Link } from 'react-router-dom';
import { Orbita } from '../api/orbita';
import { msgErro } from '../api/client';
import { moeda, data } from '../lib/format';
import Card from '../components/ui/Card';
import Selo from '../components/ui/Selo';
import Button from '../components/ui/Button';
import Icon from '../components/ui/Icon';
import { Skeleton, ErroBox } from '../components/ui/Feedback';

function Ficha({ corpo }) {
  if (!corpo) return null;
  const itens = [
    ['Classificação', corpo.classificacao],
    ['Gravidade', `${corpo.gravidadeRelativa.toFixed(2)} g`],
    ['Distância', `${corpo.distanciaKm.toLocaleString('pt-BR')} km`],
    ['Temp. média', `${corpo.tempMediaC} °C`],
    ['Duração do dia', `${corpo.duracaoDiaH} h`],
  ];
  return (
    <Card className="p-5">
      <h3 className="font-display text-base font-semibold">Sobre {corpo.nome}</h3>
      {corpo.descricao && <p className="mt-1 text-sm text-ink/65">{corpo.descricao}</p>}
      <dl className="mt-4 grid grid-cols-2 gap-3 sm:grid-cols-3">
        {itens.map(([k, v]) => (
          <div key={k} className="rounded-xl2 bg-surface-2 p-3">
            <dt className="text-xs text-ink/45">{k}</dt>
            <dd className="mt-0.5 text-sm font-medium">{v}</dd>
          </div>
        ))}
      </dl>
    </Card>
  );
}

export default function ViagemDetalhe() {
  const { id } = useParams();
  const navigate = useNavigate();
  const qc = useQueryClient();
  const [msg, setMsg] = useState(null);

  const viagem = useQuery({ queryKey: ['viagem', id], queryFn: () => Orbita.catalogo.viagem(id) });
  const aval = useQuery({ queryKey: ['avaliacao', id], queryFn: () => Orbita.reservas.avaliacao(id) });

  const reservar = useMutation({
    mutationFn: () => Orbita.reservas.criar(Number(id)),
    onSuccess: () => {
      setMsg({ tom: 'ok', txt: 'Reserva confirmada! Boa viagem. 🚀' });
      qc.invalidateQueries({ queryKey: ['avaliacao', id] });
      qc.invalidateQueries({ queryKey: ['viagem', id] });
    },
    onError: (e) => setMsg({ tom: 'erro', txt: msgErro(e) }),
  });

  if (viagem.isLoading) return <Skeleton className="h-96 w-full" />;
  if (viagem.isError) return <ErroBox onRetry={viagem.refetch}>Viagem não encontrada.</ErroBox>;

  const v = viagem.data;
  const motivo = aval.data?.motivo;
  const liberada = motivo === 'LIBERADA';
  const regularizar = aval.data?.exigeRegularizarCredencial;

  return (
    <section className="space-y-5">
      <button onClick={() => navigate(-1)} className="flex items-center gap-1 text-sm text-ink/55 hover:text-ink">
        <Icon name="arrow" className="h-4 w-4 rotate-180" /> Voltar
      </button>

      <div className="overflow-hidden rounded-xl2">
        <div className="relative h-44 bg-gradient-to-br from-ink to-accent/70 p-6">
          <div className="absolute right-4 top-4">
            <Selo tom={v.temVaga ? 'ok' : 'perigo'}>
              {v.temVaga ? `${v.vagasDisponiveis} de ${v.vagasTotal} vagas` : 'Esgotada'}
            </Selo>
          </div>
          <div className="absolute bottom-5">
            <p className="font-display text-3xl font-semibold text-white">{v.corpo?.nome}</p>
            <p className="text-sm text-white/70">
              {v.companhia?.nome} · {v.categoria?.nome}
            </p>
          </div>
        </div>
      </div>

      <Ficha corpo={v.corpo} />

      {/* Reserva + gate de credencial */}
      <Card className="p-5">
        <div className="flex flex-wrap items-end justify-between gap-4">
          <div>
            <p className="text-xs text-ink/45">Preço por viajante</p>
            <p className="font-display text-2xl font-semibold">{moeda(v.preco)}</p>
            <p className="mt-1 text-sm text-ink/55">
              Partida {data(v.dataPartida)} · {v.duracaoDias} dias
            </p>
          </div>

          <div className="w-full sm:w-auto">
            {liberada && (
              <Button size="lg" loading={reservar.isPending} onClick={() => reservar.mutate()} className="w-full">
                Reservar agora
              </Button>
            )}
            {!liberada && regularizar && (
              <Link to="/credencial">
                <Button size="lg" variant="outline" className="w-full">
                  <Icon name="badge" className="h-4 w-4" /> Regularizar credencial
                </Button>
              </Link>
            )}
            {!liberada && !regularizar && (
              <Button size="lg" disabled className="w-full">
                {motivo === 'JA_RESERVADA' ? 'Você já reservou' : 'Indisponível'}
              </Button>
            )}
          </div>
        </div>

        {aval.data && !liberada && (
          <p className="mt-4 flex items-start gap-2 rounded-xl2 bg-amber-50 px-4 py-3 text-sm text-amber-800">
            <Icon name="lock" className="mt-0.5 h-4 w-4 shrink-0" />
            {aval.data.descricao}
          </p>
        )}
        {msg && (
          <p
            className={`mt-4 rounded-xl2 px-4 py-3 text-sm ${
              msg.tom === 'ok' ? 'bg-emerald-50 text-emerald-700' : 'bg-red-50 text-red-600'
            }`}
          >
            {msg.txt}
          </p>
        )}
      </Card>
    </section>
  );
}
