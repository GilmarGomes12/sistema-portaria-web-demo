# PROMPT — Início da Migração Web do Sistema de Portaria <!-- cspell:ignore Início Migração Portaria -->

> **Como usar:** Copie o bloco abaixo e cole diretamente em uma nova conversa com o GitHub Copilot (modo Agente), Claude, ChatGPT ou qualquer assistente de código. Ele contém todo o contexto necessário para iniciar a Fase 0 e a Fase 1 da migração.
---
Você é um engenheiro de software sênior responsável por criar do zero a versão web
do Sistema de Portaria, migrand# PROMPT — Início da Migração Web do Sistema de Portaria

> **Como usar:** Copie o bloco abaixo e cole diretamente em uma nova conversa com o GitHub Copilot (modo Agente), Claude, ChatGPT ou qualquer assistente de código. Ele contém todo o contexto necessário para iniciar a Fase 0 e a Fase 1 da migração.
---
Você é um engenheiro de software sênior responsável por criar do zero a versão web
do Sistema de Portaria, migrando uma aplicação Java Swing/SQLite desktop para uma
plataforma web moderna, escalável e segura.

## CONTEXTO DO SISTEMA ATUAL (Desktop v1.7.0)

O sistema desktop é uma aplicação Java 21 + Swing + SQLite com arquitetura MVC-S
(Model-View-Controller-Service) + DAO + SOLID. Ele gerencia portaria de condomínios
com os seguintes módulos:

1. Moradores (CRUD + veículos + ocupantes + animais)
2. Visitantes (entrada/saída + perfis frequentes)
3. Encomendas (recebimento, notificação WhatsApp via wa.me, relatório PDF, retirada)
4. Ocorrências (registro + até 10 fotos por ocorrência, validadas por magic bytes)
5. Prestadores de Serviço (6 categorias, limpeza automática, perfis permanentes)
6. Agendamentos (reserva de áreas comuns, termo de responsabilidade via WhatsApp)
7. Relatórios (frequência, visitas, encomendas em PDF)
8. Usuários (CRUD com perfis: ADMIN, SINDICO, PORTEIRO)
9. Detecção de Placas (Tesseract OCR + OpenCV + Python)
10. Ex-Moradores (consulta e relatório histórico)

Banco de dados SQLite com as tabelas:
usuarios, morador, veiculos, ocupantes, visitantes, perfil_visitante,
encomendas, notificacoes, ocorrencias, anexos_ocorrencias, prestadores,
perfil_prestador, configuracao_limpeza_prestadores, agendamentos,
notificacoes_agendamento, lista_convidados_agendamento,
termo_responsabilidade_agendamento, ex_moradores, documentos_agendamento

## STACK TECNOLÓGICA DEFINIDA

### Backend

- Java 21 LTS
- Spring Boot 3.4
- Spring Data JPA + Hibernate
- Spring Security + JWT (access token 15min + refresh token 7 dias)
- PostgreSQL 16 (migração de SQLite)
- Flyway (migrações de schema)
- Redis (cache, blacklist de tokens, rate limiting)
- MinIO / AWS S3 (substituindo BLOB do SQLite para imagens)
- SpringDoc OpenAPI 3 (Swagger UI)
- Jakarta Bean Validation
- SLF4J + Logback
- JUnit 5 + Mockito + Testcontainers
- Maven

### Frontend

- Angular 17+ (Standalone Components, signals)
- TypeScript (first-class, obrigatório, strict mode)
- Angular Material 17+ (UI components enterprise)
- Angular CDK (componentes base e drag-and-drop)
- RxJS 7+ (estado reativo, WebSocket, streams)
- Angular Reactive Forms (formulários complexos com tipagem)
- Angular HttpClient + interceptors (cliente HTTP com refresh automático)
- Angular Router com guards (proteção de rotas por perfil)
- NgRx (opcional, apenas se estado global crescer) ou BehaviorSubject/Signal
- ng2-charts / ngx-charts (gráficos — wrapper Angular de Chart.js)
- date-fns (datas)
- Jasmine + Karma (testes unitários) + Cypress (E2E)

### Microsserviço OCR (futuro)

- Python 3.12 + FastAPI
- Tesseract 5 + pytesseract + OpenCV

### Infraestrutura

- Docker + Docker Compose (desenvolvimento)
- Kubernetes (produção)
- GitHub Actions (CI/CD)
- Nginx (reverse proxy)

## ARQUITETURA DO BACKEND

Organização por domínios (DDD):

com.ghg.portaria/
├── config/           # Spring, Security, CORS, Swagger
├── domain/
│   ├── auth/         # JWT, login, refresh, logout
│   ├── morador/      # Entity, Repository, Service, Controller, DTOs
│   ├── visitante/
│   ├── encomenda/
│   ├── ocorrencia/
│   ├── prestador/
│   ├── agendamento/
│   └── usuario/
├── shared/
│   ├── exception/    # GlobalExceptionHandler + ProblemDetail
│   ├── audit/        # @CreatedAt, @UpdatedAt, @CreatedBy
│   ├── pagination/   # PageResponse padronizado
│   └── validation/   # Validators customizados
├── infra/
│   ├── security/     # JwtFilter, SecurityConfig
│   ├── storage/      # MinioStorageService
│   └── notification/ # WhatsAppService, EmailService
└── PortariaApplication.java

Cada domínio segue o padrão:

- {Entidade}.java (JPA Entity com auditoria)
- {Entidade}Repository.java (Spring Data JPA)
- {Entidade}Service.java (regras de negócio)
- {Entidade}Controller.java (REST endpoints versionados em /api/v1/)
- dto/{Entidade}Request.java (entrada, validado com Bean Validation)
- dto/{Entidade}Response.java (saída, sem campos sensíveis)

## DECISÕES ARQUITETURAIS MANDATÓRIAS

1. Multi-tenancy: cada condomínio é um tenant. Toda entity tem `condominio_id UUID`.
   O tenant é extraído do JWT em cada request via Hibernate Filter automático.
2. IDs são UUID (gen_random_uuid()), nunca AUTO_INCREMENT inteiro.
3. Soft-delete em todas as entidades principais (campo `ativo BOOLEAN`).
4. Auditoria obrigatória: `criado_em TIMESTAMPTZ`, `atualizado_em TIMESTAMPTZ`,
   `criado_por UUID` em todas as tabelas.
5. Datas sempre TIMESTAMPTZ no PostgreSQL (ISO 8601 / UTC no JSON da API).
6. Imagens não ficam em BLOB no banco. Vão para MinIO. O banco guarda apenas URL.
7. Senhas com BCrypt custo 12.
8. Rate limiting de autenticação via Redis: máx 10 tentativas/min por IP.
9. Validação de upload por magic bytes (não confiar na extensão):
   JPEG: FF D8 | PNG: 89 50 4E 47 | GIF: 47 49 46 38
10. Todas as respostas de erro seguem RFC 9457 (ProblemDetail).
11. CORS configurado explicitamente (sem wildcard em produção).
12. Headers de segurança obrigatórios: HSTS, CSP, X-Frame-Options, X-Content-Type-Options.

## SEGURANÇA (OWASP Top 10)

- A01 Broken Access Control: @PreAuthorize em todos os endpoints sensíveis
- A02 Cryptographic Failures: HTTPS obrigatório, BCrypt, JWT assinado com RS256
- A03 Injection: Spring Data JPA parametrizado, sem SQL nativo crú
- A07 Auth Failures: Refresh rotation, rate limiting, blacklist Redis
- A08 Data Integrity: Validação magic bytes em todo upload

## MODELO DE DADOS PRINCIPAL (PostgreSQL)

