import { api } from './client';

// Camada fina sobre os endpoints da API Órbita.
export const Orbita = {
  auth: {
    login: (email, senha) => api.post('/auth/login', { email, senha }).then((r) => r.data),
    registrar: (dados) => api.post('/auth/registrar', dados).then((r) => r.data),
  },
  me: () => api.get('/me').then((r) => r.data),

  feed: {
    lista: () => api.get('/posts').then((r) => r.data),
    detalhe: (id) => api.get(`/posts/${id}`).then((r) => r.data),
    comentarios: (id) => api.get(`/posts/${id}/comentarios`).then((r) => r.data),
    comentar: (id, texto) => api.post(`/posts/${id}/comentarios`, { texto }).then((r) => r.data),
    curtir: (id) => api.post(`/posts/${id}/curtida`).then((r) => r.data),
    descurtir: (id) => api.delete(`/posts/${id}/curtida`).then((r) => r.data),
    entrar: (id) => api.post(`/posts/${id}/entrar`).then((r) => r.data),
    sair: (id) => api.delete(`/posts/${id}/entrar`).then((r) => r.data),
    bilhete: (id) => api.post(`/posts/${id}/bilhete`).then((r) => r.data),
  },

  catalogo: {
    categorias: () => api.get('/categorias').then((r) => r.data),
    viagens: (categoria) =>
      api.get('/viagens', { params: categoria ? { categoria } : {} }).then((r) => r.data),
    viagem: (id) => api.get(`/viagens/${id}`).then((r) => r.data),
  },

  reservas: {
    minhas: () => api.get('/reservas/minhas').then((r) => r.data),
    avaliacao: (idViagem) => api.get(`/reservas/avaliacao/${idViagem}`).then((r) => r.data),
    criar: (idViagem) => api.post('/reservas', { idViagem }).then((r) => r.data),
  },

  credencial: {
    minha: () => api.get('/credencial').then((r) => r.data),
    emitir: (dados) => api.post('/credencial', dados).then((r) => r.data),
  },

  companheiro: () => api.get('/companheiro').then((r) => r.data),
  perfil: {
    amigos: () => api.get('/perfil/amigos').then((r) => r.data),
    amigosViajando: () => api.get('/perfil/amigos-viajando').then((r) => r.data),
  },

  profissional: {
    painel: () => api.get('/profissional').then((r) => r.data),
    solicitarVerificacao: () => api.post('/profissional/verificacao').then((r) => r.data),
  },
};
