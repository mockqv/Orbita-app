import { useState } from 'react';
import { useNavigate, useLocation, Link } from 'react-router-dom';
import { useAuth } from '../auth/AuthContext';
import { msgErro } from '../api/client';
import { Field, Input } from '../components/ui/Field';
import Button from '../components/ui/Button';
import Icon from '../components/ui/Icon';

export default function Login() {
  const { entrar, registrar } = useAuth();
  const navigate = useNavigate();
  const loc = useLocation();
  const destino = loc.state?.de || '/feed';

  const [modo, setModo] = useState(loc.state?.modo === 'criar' ? 'criar' : 'entrar');
  const [form, setForm] = useState({ nome: '', email: '', senha: '', perfil: 'LAZER' });
  const [erro, setErro] = useState('');
  const [loading, setLoading] = useState(false);
  const set = (k) => (e) => setForm({ ...form, [k]: e.target.value });

  async function submit(e) {
    e.preventDefault();
    setErro('');
    setLoading(true);
    try {
      if (modo === 'entrar') await entrar(form.email, form.senha);
      else await registrar(form);
      navigate(destino, { replace: true });
    } catch (err) {
      setErro(msgErro(err, 'Não foi possível entrar.'));
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="grid min-h-screen place-items-center bg-surface-2 px-6 py-10">
      <div className="w-full max-w-sm">
        {/* Logo -> volta para a landing */}
        <Link to="/" className="mb-8 flex items-center justify-center gap-2">
          <span className="grid h-9 w-9 place-items-center rounded-full bg-ink text-white">
            <Icon name="rocket" className="h-5 w-5" />
          </span>
          <span className="font-display text-xl font-semibold">Órbita</span>
        </Link>

        <div className="rounded-xl2 border border-line bg-surface p-7 shadow-soft">
          <h1 className="font-display text-xl font-semibold">
            {modo === 'entrar' ? 'Entrar na sua conta' : 'Criar sua conta'}
          </h1>
          <p className="mt-1 text-sm text-ink/55">
            {modo === 'entrar' ? 'Continue sua jornada espacial.' : 'Leva menos de um minuto.'}
          </p>

          <form onSubmit={submit} className="mt-6 space-y-4">
            {modo === 'criar' && (
              <Field label="Nome">
                <Input value={form.nome} onChange={set('nome')} placeholder="Seu nome" required />
              </Field>
            )}
            <Field label="E-mail">
              <Input type="email" value={form.email} onChange={set('email')} placeholder="voce@orbita.app" required />
            </Field>
            <Field label="Senha">
              <Input type="password" value={form.senha} onChange={set('senha')} placeholder="••••••••" required />
            </Field>
            {modo === 'criar' && (
              <Field label="Perfil de viajante">
                <div className="grid grid-cols-2 gap-2">
                  {[
                    ['LAZER', 'Lazer'],
                    ['TRABALHO', 'A trabalho'],
                  ].map(([v, l]) => (
                    <button
                      type="button"
                      key={v}
                      onClick={() => setForm({ ...form, perfil: v })}
                      className={`h-11 rounded-xl2 border text-sm font-medium transition
                        ${form.perfil === v ? 'border-accent bg-accent/10 text-accent' : 'border-line bg-surface text-ink/60'}`}
                    >
                      {l}
                    </button>
                  ))}
                </div>
              </Field>
            )}

            {erro && <p className="rounded-xl2 bg-red-50 px-4 py-2.5 text-sm text-red-600">{erro}</p>}

            <Button type="submit" size="lg" loading={loading} className="w-full">
              {modo === 'entrar' ? 'Entrar' : 'Criar conta'}
            </Button>
          </form>

          <p className="mt-5 text-center text-sm text-ink/55">
            {modo === 'entrar' ? 'Ainda não tem conta?' : 'Já tem conta?'}{' '}
            <button
              type="button"
              onClick={() => {
                setErro('');
                setModo(modo === 'entrar' ? 'criar' : 'entrar');
              }}
              className="font-semibold text-accent hover:underline"
            >
              {modo === 'entrar' ? 'Criar agora' : 'Entrar'}
            </button>
          </p>
        </div>

        <p className="mt-6 text-center text-xs text-ink/40">Órbita · Plataforma oficial de viagens espaciais</p>
      </div>
    </div>
  );
}
