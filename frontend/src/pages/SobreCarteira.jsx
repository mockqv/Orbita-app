import { useNavigate } from 'react-router-dom';
import Card from '../components/ui/Card';
import Icon from '../components/ui/Icon';

const itens = [
  {
    icon: 'lock',
    titulo: 'Dados sensíveis sempre criptografados',
    texto:
      'Documento, aptidão médica e contato de emergência são cifrados (AES-GCM) antes de ir ao banco. Nunca são gravados nem exibidos em texto puro.',
  },
  {
    icon: 'shield',
    titulo: 'A chave fica fora do banco',
    texto:
      'A chave de criptografia vive em configuração separada (variável de ambiente), nunca no código nem junto dos dados.',
  },
  {
    icon: 'badge',
    titulo: 'A credencial autoriza suas viagens',
    texto:
      'Só é possível reservar com credencial ATIVA, dentro da validade e que autorize a categoria da viagem. Categorias profissionais exigem credencial profissional.',
  },
  {
    icon: 'check',
    titulo: 'Você no controle',
    texto:
      'Na interface, os campos protegidos aparecem mascarados (•••• protegido). Compartilhar viagens no feed é sempre opcional (opt-in).',
  },
];

export default function SobreCarteira() {
  const navigate = useNavigate();
  return (
    <section className="space-y-5">
      <button onClick={() => navigate(-1)} className="flex items-center gap-1 text-sm text-ink/55 hover:text-ink">
        <Icon name="arrow" className="h-4 w-4 rotate-180" /> Voltar
      </button>
      <header>
        <h1 className="font-display text-2xl font-semibold">Sobre a carteira</h1>
        <p className="text-sm text-ink/55">Como protegemos seus dados e por que a credencial importa.</p>
      </header>
      <div className="space-y-3">
        {itens.map((i) => (
          <Card key={i.titulo} className="flex gap-4 p-5">
            <span className="grid h-10 w-10 shrink-0 place-items-center rounded-full bg-accent/10 text-accent">
              <Icon name={i.icon} />
            </span>
            <div>
              <h3 className="font-display font-semibold">{i.titulo}</h3>
              <p className="mt-1 text-sm text-ink/65">{i.texto}</p>
            </div>
          </Card>
        ))}
      </div>
    </section>
  );
}
