import { createContext, useContext, useEffect, useMemo, useState } from 'react';
import { Orbita } from '../api/orbita';
import { limparSessao, setSessao, usuarioSalvo, getToken } from '../api/client';

const AuthCtx = createContext(null);

export function AuthProvider({ children }) {
  // Reidrata a sessão do localStorage no boot (continua logado após refresh).
  const [usuario, setUsuario] = useState(() => (getToken() ? usuarioSalvo() : null));
  const [carregando, setCarregando] = useState(!!getToken());

  // Acento da UI muda conforme o perfil do usuário.
  useEffect(() => {
    document.documentElement.dataset.perfil = usuario?.perfil || 'LAZER';
  }, [usuario]);

  // Valida o token guardado contra a API (silenciosamente).
  useEffect(() => {
    if (!getToken()) return;
    Orbita.me()
      .then((u) => setUsuario(u))
      .catch(() => {})
      .finally(() => setCarregando(false));
  }, []);

  async function entrar(email, senha) {
    const { token, usuario: u } = await Orbita.auth.login(email, senha);
    setSessao(token, u);
    setUsuario(u);
    return u;
  }

  async function registrar(dados) {
    const { token, usuario: u } = await Orbita.auth.registrar(dados);
    setSessao(token, u);
    setUsuario(u);
    return u;
  }

  function sair() {
    limparSessao();
    setUsuario(null);
  }

  const value = useMemo(
    () => ({ usuario, autenticado: !!usuario, carregando, entrar, registrar, sair }),
    [usuario, carregando],
  );
  return <AuthCtx.Provider value={value}>{children}</AuthCtx.Provider>;
}

export const useAuth = () => useContext(AuthCtx);