```sql
-- Tenant raiz
CREATE TABLE condominios (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    nome        VARCHAR(255) NOT NULL,
    cnpj        VARCHAR(18),
    ativo       BOOLEAN DEFAULT true,
    criado_em   TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP
);

-- Usuários do sistema
CREATE TABLE usuarios (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    condominio_id   UUID NOT NULL REFERENCES condominios(id),
    nome            VARCHAR(255) NOT NULL,
    email           VARCHAR(255) NOT NULL UNIQUE,
    senha_hash      VARCHAR(255) NOT NULL,
    perfil          VARCHAR(50) NOT NULL CHECK (perfil IN ('ADMIN','SINDICO','PORTEIRO','MORADOR')),
    ativo           BOOLEAN DEFAULT true,
    criado_em       TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP,
    atualizado_em   TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP
);

-- Moradores
CREATE TABLE moradores (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    condominio_id   UUID NOT NULL REFERENCES condominios(id),
    nome            VARCHAR(255) NOT NULL,
    bloco           VARCHAR(10),
    apartamento     VARCHAR(10) NOT NULL,
    telefone        VARCHAR(20),
    email           VARCHAR(255),
    possui_animais  BOOLEAN,
    ativo           BOOLEAN DEFAULT true,
    data_entrada    DATE,
    observacoes     TEXT,
    criado_em       TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP,
    atualizado_em   TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP
);

-- Visitantes
CREATE TABLE visitantes (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    condominio_id       UUID NOT NULL REFERENCES condominios(id),
    nome                VARCHAR(255) NOT NULL,
    documento           VARCHAR(30),
    motivo_visita       VARCHAR(100),
    morador_id          UUID REFERENCES moradores(id),
    data_hora_entrada   TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    data_hora_saida     TIMESTAMPTZ,
    observacoes         TEXT,
    criado_em           TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP
);

-- Encomendas
CREATE TABLE encomendas (
    id                      UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    condominio_id           UUID NOT NULL REFERENCES condominios(id),
    protocolo               VARCHAR(30) UNIQUE NOT NULL,
    nome_destinatario       VARCHAR(255) NOT NULL,
    morador_id              UUID REFERENCES moradores(id),
    tipo_encomenda          VARCHAR(100),
    remetente               VARCHAR(255),
    codigo_rastreio         VARCHAR(50),
    data_hora_recebimento   TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    quem_retirou            VARCHAR(255),
    data_hora_retirada      TIMESTAMPTZ,
    notificacao_enviada     BOOLEAN DEFAULT false,
    observacoes             TEXT
);

-- Ocorrências
CREATE TABLE ocorrencias (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    condominio_id       UUID NOT NULL REFERENCES condominios(id),
    numero_protocolo    VARCHAR(30) UNIQUE NOT NULL,
    tipo                VARCHAR(100) NOT NULL,
    descricao           TEXT NOT NULL,
    data_hora           TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    registrado_por      UUID REFERENCES usuarios(id),
    status              VARCHAR(50) DEFAULT 'ABERTA' CHECK (status IN ('ABERTA','EM_ANDAMENTO','RESOLVIDA')),
    resolvida_em        TIMESTAMPTZ,
    criado_em           TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP
);

-- Anexos de ocorrências (URL no MinIO, não BLOB)
CREATE TABLE anexos_ocorrencias (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    ocorrencia_id   UUID NOT NULL REFERENCES ocorrencias(id) ON DELETE CASCADE,
    nome_arquivo    VARCHAR(255) NOT NULL,
    tipo_mime       VARCHAR(50) NOT NULL,
    url_arquivo     VARCHAR(500) NOT NULL,
    tamanho_bytes   BIGINT NOT NULL,
    descricao       TEXT,
    ordem_exibicao  INTEGER DEFAULT 1,
    criado_em       TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP
);

-- Agendamentos
CREATE TABLE agendamentos (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    condominio_id       UUID NOT NULL REFERENCES condominios(id),
    codigo              VARCHAR(20) UNIQUE NOT NULL,
    morador_id          UUID NOT NULL REFERENCES moradores(id),
    local_reserva       VARCHAR(100) NOT NULL,
    data_reserva        DATE NOT NULL,
    periodo             VARCHAR(50) NOT NULL,
    telefone_contato    VARCHAR(20),
    email_contato       VARCHAR(255),
    status              VARCHAR(50) DEFAULT 'PENDENTE',
    observacoes         TEXT,
    criado_em           TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP
);

-- Prestadores
CREATE TABLE prestadores (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    condominio_id       UUID NOT NULL REFERENCES condominios(id),
    nome_prestador      VARCHAR(255) NOT NULL,
    nome_empresa        VARCHAR(255),
    documento           VARCHAR(30) NOT NULL,
    telefone            VARCHAR(20),
    categoria           VARCHAR(50),
    servico             VARCHAR(255),
    morador_id          UUID REFERENCES moradores(id),
    data_hora_entrada   TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    data_hora_saida     TIMESTAMPTZ,
    quem_autorizou      VARCHAR(255),
    observacoes         TEXT,
    criado_em           TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP
);

## DOCKER COMPOSE (desenvolvimento local)
```yaml
version: '3.8'
services:
  postgres:
    image: postgres:16-alpine
    environment:
      POSTGRES_DB: portaria_dev
      POSTGRES_USER: portaria
      POSTGRES_PASSWORD: portaria123
    ports: ["5432:5432"]
    volumes: [postgres_data:/var/lib/postgresql/data]

  redis:
    image: redis:7-alpine
    ports: ["6379:6379"]

  minio:
    image: minio/minio
    command: server /data --console-address ":9001"
    environment:
      MINIO_ROOT_USER: admin
      MINIO_ROOT_PASSWORD: admin12345
    ports: ["9000:9000", "9001:9001"]
    volumes: [minio_data:/data]

volumes:
  postgres_data:
  minio_data:

portaria-web/                   (monorepo)
├── backend/                    (Spring Boot 3.4, Maven)
├── frontend/                   (Angular 17+, TypeScript)
├── ocr-service/                (FastAPI + Python — fase futura)
├── migrador/                   (CLI Java para migrar SQLite → PostgreSQL)
├── k8s/                        (manifests Kubernetes)
├── docker-compose.yml
└── .github/workflows/ci.yml
---

## SUA TAREFA AGORA (FASE 0 + FASE 1)

Execute as seguintes etapas em ordem, gerando todos os arquivos necessários:

### ETAPA 1 — Estrutura do Monorepo

Crie a estrutura completa de diretórios do monorepo `portaria-web/` conforme
definido acima, incluindo `.gitignore`, `README.md` raiz e `docker-compose.yml`
com os serviços postgres, redis e minio prontos para `docker compose up`.

### ETAPA 2 — Projeto Spring Boot (backend/)

Gere o projeto Spring Boot 3.4 com Maven, incluindo:

- `pom.xml` com todas as dependências: spring-boot-starter-web,
  spring-boot-starter-data-jpa, spring-boot-starter-security,
  spring-boot-starter-validation, spring-boot-starter-data-redis,
  spring-boot-starter-actuator, springdoc-openapi-starter-webmvc-ui,
  flyway-core, postgresql, jjwt-api + jjwt-impl + jjwt-jackson,
  lombok, mapstruct, testcontainers, spring-security-test
- `application.yml` e `application-dev.yml` com configurações base
- `PortariaApplication.java`
- Estrutura de pacotes completa (config, domain, shared, infra)

### ETAPA 3 — Configuração de Segurança

Implemente:

- `SecurityConfig.java`: CORS, CSRF desabilitado para API, filtros JWT, regras RBAC
- `JwtService.java`: geração e validação de tokens (RS256 ou HS256)
- `JwtAuthenticationFilter.java`: filtro que extrai token do header Authorization
- `UserDetailsServiceImpl.java`: carrega usuário do PostgreSQL
- `SecurityHeaders.java` ou via SecurityConfig: HSTS, CSP, X-Frame-Options

