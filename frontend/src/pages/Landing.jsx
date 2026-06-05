import { Link } from 'react-router-dom';
import Icon from '../components/ui/Icon';
import Button from '../components/ui/Button';

const features = [
  { icon: 'feed', titulo: 'Rede social espacial', texto: 'Feed com notícias, missões verificadas e planos de viagem entre amigos.' },
  { icon: 'rocket', titulo: 'Agência de viagens', texto: 'Catálogo de destinos reais — Lua, Marte, estações orbitais — com reserva em segundos.' },
  { icon: 'badge', titulo: 'Credencial segura', texto: 'Sua carteira espacial autoriza as viagens; dados sensíveis sempre criptografados.' },
  { icon: 'sparkle', titulo: 'Companheiro de bordo', texto: 'Acompanhamento até o embarque, com tom para lazer ou trabalho e apoio de verdade.' },
];

function Header() {
  return (
    <header className="sticky top-0 z-20 border-b border-white/10 bg-ink/80 backdrop-blur">
      <div className="mx-auto flex max-w-6xl items-center justify-between px-5 py-4">
        <div className="flex items-center gap-2">
          <span className="grid h-8 w-8 place-items-center rounded-full bg-white text-ink">
            <Icon name="rocket" className="h-4 w-4" />
          </span>
          <span className="font-display text-lg font-semibold">Órbita</span>
        </div>
        <nav className="flex items-center gap-2">
          <Link to="/login" className="px-4 py-2 text-sm font-medium text-white/70 hover:text-white">
            Entrar
          </Link>
          <Link to="/login" state={{ modo: 'criar' }}>
            <Button size="sm">Criar conta</Button>
          </Link>
        </nav>
      </div>
    </header>
  );
}

