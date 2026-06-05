# Órbita — Front-end (React + Vite + Tailwind)

Interface web responsiva que consome a API REST da Órbita.

## Stack
- **React 18 + Vite** · **Tailwind** (design tokens: acento muda por perfil)
- **TanStack Query** (cache + estados de loading/erro) · **React Router**
- **axios** com interceptor JWT · sessão persistida em `localStorage`

## Rodar em desenvolvimento
Pré-requisito: a **API** no ar em `http://localhost:8090`
(na raiz do projeto: `powershell -ExecutionPolicy Bypass -File ..\run-api.ps1`).

```bash
npm install
npm run dev      # http://localhost:5173 (proxy /api -> 8090)
```

> A API usa a porta **8090** (a 8080 costuma ser tomada pelo encaminhamento de
> localhost do WSL). Se mudar, ajuste `server.port` em `application.properties`
> e o proxy em `vite.config.js`.

Entre com um usuário criado via tela "Criar agora" (ou `ana@orbita.app` / `orbita123`
se você já registrou). O `seed.sql` popula só o catálogo; usuários nascem pelo cadastro.

## Build
```bash
npm run build    # gera dist/ (~109 KB gzip)
```

## Estrutura
```
src/
  api/         client axios (JWT) + endpoints (Orbita)
  auth/        AuthContext, useAuth, RotaProtegida (persistência de sessão)
  components/  ui/ (design system) + AppShell (sidebar <-> bottom nav)
  pages/       Login, Feed, Viagens, ViagemDetalhe (gate de credencial),
               Credencial (mascarada), Companheiro, Perfil
  lib/         formatadores (moeda BRL, datas)
```

## Destaques de design
- **Acento por perfil**: violeta (lazer) / ciano (trabalho), via CSS var em `data-perfil`.
- **Estados** em toda tela: skeleton, vazio e erro.
- **Reserve-flow com gate**: o CTA vira "Regularizar credencial" quando a regra bloqueia.
- **Credencial mascarada**: dados sensíveis nunca aparecem — só "•••• protegido".