### ETAPA 4 — Flyway: Migration V1

Crie `src/main/resources/db/migration/V1__schema_inicial.sql` com todas as
tabelas do modelo de dados definido acima, incluindo índices de performance:

- idx_moradores_condominio
- idx_visitantes_condominio_data
- idx_encomendas_condominio_status
- idx_ocorrencias_condominio_status
- idx_prestadores_condominio_data
- idx_agendamentos_condominio_data

### ETAPA 5 — Módulo de Autenticação (domain/auth)

Implemente o módulo completo de autenticação:

- `Usuario.java` (JPA Entity)
- `UsuarioRepository.java`
- `AuthService.java`: login, refresh token (com Redis blacklist), logout
- `AuthController.java`: POST /api/v1/auth/login, /refresh, /logout, /me
- `LoginRequest.java` + `LoginResponse.java` (access_token, refresh_token, perfil, nome)
- Tratamento de erro: credenciais inválidas → 401, token expirado → 401, sem permissão → 403
- Rate limiting: 10 tentativas de login por IP por minuto via Redis
- Testes: AuthControllerTest com MockMvc + @Testcontainers (PostgreSQL + Redis reais)

### ETAPA 6 — GlobalExceptionHandler

Implemente `GlobalExceptionHandler.java` usando @RestControllerAdvice com respostas
no formato RFC 9457 (ProblemDetail) para:

- MethodArgumentNotValidException → 400 com lista de erros de validação
- EntityNotFoundException → 404
- AccessDeniedException → 403
- AuthenticationException → 401
- ConstraintViolationException → 409
- Exception genérica → 500 sem vazar stacktrace

### ETAPA 7 — Projeto Angular (frontend/)

Gere o projeto Angular 17+ usando Angular CLI (`ng new portaria-frontend --standalone --routing --style=scss`), incluindo:

Estrutura de módulos/domínios:

src/app/
├── core/
│   ├── auth/           # AuthService, JwtInterceptor, AuthGuard
│   ├── interceptors/   # ErrorInterceptor, LoadingInterceptor
│   └── models/         # Interfaces TypeScript de todos os DTOs
├── shared/
│   ├── components/     # Componentes reutilizáveis (tabela, modal, loading)
│   ├── directives/     # Diretivas customizadas
│   └── pipes/          # Pipes de formatação (data BR, CPF, telefone)
├── features/
│   ├── auth/           # LoginComponent, ForgotPasswordComponent
│   ├── dashboard/      # DashboardComponent com KPIs
│   ├── moradores/      # ListaComponent, FormComponent, DetalheComponent
│   ├── visitantes/
│   ├── encomendas/
│   ├── ocorrencias/
│   ├── prestadores/
│   ├── agendamentos/
│   ├── relatorios/
│   └── usuarios/
└── layout/
    ├── sidebar/        # SidebarComponent com navegação por perfil
    └── navbar/         # NavbarComponent com usuário logado e logout

Arquivos obrigatórios:

- `package.json` com @angular/core 17+, @angular/material 17+, @angular/cdk,
  rxjs 7+, ng2-charts, date-fns, cypress