export default function Landing() {
  return (
    <div className="min-h-screen bg-ink text-white">
      <Header />

      {/* Hero */}
      <section className="relative overflow-hidden">
        <div
          className="pointer-events-none absolute -right-40 -top-40 h-[36rem] w-[36rem] rounded-full blur-3xl"
          style={{ background: 'rgb(var(--accent) / .35)' }}
        />
        <div className="relative mx-auto max-w-6xl px-5 py-20 md:py-28">
          <span className="inline-flex items-center gap-2 rounded-full border border-white/15 px-3 py-1 text-xs text-white/70">
            <Icon name="sparkle" className="h-3.5 w-3.5" /> Plataforma oficial de viagens espaciais · desde 2026
          </span>
          <h1 className="mt-6 max-w-3xl font-display text-4xl font-semibold leading-tight md:text-6xl">
            Rede social e agência de viagens <span className="text-accent">além da órbita</span>.
          </h1>
          <p className="mt-5 max-w-xl text-lg text-white/60">
            Explore destinos pelo Sistema Solar, monte planos com amigos e prepare sua credencial —
            seja para lazer ou para trabalho. Tudo num só lugar.
          </p>
          <div className="mt-8 flex flex-wrap gap-3">
            <Link to="/login" state={{ modo: 'criar' }}>
              <Button size="lg">
                Começar agora <Icon name="arrow" className="h-4 w-4" />
              </Button>
            </Link>
            <Link to="/login">
              <Button size="lg" variant="ghost" className="text-white hover:bg-white/10">
                Já tenho conta
              </Button>
            </Link>
          </div>
        </div>
      </section>

      {/* Perfis */}
      <section className="mx-auto max-w-6xl px-5 py-12">
        <div className="grid gap-4 md:grid-cols-2">
          {[
            { t: 'Viajante de lazer', d: 'Descubra paisagens impossíveis, compartilhe a jornada e viva a aventura da sua vida.', tag: 'Lazer' },
            { t: 'Viajante a trabalho', d: 'Missões certificadas, preparo focado e um companheiro de bordo que cuida do seu bem-estar.', tag: 'Trabalho' },
          ].map((p) => (
            <div key={p.t} className="rounded-xl2 border border-white/10 bg-white/[.03] p-6">
              <span className="text-xs font-medium uppercase tracking-wide text-accent">{p.tag}</span>
              <h3 className="mt-2 font-display text-xl font-semibold">{p.t}</h3>
              <p className="mt-2 text-sm text-white/60">{p.d}</p>
            </div>
          ))}
        </div>
      </section>

      {/* Features */}
      <section className="mx-auto max-w-6xl px-5 py-12">
        <h2 className="font-display text-2xl font-semibold md:text-3xl">Tudo o que você precisa para decolar</h2>
        <div className="mt-8 grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
          {features.map((f) => (
            <div key={f.titulo} className="rounded-xl2 border border-white/10 bg-white/[.03] p-5">
              <span className="grid h-10 w-10 place-items-center rounded-full bg-accent/15 text-accent">
                <Icon name={f.icon} />
              </span>
              <h3 className="mt-4 font-display font-semibold">{f.titulo}</h3>
              <p className="mt-1.5 text-sm text-white/55">{f.texto}</p>
            </div>
          ))}
        </div>
      </section>

      {/* Credencial Orbital — o documento oficial de viagem */}
      <section className="border-y border-white/10 bg-white/[.02]">
        <div className="mx-auto grid max-w-6xl items-center gap-10 px-5 py-16 lg:grid-cols-2">
          <div>
            <span className="inline-flex items-center gap-2 rounded-full bg-accent/15 px-3 py-1 text-xs font-medium text-accent">
              <Icon name="lock" className="h-3.5 w-3.5" /> Documento oficial · protegido
            </span>
            <h2 className="mt-4 font-display text-2xl font-semibold md:text-3xl">
              A <span className="text-accent">Credencial Orbital</span>: seu passaporte para o espaço
            </h2>
            <p className="mt-4 text-white/60">
              É o documento oficial exigido para embarcar. Reúne seu
              <strong className="text-white/80"> registro de identidade</strong>, a
              <strong className="text-white/80"> aptidão médica</strong> e o
              <strong className="text-white/80"> contato de emergência</strong> — verificados pela agência e
              protegidos com criptografia de ponta. Sem ela, não há decolagem.
            </p>
            <ul className="mt-6 space-y-3">
              {[
                'Identidade verificada e selada pela agência',
                'Dados sensíveis cifrados de ponta a ponta (AES-GCM)',
                'Exibidos sempre mascarados — só você libera o acesso',
                'Compartilhar sua viagem no feed é opcional',
              ].map((t) => (
                <li key={t} className="flex items-start gap-3 text-sm text-white/70">
                  <span className="mt-0.5 grid h-5 w-5 shrink-0 place-items-center rounded-full bg-accent/20 text-accent">
                    <Icon name="check" className="h-3.5 w-3.5" />
                  </span>
                  {t}
                </li>
              ))}
            </ul>
          </div>

          {/* Mock da carteira */}
          <div className="rounded-xl2 border border-white/10 bg-gradient-to-br from-white/[.06] to-accent/20 p-6 shadow-lift">
            <div className="flex items-start justify-between">
              <div>
                <p className="text-xs uppercase tracking-wide text-white/50">Credencial espacial</p>
                <p className="mt-1 font-display text-lg font-semibold">Ana Estela</p>
              </div>
              <span className="rounded-full bg-emerald-400/20 px-2.5 py-0.5 text-xs font-medium text-emerald-300">ATIVA</span>
            </div>
            <p className="mt-6 font-mono tracking-widest text-white/90">ORB-2026-••••</p>
            <div className="mt-5 space-y-2">
              {['Documento de identidade', 'Aptidão médica', 'Contato de emergência'].map((c) => (
                <div key={c} className="flex items-center justify-between rounded-lg bg-black/20 px-3 py-2 text-sm">
                  <span className="text-white/60">{c}</span>
                  <span className="flex items-center gap-1.5 text-white/40">
                    <Icon name="lock" className="h-3.5 w-3.5" /> •••• protegido
                  </span>
                </div>
              ))}
            </div>
          </div>
        </div>
      </section>

      {/* CTA final */}
      <section className="mx-auto max-w-6xl px-5 py-20 text-center">
        <h2 className="font-display text-3xl font-semibold md:text-4xl">Pronto para ver a Terra de longe?</h2>
        <p className="mx-auto mt-3 max-w-md text-white/60">
          Crie sua conta e comece a explorar o catálogo de viagens espaciais.
        </p>
        <div className="mt-7 flex justify-center">
          <Link to="/login" state={{ modo: 'criar' }}>
            <Button size="lg">
              Criar minha conta <Icon name="arrow" className="h-4 w-4" />
            </Button>
          </Link>
        </div>
      </section>

      <footer className="border-t border-white/10 py-8 text-center text-xs text-white/40">
        Órbita · Sua jornada começa fora da Terra · Voos comerciais desde 2026
      </footer>
    </div>
  );
}
