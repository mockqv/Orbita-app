# Órbita 🚀

Plataforma de viagens espaciais que combina **rede social** e **agência de viagens**,
para dois perfis de viajante: **lazer** e **trabalho**.

> Projeto FIAP — Global Solution 2026 "Space Connect" · Turma 2SIOA.

---

## Estrutura do repositório

```
Orbita/
  backend/     API REST (Java 17 + Spring Boot) sobre Oracle, padrão DAO + serviços
    src/main/java/orbita/
      api/          controllers, dto, security (JWT)
      modelo/       entidades + herança (CorpoCeleste, Post, Viagem, Credencial…)
      dao/          um DAO por entidade (JDBC) + ConnectionFactory
      servico/      regras de negócio (reserva, criptografia, feed, companheiro)
      ui/ Main      modo console alternativo (mvn exec:java)
    src/main/resources/db/   ddl.sql, seed.sql, seed_social.sql
    config/        orbita.properties (segredos — fora do versionamento)
    storage/       imagens (o banco guarda só o caminho)
  frontend/    SPA (React + Vite + Tailwind) que consome a API
    src/        api/ auth/ components/ pages/ lib/
  docs/        especificação e plano do front
  run-api.ps1  sobe a API de forma confiável neste ambiente (ver abaixo)
```

## Stack
- **Backend:** Java 17, Spring Boot 3 (Web, Security/JWT, Validation), Oracle via JDBC (DAO).
- **Frontend:** React 18, Vite, Tailwind, TanStack Query, React Router.
- **Banco:** Oracle Database (container `gvenzl/oracle-free` no WSL/Docker).

## Como rodar (desenvolvimento)

**1) Banco + API** (na raiz):
```powershell
powershell -ExecutionPolicy Bypass -File run-api.ps1
```
Sobe o Oracle (Docker/WSL) e a API em **http://localhost:8090**.
O script resolve 3 detalhes deste ambiente: usa **JDK 21** (o JDK 25 quebra o Tomcat),
passa `-Djdk.net.unixdomain.tmpdir=C:\orbita-tmp` (socket NIO no Windows) e mantém o
**WSL vivo** (keepalive + `--restart` no container).

**2) Front** (em outra janela):
```powershell
cd frontend
npm install
npm run dev      # http://localhost:5173  (proxy /api -> 8090)
```

Abra **http://localhost:5173** e entre com **`ana@orbita.app` / `orbita123`**.

> Portas: API **8090**, front **5173**. A 8080 costuma ser tomada pelo
> encaminhamento de localhost do WSL — por isso a API usa 8090
> (`backend/src/main/resources/application.properties` + `frontend/vite.config.js`).

### Contas de demonstração (criadas via cadastro + `seed_social.sql`)
| Conta | Perfil | Situação |
|---|---|---|
| `ana@orbita.app` | lazer | usuária principal; participa de um plano |
| `bruno@orbita.app` | lazer | **viajando** (reserva p/ a Lua) |
| `carla@orbita.app` | trabalho | **viajando** (reserva p/ Marte) |
| `diego@orbita.app` | lazer | amigo, sem viagem |

Senha de todas: `orbita123`. (Novos usuários nascem pela tela "Criar conta" — o
`seed.sql` popula só o catálogo, pois o hash de senha é gerado na aplicação.)

## Regras imutáveis — onde estão no código (`backend/`)
1. **Criptografia dos dados sensíveis** — `servico/CriptografiaService` (AES-GCM) em
   `CredencialService.emitir`; senha em hash PBKDF2 (`SenhaService`). Os DTOs nunca
   expõem o dado — só a indicação "protegido".
2. **Reserva exige credencial** — `servico/ReservaService.avaliar/reservar`
   + `modelo/Credencial.autoriza/valida` (a UI mostra "Regularizar credencial").
3. **Viagem independente do feed** — `modelo/Viagem` existe por si; `Post` só aponta.
4. **Imagens por caminho** — coluna `imagem_url`; pasta `storage/`.
5. **Privacidade** — compartilhar é opt-in; sensíveis sempre mascarados.
6. **Segredos fora do versionamento** — `config/orbita.properties` (.gitignore); chave via `Config`.

## Build / testes
```powershell
cd backend ; mvn clean package      # gera backend/target/orbita.jar e roda os testes
cd frontend ; npm run build         # gera frontend/dist (~114 KB gzip)
```

---

*Órbita · Global Solution 2026 — Space Connect · 2SIOA*
