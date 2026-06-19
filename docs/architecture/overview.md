# Visão Geral da Arquitetura

## Status de implementação

| Camada | Status | Observação |
|--------|--------|------------|

| Backend — infra (Docker, Flyway, Spring Boot) | ✅ | Rodando em `localhost:8080` |
| Backend — Auth (JWT, RBAC, endpoints) | ✅ | Login / refresh / logout / cadastro |
| Frontend — scaffold Angular 19 + Material | ✅ | Rodando em `localhost:4200` |
| Frontend — AuthService + TokenService | ✅ | Signals, localStorage seguro para SSR |
| Frontend — HTTP Interceptor (JWT + refresh) | ✅ | Refresh automático no 401 |
| Frontend — AuthGuard + roleGuard | ✅ | Proteção de rotas por perfil |
| Frontend — Tela de Login | ✅ | Reactive Forms, Angular Material |
| Frontend — Layout base (Sidebar + Navbar) | ✅ | ShellComponent, responsivo |
| Frontend — Dashboard placeholder | ✅ | Cards dos módulos futuros |
| Frontend — Tema claro/escuro | ✅ | ThemeService, Material M3, persiste em localStorage |
| Frontend — Gerenciar Usuários | ✅ | CRUD de usuários (ADMIN), perfis: ADMIN/SINDICO/SUBSINDICO/PORTEIRO/ZELADOR |
| Frontend — Recuperar Senha | ✅ | Fluxo de forgot/reset password |
| Frontend — ESLint | ✅ | @angular-eslint/schematics configurado, lint no CI |
| CI/CD — GitHub Actions | ✅ | Pipeline backend (Java 25 + Postgres + Redis) e frontend (Node 24, lint, build) |
| Git Workflow — GitHub Flow | ✅ | PR template, issue templates (feature/bug), setup-github.sh (milestones, labels, branch protection) |
| Módulo Moradores | 🔲 | Próximo passo — Fase 2 |
| Demais módulos | 🔲 | Fases 3–8 |

---

## Diagrama de componentes

> Gerado em 10/03/2026 via GitHub Copilot

Versões exportadas: [PNG](diagram.png) · [SVG](diagram.svg) · [fonte Mermaid](diagram.mmd)

```mermaid
graph TB
    subgraph Client["🌐 Cliente (Navegador)"]
        direction TB
        A["Angular 19 + SSR\nAngular Material M3\nTypeScript · Signals"]
        A_sub["AuthService · TokenService\nAuthGuard · RoleGuard\nJWT Interceptor (auto-refresh)\nChart.js · ng2-charts"]
    end

    subgraph Backend["⚙️ Backend — Spring Boot 3.5 · Java 25"]
        direction TB
        SEC["🔒 Security Layer\nSpring Security\nJwtAuthFilter · JwtService\nBCrypt · RBAC"]
        CTRL["📡 Controllers / REST API\nAuthController\nSpringDoc OpenAPI 3"]
        SVC["🧩 Services\nAuthService\nUsuarioDetailsService"]
        DOM["🗄️ Domain\nUsuario · PerfilUsuario\nUsuarioRepository"]
        VALID["✅ Validation\nJakarta Bean Validation"]
        FLY["📦 Flyway Migrations\nV1, V2..."]
    end

    subgraph Data["💾 Dados & Armazenamento"]
        PG[("PostgreSQL 16\n:5432\nportaria DB")]
        RD[("Redis 7\n:6379\nJWT Blacklist\nCache")]
        MIO[("MinIO\n:9000 API\n:9001 Console\nS3-compatible\nImagens/Docs")]
    end

    subgraph Future["🔭 Serviços Futuros"]
        OCR["OCR Service\nFastAPI · Python\nLeitura de Documentos"]
        MIG["Migrador CLI\nJava\nSQLite → PostgreSQL"]
    end

    subgraph DevOps["🐳 DevOps"]
        DC["Docker Compose\nprofile: full"]
        K8S["Kubernetes\n/k8s"]
    end

    A --> |"HTTPS / REST + JWT\n:8080"| SEC
    SEC --> CTRL
    CTRL --> SVC
    SVC --> DOM
    DOM --> |"JPA / Hibernate"| PG
    FLY --> PG
    SEC --> |"Blacklist / Cache"| RD
    SVC --> |"Upload / Download"| MIO

    OCR -.->|"futuro"| Backend
    MIG -.->|"futuro"| PG

    DC -.- Backend
    DC -.- Data
    K8S -.- Backend
    K8S -.- Data

    style Client fill:#1a2b4a,stroke:#4dabf7,color:#e8f4fd
    style Backend fill:#1a3a2a,stroke:#51cf66,color:#d3f9d8
    style Data fill:#3a1a2a,stroke:#f06595,color:#fce8f0
    style Future fill:#2a2a1a,stroke:#fab005,color:#fff3cd
    style DevOps fill:#1a2a3a,stroke:#74c0fc,color:#e7f5ff
```

## Módulos principais

### Backend (`/backend`)

- **Auth** — Spring Security + JWT (access 15 min / refresh 7 dias)
- **API REST** — Controllers + DTOs + validação Jakarta
- **Persistência** — JPA/Hibernate + PostgreSQL via Flyway
- **Cache/Rate-limiting** — Redis
- **Storage** — MinIO (compatível S3)
- **Documentação** — SpringDoc OpenAPI 3 / Swagger UI

### Frontend (`/frontend`)

- Standalone Components + Signals (Angular 19)
- Angular Material M3 (tema claro/escuro via `ThemeService`, persiste no `localStorage`, respeita `prefers-color-scheme`)
- Reactive Forms + HttpClient + interceptors (refresh automático)
- Guards por perfil de acesso
- ng2-charts + Chart.js (gráficos)
- Cypress (E2E) + Jasmine/Karma (unitários)

### Serviços futuros

- **`/ocr-service`** — FastAPI + Python (leitura de documentos)
- **`/migrador`** — CLI Java (SQLite → PostgreSQL)

## CI/CD

### GitHub Actions (`.github/workflows/ci.yml`)

Ativado em push e pull request para `main`.

| Job | Ambiente | O que valida |
|-----|----------|--------------|

| **backend** | Java 25 + PostgreSQL 16 + Redis 7 | `mvnw verify` com perfil `test` |
| **frontend** | Node 24 | `npm install` → `ng lint` → `npm test` (Karma headless) → `ng build --prod` |

> **Nota:** usa `npm install` em vez de `npm ci` porque o lock file (lockfileVersion 3, gerado com npm 11.9.0) tem incompatibilidade de verificação estrita com versões de npm disponíveis no runner.

## Git Workflow

Este projeto adota **GitHub Flow** com **Conventional Commits**.

### Fluxo

1. Criar branch a partir de `main`: `git checkout -b feature/<escopo>/<descricao>`
2. Desenvolver e commitar com mensagens convencionais (`feat`, `fix`, `chore`, etc.)
3. Abrir Pull Request usando o template em `.github/PULL_REQUEST_TEMPLATE.md`
4. CI passa → merge para `main`

### Issues

Use os templates em `.github/ISSUE_TEMPLATE/`:

- **`feature_request.md`** — nova funcionalidade com subtarefas backend/frontend
- **`bug_report.md`** — bug com passos para reproduzir e logs

### Setup inicial do GitHub (labels, milestones, branch protection)

Após `gh auth login`, execute:

```bash
bash .github/setup-github.sh
```

Esse script cria 5 milestones (Fases 1–5), 13 labels e configura branch protection no `main`.
