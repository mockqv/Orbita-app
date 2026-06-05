import axios from 'axios';

export const TOKEN_KEY = 'orbita_token';
export const USER_KEY = 'orbita_user';

export const getToken = () => localStorage.getItem(TOKEN_KEY);
export const setSessao = (token, usuario) => {
  localStorage.setItem(TOKEN_KEY, token);
  localStorage.setItem(USER_KEY, JSON.stringify(usuario));
};
export const limparSessao = () => {
  localStorage.removeItem(TOKEN_KEY);
  localStorage.removeItem(USER_KEY);
};
export const usuarioSalvo = () => {
  try {
    return JSON.parse(localStorage.getItem(USER_KEY));
  } catch {
    return null;
  }
};

export const api = axios.create({ baseURL: '/api' });

// Injeta o JWT em toda requisição (persistência de sessão).
api.interceptors.request.use((config) => {
  const t = getToken();
  if (t) config.headers.Authorization = `Bearer ${t}`;
  return config;
});

// 401 => sessão expirada/ inválida: limpa e manda ao login.
api.interceptors.response.use(
  (r) => r,
  (error) => {
    if (error.response?.status === 401 && getToken()) {
      limparSessao();
      if (!location.pathname.startsWith('/login')) location.assign('/login');
    }
    return Promise.reject(error);
  },
);

/** Mensagem de erro amigável vinda da API (campo "erro") ou genérica. */
export const msgErro = (e, fallback = 'Algo deu errado. Tente novamente.') =>
  e?.response?.data?.erro || e?.message || fallback;
