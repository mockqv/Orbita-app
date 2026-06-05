import { useQuery } from '@tanstack/react-query';
import { useNavigate, Link } from 'react-router-dom';
import { Orbita } from '../api/orbita';
import { useAuth } from '../auth/AuthContext';
import { iniciais, moeda, data } from '../lib/format';
import Card from '../components/ui/Card';
import Selo from '../components/ui/Selo';
import Button from '../components/ui/Button';
import Icon from '../components/ui/Icon';
import { Skeleton, EmptyState } from '../components/ui/Feedback';

export default function Perfil() {
  const { usuario, sair } = useAuth();
  const navigate = useNavigate();
  const amigos = useQuery({ queryKey: ['amigos'], queryFn: Orbita.perfil.amigos });
  const minhas = useQuery({ queryKey: ['minhasViagens'], queryFn: Orbita.reservas.minhas });

  return (
    <section className="space-y-5">
      <Card className="p-6">
        <div className="flex items-center gap-4">
          <span className="grid h-16 w-16 place-items-center rounded-full bg-accent/15 font-display text-xl font-semibold text-accent">
            {iniciais(usuario?.nome)}
          </span>
          <div className="flex-1">
            <div className="flex items-center gap-2">
              <h1 className="font-display text-xl font-semibold">{usuario?.nome}</h1>
              {usuario?.verificado && <Selo tom="accent" icon="check">Verificado</Selo>}
            </div>
            <p className="text-sm text-ink/55">{usuario?.email}</p>
            <Selo tom="neutro" className="mt-1">
              {usuario?.perfil === 'TRABALHO' ? 'Viajante a trabalho' : 'Viajante de lazer'}
            </Selo>
          </div>
        </div>
      </Card>

      <Link to="/profissional">
        <Card hover className="flex items-center gap-3 p-4">
          <span className="grid h-10 w-10 place-items-center rounded-full bg-accent/10 text-accent">
            <Icon name="badge" />
          </span>
          <div className="flex-1">
            <p className="font-medium">Área profissional</p>
            <p className="text-xs text-ink/55">Selo de verificação e missões certificadas</p>
          </div>
          <Icon name="arrow" className="h-5 w-5 text-ink/35" />
        </Card>
      </Link>

      <div>
        <h2 className="mb-3 font-display text-lg font-semibold">Minhas viagens</h2>
        {minhas.isLoading ? (
          <Skeleton className="h-24 w-full" />
        ) : minhas.data?.length ? (
          <div className="space-y-3">
            {minhas.data.map((r) => (
              <Card key={r.id} className="flex items-center justify-between p-4">
                <div>
                  <p className="font-medium">{r.viagem?.corpo?.nome}</p>
                  <p className="text-xs text-ink/55">
                    Partida {data(r.viagem?.dataPartida)} · {moeda(r.viagem?.preco)}
                  </p>
                </div>
                <Selo tom="ok">{r.status}</Selo>
              </Card>
            ))}
          </div>
        ) : (
          <EmptyState titulo="Sem viagens ainda" icon="rocket" acao={
            <Button size="sm" onClick={() => navigate('/viagens')}>Explorar viagens</Button>
          }>
            Suas reservas confirmadas aparecem aqui.
          </EmptyState>
        )}
      </div>

      <div>
        <h2 className="mb-3 font-display text-lg font-semibold">Amigos</h2>
        {amigos.data?.length ? (
          <div className="flex flex-wrap gap-2">
            {amigos.data.map((a) => (
              <Card key={a.id} className="flex items-center gap-2 px-3 py-2">
                <span className="grid h-8 w-8 place-items-center rounded-full bg-ink/[.06] text-xs font-semibold">
                  {iniciais(a.nome)}
                </span>
                <span className="text-sm">{a.nome}</span>
              </Card>
            ))}
          </div>
        ) : (
          <p className="text-sm text-ink/45">Você ainda não conectou com ninguém.</p>
        )}
      </div>

      <Button variant="outline" onClick={() => { sair(); navigate('/login'); }} className="w-full">
        <Icon name="logout" className="h-4 w-4" /> Sair da conta
      </Button>
    </section>
  );
}
