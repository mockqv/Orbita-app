import { NavLink, Outlet, useNavigate, Link } from 'react-router-dom';
import { useAuth } from '../auth/AuthContext';
import { iniciais } from '../lib/format';
import Icon from './ui/Icon';

const nav = [
  { to: '/feed', icon: 'feed', label: 'Feed', end: true },
  { to: '/viagens', icon: 'rocket', label: 'Viagens' },
  { to: '/credencial', icon: 'badge', label: 'Credencial' },
  { to: '/companheiro', icon: 'sparkle', label: 'Companheiro' },
  { to: '/perfil', icon: 'user', label: 'Perfil' },
];

function Marca() {
  return (
    <Link to="/feed" className="flex items-center gap-2">
      <span className="grid h-8 w-8 place-items-center rounded-full bg-ink text-white">
        <Icon name="rocket" className="h-4 w-4" />
      </span>
      <span className="font-display text-lg font-semibold tracking-tight">Órbita</span>
    </Link>
  );
}

export default function AppShell() {
  const { usuario, sair } = useAuth();
  const navigate = useNavigate();
  const logout = () => {
    sair();
    navigate('/login');
  };

  return (
    <div className="min-h-screen lg:grid lg:grid-cols-[260px_1fr]">
      {/* Sidebar (desktop) */}
      <aside className="sticky top-0 hidden h-screen flex-col border-r border-line bg-surface px-4 py-6 lg:flex">
        <div className="px-2">
          <Marca />
        </div>
        <nav className="mt-8 flex flex-1 flex-col gap-1">
          {nav.map((n) => (
            <NavLink
              key={n.to}
              to={n.to}
              end={n.end}
              className={({ isActive }) =>
                `flex items-center gap-3 rounded-xl2 px-3 py-2.5 text-sm font-medium transition
                ${isActive ? 'bg-accent/10 text-accent' : 'text-ink/65 hover:bg-ink/[.04] hover:text-ink'}`
              }
            >
              <Icon name={n.icon} />
              {n.label}
            </NavLink>
          ))}
        </nav>
        <div className="mt-auto flex items-center gap-3 rounded-xl2 border border-line p-2.5">
          <span className="grid h-9 w-9 shrink-0 place-items-center rounded-full bg-accent/15 text-sm font-semibold text-accent">
            {iniciais(usuario?.nome)}
          </span>
          <div className="min-w-0 flex-1">
            <p className="truncate text-sm font-medium">{usuario?.nome}</p>
            <p className="truncate text-xs text-ink/45">
              {usuario?.perfil === 'TRABALHO' ? 'A trabalho' : 'Lazer'}
            </p>
          </div>
          <button
            onClick={logout}
            title="Sair"
            aria-label="Sair da conta"
            className="rounded-lg p-2 text-ink/50 hover:bg-ink/[.05] focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-accent/40"
          >
            <Icon name="logout" />
          </button>
        </div>
      </aside>

      {/* Topbar (mobile) */}
      <header className="sticky top-0 z-10 flex items-center justify-between border-b border-line bg-surface/90 px-4 py-3 backdrop-blur lg:hidden">
        <Marca />
        <button
          onClick={logout}
          aria-label="Sair da conta"
          className="rounded-lg p-2 text-ink/55 hover:bg-ink/[.05] focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-accent/40"
        >
          <Icon name="logout" />
        </button>
      </header>

      {/* Conteúdo */}
      <main className="mx-auto w-full max-w-3xl px-4 pb-28 pt-6 lg:px-8 lg:pb-12">
        <div key={location.pathname} className="animate-fade-up">
          <Outlet />
        </div>
      </main>

      {/* Bottom nav (mobile) */}
      <nav
        aria-label="Navegação principal"
        className="fixed inset-x-0 bottom-0 z-20 flex border-t border-line bg-surface/95 backdrop-blur lg:hidden"
      >
        {nav.map((n) => (
          <NavLink
            key={n.to}
            to={n.to}
            end={n.end}
            className={({ isActive }) =>
              `flex flex-1 flex-col items-center gap-0.5 py-2.5 text-[11px] font-medium
              ${isActive ? 'text-accent' : 'text-ink/50'}`
            }
          >
            <Icon name={n.icon} />
            {n.label}
          </NavLink>
        ))}
      </nav>
    </div>
  );
}
