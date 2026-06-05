import { useQuery } from '@tanstack/react-query';
import { Orbita } from '../api/orbita';
import { data } from '../lib/format';
import Card from '../components/ui/Card';
import Icon from '../components/ui/Icon';
import { Skeleton, EmptyState } from '../components/ui/Feedback';

export default function Companheiro() {
  const { data: c, isLoading } = useQuery({ queryKey: ['companheiro'], queryFn: Orbita.companheiro });

  if (isLoading) return <Skeleton className="h-80 w-full" />;

  const temViagem = !!c?.proximaViagem;

  return (
    <section className="space-y-5">
      <header>
        <h1 className="font-display text-2xl font-semibold">Companheiro de bordo</h1>
        <p className="text-sm text-ink/55">Acompanha você até o embarque.</p>
      </header>

      {!temViagem ? (
        <EmptyState titulo="Nenhuma viagem agendada" icon="rocket">
          Reserve uma viagem e seu companheiro de bordo começa a contagem regressiva.
        </EmptyState>
      ) : (
        <Card className="overflow-hidden">
          <div className="bg-gradient-to-br from-ink to-accent/80 p-8 text-center text-white">
            <p className="text-sm text-white/60">Faltam</p>
            <p className="font-display text-6xl font-bold">{c.diasAteEmbarque}</p>
            <p className="text-sm text-white/70">
              dias para {c.proximaViagem.corpo?.nome} · {data(c.proximaViagem.dataPartida)}
            </p>
          </div>
          <div className="p-5">
            <p className="rounded-xl2 bg-accent/[.08] px-4 py-3 text-sm text-ink/80">{c.mensagemDoDia}</p>
          </div>
        </Card>
      )}

      <Card className="p-5">
        <h3 className="font-display text-base font-semibold">Checklist de embarque</h3>
        <ul className="mt-3 space-y-2">
          {c?.checklist?.map((item) => (
            <li key={item} className="flex items-center gap-2 text-sm text-ink/70">
              <span className="grid h-5 w-5 place-items-center rounded-full bg-accent/10 text-accent">
                <Icon name="check" className="h-3.5 w-3.5" />
              </span>
              {item}
            </li>
          ))}
        </ul>
      </Card>

      <Card className="border-amber-200 bg-amber-50/60 p-5">
        <h3 className="flex items-center gap-2 font-display text-base font-semibold text-amber-900">
          <Icon name="shield" className="h-4 w-4" /> Apoio de verdade
        </h3>
        <ul className="mt-2 space-y-1.5 text-sm text-amber-900/80">
          {c?.canaisApoio?.map((canal) => (
            <li key={canal}>• {canal}</li>
          ))}
        </ul>
        <p className="mt-3 text-xs text-amber-900/60">{c?.nota}</p>
      </Card>
    </section>
  );
}
