import { useQuery, useMutation } from '@tanstack/react-query';
import { Link, useNavigate } from 'react-router-dom';
import { Orbita } from '../api/orbita';
import { msgErro } from '../api/client';
import { useToast } from '../components/ui/Toast';
import Card from '../components/ui/Card';
import Selo from '../components/ui/Selo';
import Button from '../components/ui/Button';
import Icon from '../components/ui/Icon';
import { Skeleton, EmptyState } from '../components/ui/Feedback';

const seloTom = { VERIFICADO: 'ok', PENDENTE: 'alerta' };

export default function Profissional() {
  const navigate = useNavigate();
  const toast = useToast();
  const { data, isLoading } = useQuery({ queryKey: ['profissional'], queryFn: Orbita.profissional.painel });

  const solicitar = useMutation({
    mutationFn: Orbita.profissional.solicitarVerificacao,
    onSuccess: (r) => toast(r?.mensagem || 'Solicitação enviada.'),
    onError: (e) => toast(msgErro(e), 'erro'),
  });

  if (isLoading) return <Skeleton className="h-72 w-full" />;

  return (
    <section className="space-y-5">
      <button onClick={() => navigate(-1)} className="flex items-center gap-1 text-sm text-ink/55 hover:text-ink">
        <Icon name="arrow" className="h-4 w-4 rotate-180" /> Voltar
      </button>

      <Card className="p-6">
        <div className="flex items-start justify-between gap-4">
          <div>
            <h1 className="font-display text-xl font-semibold">Área profissional</h1>
            <p className="mt-1 text-sm text-ink/55">Selo de verificação e missões certificadas.</p>
          </div>
          <Selo tom={seloTom[data?.seloStatus] || 'neutro'} icon={data?.profissional ? 'check' : undefined}>
            {data?.seloStatus === 'VERIFICADO' ? 'Verificado' : 'Selo pendente'}
          </Selo>
        </div>
        {!data?.profissional && (
          <Button className="mt-4" loading={solicitar.isPending} onClick={() => solicitar.mutate()}>
            Solicitar verificação
          </Button>
        )}
      </Card>

      <div>
        <h2 className="mb-3 font-display text-lg font-semibold">Missões verificadas</h2>
        {data?.missoes?.length ? (
          <div className="space-y-3">
            {data.missoes.map((m) => (
              <Link key={m.id} to={`/post/${m.id}`}>
                <Card hover className="p-4">
                  <div className="flex items-center justify-between">
                    <Selo tom="accent" icon="check">Missão verificada</Selo>
                    {m.vagas != null && <span className="text-xs text-ink/50">{m.vagas} vagas</span>}
                  </div>
                  <h3 className="mt-2 font-display font-semibold">{m.titulo}</h3>
                  {m.texto && <p className="mt-1 text-sm text-ink/65">{m.texto}</p>}
                </Card>
              </Link>
            ))}
          </div>
        ) : (
          <EmptyState titulo="Nenhuma missão verificada agora" icon="badge">
            Novas oportunidades certificadas aparecem aqui.
          </EmptyState>
        )}
      </div>
    </section>
  );
}