- `angular.json` configurado com proxy para backend (port 8080)
- `proxy.conf.json`: redireciona /api/* → http://localhost:8080
- `environment.ts` e `environment.prod.ts` com apiUrl
- `AppComponent` raiz com RouterOutlet
- `AuthService`: login(), logout(), refreshToken(), getToken(), isLoggedIn()
  — armazena tokens em HttpOnly cookie (produção) ou localStorage (dev)
- `JwtInterceptor`: adiciona Authorization header e faz refresh automático em 401
- `AuthGuard` e `RoleGuard`: protege rotas por perfil (canActivate)
- `LoginComponent`: Reactive Form com validação, consumindo AuthService
- `SidebarComponent`: links por perfil (PORTEIRO vê menos que ADMIN)
- `NavbarComponent`: nome do usuário + botão logout
- Rota raiz redireciona para /dashboard se autenticado, senão para /login
- Todos os services usam HttpClient com tipagem completa (sem `any`)
- Material Theme customizado com cores do sistema (azul corporativo)

### CRITÉRIOS DE ACEITE

Ao final desta Fase 0+1, deve ser possível:

1. Executar `docker compose up` e subir postgres + redis + minio
2. Executar `mvn spring-boot:run` e acessar o Swagger em
   http://localhost:8080/swagger-ui.html
3. Fazer POST /api/v1/auth/login e receber access_token + refresh_token
4. Acessar http://localhost:4200 e ver a tela de login
5. Fazer login com admin@portaria.com / Admin@123 e ver o dashboard com layout Angular Material
6. Todos os testes unitários e de integração passando com `mvn test`

### OBSERVAÇÕES IMPORTANTES

- Gere código de produção real, não exemplos simplificados
- Aplique as decisões arquiteturais mandatórias descritas acima em TODO o código
- Use Lombok (@Data, @Builder, @RequiredArgsConstructor) para reduzir boilerplate
- Use Records Java para DTOs imutáveis sempre que possível
- Use Virtual Threads (Java 21) no Spring Boot: `spring.threads.virtual.enabled=true`
- Frontend Angular deve ser 100% em TypeScript strict mode (`"strict": true` no tsconfig), sem `any`
- Use Standalone Components (sem NgModule onde possível) — padrão Angular 17+
- Use Signals do Angular para estado local reativo (substituem BehaviorSubject simples)
- Use inject() function em vez de constructor injection onde aplicável
- Nenhuma senha, token ou segredo deve ser hardcoded (use environment.ts)
- Documente cada endpoint com @Operation e @ApiResponse do Springdoc

Comece pela ETAPA 1 e avance sequencialmente, confirmando cada etapa antes de prosseguir.

# PROMPT — Início da Migração Web do Sistema de Portaria

> **Como usar:** Copie o bloco abaixo e cole diretamente em uma nova conversa com o GitHub Copilot (modo Agente), Claude, ChatGPT ou qualquer assistente de código. Ele contém todo o contexto necessário para iniciar a Fase 0 e a Fase 1 da migração.
---
Você é um engenheiro de software sênior responsável por criar do zero a versão web
do Sistema de Portaria, migrando uma aplicação Java Swing/SQLite desktop para uma
plataforma web moderna, escalável e segura.

## CONTEXTO DO SISTEMA ATUAL (Desktop v1.7.0)

O sistema desktop é uma aplicação Java 21 + Swing + SQLite com arquitetura MVC-S
(Model-View-Controller-Service) + DAO + SOLID. Ele gerencia portaria de condomínios
com os seguintes módulos:

1. Moradores (CRUD + veículos + ocupantes + animais)
2. Visitantes (entrada/saída + perfis frequentes)
3. Encomendas (recebimento, notificação WhatsApp via wa.me, relatório PDF, retirada)
4. Ocorrências (registro + até 10 fotos por ocorrência, validadas por magic bytes)
5. Prestadores de Serviço (6 categorias, limpeza automática, perfis permanentes)
6. Agendamentos (reserva de áreas comuns, termo de responsabilidade via WhatsApp)
7. Relatórios (frequência, visitas, encomendas em PDF)
8. Usuários (CRUD com perfis: ADMIN, SINDICO, PORTEIRO)
9. Detecção de Placas (Tesseract OCR + OpenCV + Python)
10. Ex-Moradores (consulta e relatório histórico)

Banco de dados SQLite com as tabelas:
usuarios, morador, veiculos, ocupantes, visitantes, perfil_visitante,
encomendas, notificacoes, ocorrencias, anexos_ocorrencias, prestadores,
perfil_prestador, configuracao_limpeza_prestadores, agendamentos,
notificacoes_agendamento, lista_convidados_agendamento,
termo_responsabilidade_agendamento, ex_moradores, documentos_agendamento

## STACK TECNOLÓGICA DEFINIDA

### Backend

- Java 21 LTS
- Spring Boot 3.4
- Spring Data JPA + Hibernate
- Spring Security + JWT (access token 15min + refresh token 7 dias)
- PostgreSQL 16 (migração de SQLite)
- Flyway (migrações de schema)
- Redis (cache, blacklist de tokens, rate limiting)
- MinIO / AWS S3 (substituindo BLOB do SQLite para imagens)
- SpringDoc OpenAPI 3 (Swagger UI)
- Jakarta Bean Validation
- SLF4J + Logback
- JUnit 5 + Mockito + Testcontainers
- Maven

### Frontend

- Angular 17+ (Standalone Components, signals)
- TypeScript (first-class, obrigatório, strict mode)
- Angular Material 17+ (UI components enterprise)
- Angular CDK (componentes base e drag-and-drop)
- RxJS 7+ (estado reativo, WebSocket, streams)
- Angular Reactive Forms (formulários complexos com tipagem)
- Angular HttpClient + interceptors (cliente HTTP com refresh automático)
- Angular Router com guards (proteção de rotas por perfil)
- NgRx (opcional, apenas se estado global crescer) ou BehaviorSubject/Signal
- ng2-charts / ngx-charts (gráficos — wrapper Angular de Chart.js)
- date-fns (datas)
- Jasmine + Karma (testes unitários) + Cypress (E2E)

### Microsserviço OCR (futuro)

- Python 3.12 + FastAPI
- Tesseract 5 + pytesseract + OpenCV

### Infraestrutura

- Docker + Docker Compose (desenvolvimento)
- Kubernetes (produção)
- GitHub Actions (CI/CD)
- Nginx (reverse proxy)

## ARQUITETURA DO BACKEND

Organização por domínios (DDD):

com.ghg.portaria/
├── config/           # Spring, Security, CORS, Swagger
├── domain/
│   ├── auth/         # JWT, login, refresh, logout
│   ├── morador/      # Entity, Repository, Service, Controller, DTOs
│   ├── visitante/
│   ├── encomenda/
│   ├── ocorrencia/
│   ├── prestador/
│   ├── agendamento/
│   └── usuario/
├── shared/
│   ├── exception/    # GlobalExceptionHandler + ProblemDetail
│   ├── audit/        # @CreatedAt, @UpdatedAt, @CreatedBy
│   ├── pagination/   # PageResponse<T> padronizado
│   └── validation/   # Validators customizados
├── infra/
│   ├── security/     # JwtFilter, SecurityConfig
│   ├── storage/      # MinioStorageService
│   └── notification/ # WhatsAppService, EmailService
└── PortariaApplication.java

Cada domínio segue o padrão:

- {Entidade}.java (JPA Entity com auditoria)
- {Entidade}Repository.java (Spring Data JPA)
- {Entidade}Service.java (regras de negócio)
- {Entidade}Controller.java (REST endpoints versionados em /api/v1/)
- dto/{Entidade}Request.java (entrada, validado com Bean Validation)
- dto/{Entidade}Response.java (saída, sem campos sensíveis)

## DECISÕES ARQUITETURAIS MANDATÓRIAS

1. Multi-tenancy: cada condomínio é um tenant. Toda entity tem `condominio_id UUID`.
   O tenant é extraído do JWT em cada request via Hibernate Filter automático.
2. IDs são UUID (gen_random_uuid()), nunca AUTO_INCREMENT inteiro.
3. Soft-delete em todas as entidades principais (campo `ativo BOOLEAN`).
4. Auditoria obrigatória: `criado_em TIMESTAMPTZ`, `atualizado_em TIMESTAMPTZ`,
   `criado_por UUID` em todas as tabelas.
5. Datas sempre TIMESTAMPTZ no PostgreSQL (ISO 8601 / UTC no JSON da API).
6. Imagens não ficam em BLOB no banco. Vão para MinIO. O banco guarda apenas URL.
7. Senhas com BCrypt custo 12.
8. Rate limiting de autenticação via Redis: máx 10 tentativas/min por IP.
9. Validação de upload por magic bytes (não confiar na extensão):
   JPEG: FF D8 | PNG: 89 50 4E 47 | GIF: 47 49 46 38
10. Todas as respostas de erro seguem RFC 9457 (ProblemDetail).
11. CORS configurado explicitamente (sem wildcard em produção).
12. Headers de segurança obrigatórios: HSTS, CSP, X-Frame-Options, X-Content-Type-Options.

## SEGURANÇA (OWASP Top 10)

- A01 Broken Access Control: @PreAuthorize em todos os endpoints sensíveis
- A02 Cryptographic Failures: HTTPS obrigatório, BCrypt, JWT assinado com RS256
- A03 Injection: Spring Data JPA parametrizado, sem SQL nativo crú
- A07 Auth Failures: Refresh rotation, rate limiting, blacklist Redis
- A08 Data Integrity: Validação magic bytes em todo upload

## MODELO DE DADOS PRINCIPAL (PostgreSQL)
```sql
-- Tenant raiz
CREATE TABLE condominios (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    nome        VARCHAR(255) NOT NULL,
    cnpj        VARCHAR(18),
    ativo       BOOLEAN DEFAULT true,
    criado_em   TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP
);
-- Usuários do sistema
CREATE TABLE usuarios (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    condominio_id   UUID NOT NULL REFERENCES condominios(id),
    nome            VARCHAR(255) NOT NULL,
    email           VARCHAR(255) NOT NULL UNIQUE,
    senha_hash      VARCHAR(255) NOT NULL,
    perfil          VARCHAR(50) NOT NULL CHECK (perfil IN ('ADMIN','SINDICO','PORTEIRO','MORADOR')),
    ativo           BOOLEAN DEFAULT true,
    criado_em       TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP,
    atualizado_em   TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP
);

-- Moradores
CREATE TABLE moradores (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    condominio_id   UUID NOT NULL REFERENCES condominios(id),
    nome            VARCHAR(255) NOT NULL,
    bloco           VARCHAR(10),
    apartamento     VARCHAR(10) NOT NULL,
    telefone        VARCHAR(20),
    email           VARCHAR(255),
    possui_animais  BOOLEAN,
    ativo           BOOLEAN DEFAULT true,
    data_entrada    DATE,
    observacoes     TEXT,
    criado_em       TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP,
    atualizado_em   TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP
);

-- Visitantes
CREATE TABLE visitantes (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    condominio_id       UUID NOT NULL REFERENCES condominios(id),
    nome                VARCHAR(255) NOT NULL,
    documento           VARCHAR(30),
    motivo_visita       VARCHAR(100),
    morador_id          UUID REFERENCES moradores(id),
    data_hora_entrada   TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    data_hora_saida     TIMESTAMPTZ,
    observacoes         TEXT,
    criado_em           TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP
);

-- Encomendas
CREATE TABLE encomendas (
    id                      UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    condominio_id           UUID NOT NULL REFERENCES condominios(id),
    protocolo               VARCHAR(30) UNIQUE NOT NULL,
    nome_destinatario       VARCHAR(255) NOT NULL,
    morador_id              UUID REFERENCES moradores(id),
    tipo_encomenda          VARCHAR(100),
    remetente               VARCHAR(255),
    codigo_rastreio         VARCHAR(50),
    data_hora_recebimento   TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    quem_retirou            VARCHAR(255),
    data_hora_retirada      TIMESTAMPTZ,
    notificacao_enviada     BOOLEAN DEFAULT false,
    observacoes             TEXT
);

-- Ocorrências
CREATE TABLE ocorrencias (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    condominio_id       UUID NOT NULL REFERENCES condominios(id),
    numero_protocolo    VARCHAR(30) UNIQUE NOT NULL,
    tipo                VARCHAR(100) NOT NULL,
    descricao           TEXT NOT NULL,
    data_hora           TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    registrado_por      UUID REFERENCES usuarios(id),
    status              VARCHAR(50) DEFAULT 'ABERTA' CHECK (status IN ('ABERTA','EM_ANDAMENTO','RESOLVIDA')),
    resolvida_em        TIMESTAMPTZ,
    criado_em           TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP
);

-- Anexos de ocorrências (URL no MinIO, não BLOB)
CREATE TABLE anexos_ocorrencias (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    ocorrencia_id   UUID NOT NULL REFERENCES ocorrencias(id) ON DELETE CASCADE,
    nome_arquivo    VARCHAR(255) NOT NULL,
    tipo_mime       VARCHAR(50) NOT NULL,
    url_arquivo     VARCHAR(500) NOT NULL,
    tamanho_bytes   BIGINT NOT NULL,
    descricao       TEXT,
    ordem_exibicao  INTEGER DEFAULT 1,
    criado_em       TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP
);

-- Agendamentos
CREATE TABLE agendamentos (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    condominio_id       UUID NOT NULL REFERENCES condominios(id),
    codigo              VARCHAR(20) UNIQUE NOT NULL,
    morador_id          UUID NOT NULL REFERENCES moradores(id),
    local_reserva       VARCHAR(100) NOT NULL,
    data_reserva        DATE NOT NULL,
    periodo             VARCHAR(50) NOT NULL,
    telefone_contato    VARCHAR(20),
    email_contato       VARCHAR(255),
    status              VARCHAR(50) DEFAULT 'PENDENTE',
    observacoes         TEXT,
    criado_em           TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP
);

-- Prestadores
CREATE TABLE prestadores (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    condominio_id       UUID NOT NULL REFERENCES condominios(id),
    nome_prestador      VARCHAR(255) NOT NULL,
    nome_empresa        VARCHAR(255),
    documento           VARCHAR(30) NOT NULL,
    telefone            VARCHAR(20),
    categoria           VARCHAR(50),
    servico             VARCHAR(255),
    morador_id          UUID REFERENCES moradores(id),
    data_hora_entrada   TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    data_hora_saida     TIMESTAMPTZ,
    quem_autorizou      VARCHAR(255),
    observacoes         TEXT,
    criado_em           TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP
);

## DOCKER COMPOSE (desenvolvimento local)

```yaml
version: '3.8'
services:
  postgres:
    image: postgres:16-alpine
    environment:
      POSTGRES_DB: portaria_dev
      POSTGRES_USER: portaria
      POSTGRES_PASSWORD: portaria123
    ports: ["5432:5432"]
    volumes: [postgres_data:/var/lib/postgresql/data]

  redis:
    image: redis:7-alpine
    ports: ["6379:6379"]

  minio:
    image: minio/minio
    command: server /data --console-address ":9001"
    environment:
      MINIO_ROOT_USER: admin
      MINIO_ROOT_PASSWORD: admin12345
    ports: ["9000:9000", "9001:9001"]
    volumes: [minio_data:/data]

volumes:
  postgres_data:
  minio_data:

## ESTRUTURA DE REPOSITÓRIO

portaria-web/                   (monorepo)
├── backend/                    (Spring Boot 3.4, Maven)
├── frontend/                   (Angular 17+, TypeScript)
├── ocr-service/                (FastAPI + Python — fase futura)
├── migrador/                   (CLI Java para migrar SQLite → PostgreSQL)
├── k8s/                        (manifests Kubernetes)
├── docker-compose.yml
└── .github/workflows/ci.yml
---
## SUA TAREFA AGORA (FASE 0 + FASE 1)
Execute as seguintes etapas em ordem, gerando todos os arquivos necessários:

### ETAPA 1 — Estrutura do Monorepo
Crie a estrutura completa de diretórios do monorepo `portaria-web/` conforme
definido acima, incluindo `.gitignore`, `README.md` raiz e `docker-compose.yml`
com os serviços postgres, redis e minio prontos para `docker compose up`.

### ETAPA 2 — Projeto Spring Boot (backend/)
Gere o projeto Spring Boot 3.4 com Maven, incluindo:
- `pom.xml` com todas as dependências: spring-boot-starter-web,
  spring-boot-starter-data-jpa, spring-boot-starter-security,
  spring-boot-starter-validation, spring-boot-starter-data-redis,
  spring-boot-starter-actuator, springdoc-openapi-starter-webmvc-ui,
  flyway-core, postgresql, jjwt-api + jjwt-impl + jjwt-jackson,
  lombok, mapstruct, testcontainers, spring-security-test
- `application.yml` e `application-dev.yml` com configurações base
- `PortariaApplication.java`
- Estrutura de pacotes completa (config, domain, shared, infra)

### ETAPA 3 — Configuração de Segurança

Implemente:

- `SecurityConfig.java`: CORS, CSRF desabilitado para API, filtros JWT, regras RBAC
- `JwtService.java`: geração e validação de tokens (RS256 ou HS256)
- `JwtAuthenticationFilter.java`: filtro que extrai token do header Authorization
- `UserDetailsServiceImpl.java`: carrega usuário do PostgreSQL
- `SecurityHeaders.java` ou via SecurityConfig: HSTS, CSP, X-Frame-Options

### ETAPA 4 — Flyway: Migration V1

Crie `src/main/resources/db/migration/V1__schema_inicial.sql` com todas as
tabelas do modelo de dados definido acima, incluindo índices de performance:

- idx_moradores_condominio
- idx_visitantes_condominio_data
- idx_encomendas_condominio_status
- idx_ocorrencias_condominio_status
- idx_prestadores_condominio_data
- idx_agendamentos_condominio_data

### ETAPA 5 — Módulo de Autenticação (domain/auth)
Implemente o módulo completo de autenticação:
- `Usuario.java` (JPA Entity)
- `UsuarioRepository.java`
- `AuthService.java`: login, refresh token (com Redis blacklist), logout
- `AuthController.java`: POST /api/v1/auth/login, /refresh, /logout, /me
- `LoginRequest.java` + `LoginResponse.java` (access_token, refresh_token, perfil, nome)
- Tratamento de erro: credenciais inválidas → 401, token expirado → 401, sem permissão → 403
- Rate limiting: 10 tentativas de login por IP por minuto via Redis
- Testes: AuthControllerTest com MockMvc + @Testcontainers (PostgreSQL + Redis reais)

### ETAPA 6 — GlobalExceptionHandler

Implemente `GlobalExceptionHandler.java` usando @RestControllerAdvice com respostas
no formato RFC 9457 (ProblemDetail) para:

- MethodArgumentNotValidException → 400 com lista de erros de validação
- EntityNotFoundException → 404
- AccessDeniedException → 403
- AuthenticationException → 401
- ConstraintViolationException → 409
- Exception genérica → 500 sem vazar stacktrace

### ETAPA 7 — Projeto Angular (frontend/)

Gere o projeto Angular 17+ usando Angular CLI (`ng new portaria-frontend --standalone --routing --style=scss`), incluindo:

Estrutura de módulos/domínios:
src/app/
├── core/
│   ├── auth/           # AuthService, JwtInterceptor, AuthGuard
│   ├── interceptors/   # ErrorInterceptor, LoadingInterceptor
│   └── models/         # Interfaces TypeScript de todos os DTOs
├── shared/
│   ├── components/     # Componentes reutilizáveis (tabela, modal, loading)
│   ├── directives/     # Diretivas customizadas
│   └── pipes/          # Pipes de formatação (data BR, CPF, telefone)
├── features/
│   ├── auth/           # LoginComponent, ForgotPasswordComponent
│   ├── dashboard/      # DashboardComponent com KPIs
│   ├── moradores/      # ListaComponent, FormComponent, DetalheComponent
│   ├── visitantes/
│   ├── encomendas/
│   ├── ocorrencias/
│   ├── prestadores/
│   ├── agendamentos/
│   ├── relatorios/
│   └── usuarios/
└── layout/
    ├── sidebar/        # SidebarComponent com navegação por perfil
    └── navbar/         # NavbarComponent com usuário logado e logout

Arquivos obrigatórios:

- `package.json` com @angular/core 17+, @angular/material 17+, @angular/cdk,
  rxjs 7+, ng2-charts, date-fns, cypress
- `angular.json` configurado com proxy para backend (port 8080)
- `proxy.conf.json`: redireciona /api/* → http://localhost:8080
- `environment.ts` e `environment.prod.ts` com apiUrl
- `AppComponent` raiz com RouterOutlet
- `AuthService`: login(), logout(), refreshToken(), getToken(), isLoggedIn()
  — armazena tokens em HttpOnly cookie (produção) ou localStorage (dev)
- `JwtInterceptor`: adiciona Authorization header e faz refresh automático em 401
- `AuthGuard` e `RoleGuard`: protege rotas por perfil (canActivate)
- `LoginComponent`: Reactive Form com validação, consumindo AuthService
- `SidebarComponent`: links por perfil (PORTEIRO vê menos que ADMIN)
- `NavbarComponent`: nome do usuário + botão logout
- Rota raiz redireciona para /dashboard se autenticado, senão para /login
- Todos os services usam HttpClient com tipagem completa (sem `any`)
- Material Theme customizado com cores do sistema (azul corporativo)

### CRITÉRIOS DE ACEITE
Ao final desta Fase 0+1, deve ser possível:

1. Executar `docker compose up` e subir postgres + redis + minio
2. Executar `mvn spring-boot:run` e acessar o Swagger em
   http://localhost:8080/swagger-ui.html
3. Fazer POST /api/v1/auth/login e receber access_token + refresh_token
4. Acessar http://localhost:4200 e ver a tela de login
5. Fazer login com admin@portaria.com / Admin@123 e ver o dashboard com layout Angular Material
6. Todos os testes unitários e de integração passando com `mvn test`

### OBSERVAÇÕES IMPORTANTES

- Gere código de produção real, não exemplos simplificados
- Aplique as decisões arquiteturais mandatórias descritas acima em TODO o código
- Use Lombok (@Data, @Builder, @RequiredArgsConstructor) para reduzir boilerplate
- Use Records Java para DTOs imutáveis sempre que possível
- Use Virtual Threads (Java 21) no Spring Boot: `spring.threads.virtual.enabled=true`
- Frontend Angular deve ser 100% em TypeScript strict mode (`"strict": true` no tsconfig), sem `any`
- Use Standalone Components (sem NgModule onde possível) — padrão Angular 17+
- Use Signals do Angular para estado local reativo (substituem BehaviorSubject simples)
- Use inject() function em vez de constructor injection onde aplicável
- Nenhuma senha, token ou segredo deve ser hardcoded (use environment.ts)
- Documente cada endpoint com @Operation e @ApiResponse do Springdoc

Comece pela ETAPA 1 e avance sequencialmente, confirmando cada etapa antes de prosseguir.

## CONTEXTO DO SISTEMA ATUAL (Desktop v1.7.0)

O sistema desktop é uma aplicação Java 21 + Swing + SQLite com arquitetura MVC-S
(Model-View-Controller-Service) + DAO + SOLID. Ele gerencia portaria de condomínios
com os seguintes módulos:

1. Moradores (CRUD + veículos + ocupantes + animais)
2. Visitantes (entrada/saída + perfis frequentes)
3. Encomendas (recebimento, notificação WhatsApp via wa.me, relatório PDF, retirada)
4. Ocorrências (registro + até 10 fotos por ocorrência, validadas por magic bytes)
5. Prestadores de Serviço (6 categorias, limpeza automática, perfis permanentes)
6. Agendamentos (reserva de áreas comuns, termo de responsabilidade via WhatsApp)
7. Relatórios (frequência, visitas, encomendas em PDF)
8. Usuários (CRUD com perfis: ADMIN, SINDICO, PORTEIRO)
9. Detecção de Placas (Tesseract OCR + OpenCV + Python)
10. Ex-Moradores (consulta e relatório histórico)

Banco de dados SQLite com as tabelas:
usuarios, morador, veiculos, ocupantes, visitantes, perfil_visitante,
encomendas, notificacoes, ocorrencias, anexos_ocorrencias, prestadores,
perfil_prestador, configuracao_limpeza_prestadores, agendamentos,
notificacoes_agendamento, lista_convidados_agendamento,
termo_responsabilidade_agendamento, ex_moradores, documentos_agendamento

## STACK TECNOLÓGICA DEFINIDA

### Backend
- Java 21 LTS
- Spring Boot 3.4
- Spring Data JPA + Hibernate
- Spring Security + JWT (access token 15min + refresh token 7 dias)
- PostgreSQL 16 (migração de SQLite)
- Flyway (migrações de schema)
- Redis (cache, blacklist de tokens, rate limiting)
- MinIO / AWS S3 (substituindo BLOB do SQLite para imagens)
- SpringDoc OpenAPI 3 (Swagger UI)
- Jakarta Bean Validation
- SLF4J + Logback
- JUnit 5 + Mockito + Testcontainers
- Maven

### Frontend

- Angular 17+ (Standalone Components, signals)
- TypeScript (first-class, obrigatório, strict mode)
- Angular Material 17+ (UI components enterprise)
- Angular CDK (componentes base e drag-and-drop)
- RxJS 7+ (estado reativo, WebSocket, streams)
- Angular Reactive Forms (formulários complexos com tipagem)
- Angular HttpClient + interceptors (cliente HTTP com refresh automático)
- Angular Router com guards (proteção de rotas por perfil)
- NgRx (opcional, apenas se estado global crescer) ou BehaviorSubject/Signal
- ng2-charts / ngx-charts (gráficos — wrapper Angular de Chart.js)
- date-fns (datas)
- Jasmine + Karma (testes unitários) + Cypress (E2E)

### Microsserviço OCR (futuro)

- Python 3.12 + FastAPI
- Tesseract 5 + pytesseract + OpenCV

### Infraestrutura

- Docker + Docker Compose (desenvolvimento)
- Kubernetes (produção)
- GitHub Actions (CI/CD)
- Nginx (reverse proxy)

## ARQUITETURA DO BACKEND
Organização por domínios (DDD):
com.ghg.portaria/
├── config/           # Spring, Security, CORS, Swagger
├── domain/
│   ├── auth/         # JWT, login, refresh, logout
│   ├── morador/      # Entity, Repository, Service, Controller, DTOs
│   ├── visitante/
│   ├── encomenda/
│   ├── ocorrencia/
│   ├── prestador/
│   ├── agendamento/
│   └── usuario/
├── shared/
│   ├── exception/    # GlobalExceptionHandler + ProblemDetail
│   ├── audit/        # @CreatedAt, @UpdatedAt, @CreatedBy
│   ├── pagination/   # PageResponse<T> padronizado
│   └── validation/   # Validators customizados
├── infra/
│   ├── security/     # JwtFilter, SecurityConfig
│   ├── storage/      # MinioStorageService
│   └── notification/ # WhatsAppService, EmailService
└── PortariaApplication.java

Cada domínio segue o padrão:

- {Entidade}.java (JPA Entity com auditoria)
- {Entidade}Repository.java (Spring Data JPA)
- {Entidade}Service.java (regras de negócio)
- {Entidade}Controller.java (REST endpoints versionados em /api/v1/)
- dto/{Entidade}Request.java (entrada, validado com Bean Validation)
- dto/{Entidade}Response.java (saída, sem campos sensíveis)

## DECISÕES ARQUITETURAIS MANDATÓRIAS

1. Multi-tenancy: cada condomínio é um tenant. Toda entity tem `condominio_id UUID`.
   O tenant é extraído do JWT em cada request via Hibernate Filter automático.
2. IDs são UUID (gen_random_uuid()), nunca AUTO_INCREMENT inteiro.
3. Soft-delete em todas as entidades principais (campo `ativo BOOLEAN`).
4. Auditoria obrigatória: `criado_em TIMESTAMPTZ`, `atualizado_em TIMESTAMPTZ`,
   `criado_por UUID` em todas as tabelas.
5. Datas sempre TIMESTAMPTZ no PostgreSQL (ISO 8601 / UTC no JSON da API).
6. Imagens não ficam em BLOB no banco. Vão para MinIO. O banco guarda apenas URL.
7. Senhas com BCrypt custo 12.
8. Rate limiting de autenticação via Redis: máx 10 tentativas/min por IP.
9. Validação de upload por magic bytes (não confiar na extensão):
   JPEG: FF D8 | PNG: 89 50 4E 47 | GIF: 47 49 46 38
10. Todas as respostas de erro seguem RFC 9457 (ProblemDetail).
11. CORS configurado explicitamente (sem wildcard em produção).
12. Headers de segurança obrigatórios: HSTS, CSP, X-Frame-Options, X-Content-Type-Options.

## SEGURANÇA (OWASP Top 10)
- A01 Broken Access Control: @PreAuthorize em todos os endpoints sensíveis
- A02 Cryptographic Failures: HTTPS obrigatório, BCrypt, JWT assinado com RS256
- A03 Injection: Spring Data JPA parametrizado, sem SQL nativo crú
- A07 Auth Failures: Refresh rotation, rate limiting, blacklist Redis
- A08 Data Integrity: Validação magic bytes em todo upload

## MODELO DE DADOS PRINCIPAL (PostgreSQL)
```sql
-- Tenant raiz
CREATE TABLE condominios (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    nome        VARCHAR(255) NOT NULL,
    cnpj        VARCHAR(18),
    ativo       BOOLEAN DEFAULT true,
    criado_em   TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP
);

-- Usuários do sistema
CREATE TABLE usuarios (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    condominio_id   UUID NOT NULL REFERENCES condominios(id),
    nome            VARCHAR(255) NOT NULL,
    email           VARCHAR(255) NOT NULL UNIQUE,
    senha_hash      VARCHAR(255) NOT NULL,
    perfil          VARCHAR(50) NOT NULL CHECK (perfil IN ('ADMIN','SINDICO','PORTEIRO','MORADOR')),
    ativo           BOOLEAN DEFAULT true,
    criado_em       TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP,
    atualizado_em   TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP
);

-- Moradores
CREATE TABLE moradores (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    condominio_id   UUID NOT NULL REFERENCES condominios(id),
    nome            VARCHAR(255) NOT NULL,
    bloco           VARCHAR(10),
    apartamento     VARCHAR(10) NOT NULL,
    telefone        VARCHAR(20),
    email           VARCHAR(255),
    possui_animais  BOOLEAN,
    ativo           BOOLEAN DEFAULT true,
    data_entrada    DATE,
    observacoes     TEXT,
    criado_em       TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP,
    atualizado_em   TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP
);

-- Visitantes
CREATE TABLE visitantes (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    condominio_id       UUID NOT NULL REFERENCES condominios(id),
    nome                VARCHAR(255) NOT NULL,
    documento           VARCHAR(30),
    motivo_visita       VARCHAR(100),
    morador_id          UUID REFERENCES moradores(id),
    data_hora_entrada   TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    data_hora_saida     TIMESTAMPTZ,
    observacoes         TEXT,
    criado_em           TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP
);

-- Encomendas
CREATE TABLE encomendas (
    id                      UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    condominio_id           UUID NOT NULL REFERENCES condominios(id),
    protocolo               VARCHAR(30) UNIQUE NOT NULL,
    nome_destinatario       VARCHAR(255) NOT NULL,
    morador_id              UUID REFERENCES moradores(id),
    tipo_encomenda          VARCHAR(100),
    remetente               VARCHAR(255),
    codigo_rastreio         VARCHAR(50),
    data_hora_recebimento   TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    quem_retirou            VARCHAR(255),
    data_hora_retirada      TIMESTAMPTZ,
    notificacao_enviada     BOOLEAN DEFAULT false,
    observacoes             TEXT
);

-- Ocorrências
CREATE TABLE ocorrencias (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    condominio_id       UUID NOT NULL REFERENCES condominios(id),
    numero_protocolo    VARCHAR(30) UNIQUE NOT NULL,
    tipo                VARCHAR(100) NOT NULL,
    descricao           TEXT NOT NULL,
    data_hora           TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    registrado_por      UUID REFERENCES usuarios(id),
    status              VARCHAR(50) DEFAULT 'ABERTA' CHECK (status IN ('ABERTA','EM_ANDAMENTO','RESOLVIDA')),
    resolvida_em        TIMESTAMPTZ,
    criado_em           TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP
);

-- Anexos de ocorrências (URL no MinIO, não BLOB)
CREATE TABLE anexos_ocorrencias (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    ocorrencia_id   UUID NOT NULL REFERENCES ocorrencias(id) ON DELETE CASCADE,
    nome_arquivo    VARCHAR(255) NOT NULL,
    tipo_mime       VARCHAR(50) NOT NULL,
    url_arquivo     VARCHAR(500) NOT NULL,
    tamanho_bytes   BIGINT NOT NULL,
    descricao       TEXT,
    ordem_exibicao  INTEGER DEFAULT 1,
    criado_em       TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP
);

-- Agendamentos
CREATE TABLE agendamentos (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    condominio_id       UUID NOT NULL REFERENCES condominios(id),
    codigo              VARCHAR(20) UNIQUE NOT NULL,
    morador_id          UUID NOT NULL REFERENCES moradores(id),
    local_reserva       VARCHAR(100) NOT NULL,
    data_reserva        DATE NOT NULL,
    periodo             VARCHAR(50) NOT NULL,
    telefone_contato    VARCHAR(20),
    email_contato       VARCHAR(255),
    status              VARCHAR(50) DEFAULT 'PENDENTE',
    observacoes         TEXT,
    criado_em           TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP
);

-- Prestadores
CREATE TABLE prestadores (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    condominio_id       UUID NOT NULL REFERENCES condominios(id),
    nome_prestador      VARCHAR(255) NOT NULL,
    nome_empresa        VARCHAR(255),
    documento           VARCHAR(30) NOT NULL,
    telefone            VARCHAR(20),
    categoria           VARCHAR(50),
    servico             VARCHAR(255),
    morador_id          UUID REFERENCES moradores(id),
    data_hora_entrada   TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    data_hora_saida     TIMESTAMPTZ,
    quem_autorizou      VARCHAR(255),
    observacoes         TEXT,
    criado_em           TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP
);

## DOCKER COMPOSE (desenvolvimento local)
```yaml
version: '3.8'
services:
  postgres:
    image: postgres:16-alpine
    environment:
      POSTGRES_DB: portaria_dev
      POSTGRES_USER: portaria
      POSTGRES_PASSWORD: portaria123
    ports: ["5432:5432"]
    volumes: [postgres_data:/var/lib/postgresql/data]

  redis:
    image: redis:7-alpine
    ports: ["6379:6379"]

  minio:
    image: minio/minio
    command: server /data --console-address ":9001"
    environment:
      MINIO_ROOT_USER: admin
      MINIO_ROOT_PASSWORD: admin12345
    ports: ["9000:9000", "9001:9001"]
    volumes: [minio_data:/data]

volumes:
  postgres_data:
  minio_data:

## ESTRUTURA DE REPOSITÓRIO
portaria-web/                   (monorepo)
├── backend/                    (Spring Boot 3.4, Maven)
├── frontend/                   (Angular 17+, TypeScript)
├── ocr-service/                (FastAPI + Python — fase futura)
├── migrador/                   (CLI Java para migrar SQLite → PostgreSQL)
├── k8s/                        (manifests Kubernetes)
├── docker-compose.yml
└── .github/workflows/ci.yml
---
## SUA TAREFA AGORA (FASE 0 + FASE 1)
Execute as seguintes etapas em ordem, gerando todos os arquivos necessários:

### ETAPA 1 — Estrutura do Monorepo
Crie a estrutura completa de diretórios do monorepo `portaria-web/` conforme
definido acima, incluindo `.gitignore`, `README.md` raiz e `docker-compose.yml`
com os serviços postgres, redis e minio prontos para `docker compose up`.

### ETAPA 2 — Projeto Spring Boot (backend/)
Gere o projeto Spring Boot 3.4 com Maven, incluindo:
- `pom.xml` com todas as dependências: spring-boot-starter-web,
  spring-boot-starter-data-jpa, spring-boot-starter-security,
  spring-boot-starter-validation, spring-boot-starter-data-redis,
  spring-boot-starter-actuator, springdoc-openapi-starter-webmvc-ui,
  flyway-core, postgresql, jjwt-api + jjwt-impl + jjwt-jackson,
  lombok, mapstruct, testcontainers, spring-security-test
- `application.yml` e `application-dev.yml` com configurações base
- `PortariaApplication.java`
- Estrutura de pacotes completa (config, domain, shared, infra)

### ETAPA 3 — Configuração de Segurança
Implemente:
- `SecurityConfig.java`: CORS, CSRF desabilitado para API, filtros JWT, regras RBAC
- `JwtService.java`: geração e validação de tokens (RS256 ou HS256)
- `JwtAuthenticationFilter.java`: filtro que extrai token do header Authorization
- `UserDetailsServiceImpl.java`: carrega usuário do PostgreSQL
- `SecurityHeaders.java` ou via SecurityConfig: HSTS, CSP, X-Frame-Options

### ETAPA 4 — Flyway: Migration V1

Crie `src/main/resources/db/migration/V1__schema_inicial.sql` com todas as
tabelas do modelo de dados definido acima, incluindo índices de performance:

- idx_moradores_condominio
- idx_visitantes_condominio_data
- idx_encomendas_condominio_status
- idx_ocorrencias_condominio_status
- idx_prestadores_condominio_data
- idx_agendamentos_condominio_data

### ETAPA 5 — Módulo de Autenticação (domain/auth)
Implemente o módulo completo de autenticação:

- `Usuario.java` (JPA Entity)
- `UsuarioRepository.java`
- `AuthService.java`: login, refresh token (com Redis blacklist), logout
- `AuthController.java`: POST /api/v1/auth/login, /refresh, /logout, /me
- `LoginRequest.java` + `LoginResponse.java` (access_token, refresh_token, perfil, nome)
- Tratamento de erro: credenciais inválidas → 401, token expirado → 401, sem permissão → 403
- Rate limiting: 10 tentativas de login por IP por minuto via Redis
- Testes: AuthControllerTest com MockMvc + @Testcontainers (PostgreSQL + Redis reais)

### ETAPA 6 — GlobalExceptionHandler

Implemente `GlobalExceptionHandler.java` usando @RestControllerAdvice com respostas
no formato RFC 9457 (ProblemDetail) para:
- MethodArgumentNotValidException → 400 com lista de erros de validação
- EntityNotFoundException → 404
- AccessDeniedException → 403
- AuthenticationException → 401
- ConstraintViolationException → 409
- Exception genérica → 500 sem vazar stacktrace

### ETAPA 7 — Projeto Angular (frontend/)

Gere o projeto Angular 17+ usando Angular CLI (`ng new portaria-frontend --standalone --routing --style=scss`), incluindo:

Estrutura de módulos/domínios:
src/app/
├── core/
│   ├── auth/           # AuthService, JwtInterceptor, AuthGuard
│   ├── interceptors/   # ErrorInterceptor, LoadingInterceptor
│   └── models/         # Interfaces TypeScript de todos os DTOs
├── shared/
│   ├── components/     # Componentes reutilizáveis (tabela, modal, loading)
│   ├── directives/     # Diretivas customizadas
│   └── pipes/          # Pipes de formatação (data BR, CPF, telefone)
├── features/
│   ├── auth/           # LoginComponent, ForgotPasswordComponent
│   ├── dashboard/      # DashboardComponent com KPIs
│   ├── moradores/      # ListaComponent, FormComponent, DetalheComponent
│   ├── visitantes/
│   ├── encomendas/
│   ├── ocorrencias/
│   ├── prestadores/
│   ├── agendamentos/
│   ├── relatorios/
│   └── usuarios/
└── layout/
    ├── sidebar/        # SidebarComponent com navegação por perfil
    └── navbar/         # NavbarComponent com usuário logado e logout

Arquivos obrigatórios:
- `package.json` com @angular/core 17+, @angular/material 17+, @angular/cdk,
  rxjs 7+, ng2-charts, date-fns, cypress
- `angular.json` configurado com proxy para backend (port 8080)
- `proxy.conf.json`: redireciona /api/* → http://localhost:8080
- `environment.ts` e `environment.prod.ts` com apiUrl
- `AppComponent` raiz com RouterOutlet
- `AuthService`: login(), logout(), refreshToken(), getToken(), isLoggedIn()
  — armazena tokens em HttpOnly cookie (produção) ou localStorage (dev)
- `JwtInterceptor`: adiciona Authorization header e faz refresh automático em 401
- `AuthGuard` e `RoleGuard`: protege rotas por perfil (canActivate)
- `LoginComponent`: Reactive Form com validação, consumindo AuthService
- `SidebarComponent`: links por perfil (PORTEIRO vê menos que ADMIN)
- `NavbarComponent`: nome do usuário + botão logout
- Rota raiz redireciona para /dashboard se autenticado, senão para /login
- Todos os services usam HttpClient com tipagem completa (sem `any`)
- Material Theme customizado com cores do sistema (azul corporativo)

### CRITÉRIOS DE ACEITE
Ao final desta Fase 0+1, deve ser possível:
1. Executar `docker compose up` e subir postgres + redis + minio
2. Executar `mvn spring-boot:run` e acessar o Swagger em
   http://localhost:8080/swagger-ui.html
3. Fazer POST /api/v1/auth/login e receber access_token + refresh_token
4. Acessar http://localhost:4200 e ver a tela de login
5. Fazer login com admin@portaria.com / Admin@123 e ver o dashboard com layout Angular Material
6. Todos os testes unitários e de integração passando com `mvn test`

### OBSERVAÇÕES IMPORTANTES

- Gere código de produção real, não exemplos simplificados
- Aplique as decisões arquiteturais mandatórias descritas acima em TODO o código
- Use Lombok (@Data, @Builder, @RequiredArgsConstructor) para reduzir boilerplate
- Use Records Java para DTOs imutáveis sempre que possível
- Use Virtual Threads (Java 21) no Spring Boot: `spring.threads.virtual.enabled=true`
- Frontend Angular deve ser 100% em TypeScript strict mode (`"strict": true` no tsconfig), sem `any`
- Use Standalone Components (sem NgModule onde possível) — padrão Angular 17+
- Use Signals do Angular para estado local reativo (substituem BehaviorSubject simples)
- Use inject() function em vez de constructor injection onde aplicável
- Nenhuma senha, token ou segredo deve ser hardcoded (use environment.ts)
- Documente cada endpoint com @Operation e @ApiResponse do Springdoc

Comece pela ETAPA 1 e avance sequencialmente, confirmando cada etapa antes de prosseguir.
