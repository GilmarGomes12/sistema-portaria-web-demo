# PLANO DE MIGRAÇÃO WEB — Sistema de Portaria v2.0

**Versão do Documento:** 1.0  
**Data:** 06 de março de 2026  
**Base Analisada:** Sistema Desktop v1.7.0  
**Público-alvo:** Arquitetos de Software, Desenvolvedores, Product Owner  
**Status:** Em Andamento — Fases 1, 2, 3 concluídas (Auth, Moradores, Ex-Moradores, Visitantes, Encomendas, Ocorrências, Prestadores, Agendamentos)

---

## SUMÁRIO

1. [Diagnóstico do Sistema Atual](#1-diagnóstico-do-sistema-atual)
2. [Visão Geral da Solução Web](#2-visão-geral-da-solução-web)
3. [Arquitetura Proposta](#3-arquitetura-proposta)
4. [Stack Tecnológica](#4-stack-tecnológica)
5. [Modelo de Dados — Migração para Cloud]            (#5-modelo-de-dados--migração-para-cloud)
6. [Módulos e Funcionalidades](#6-módulos-e-funcionalidades)
7. [Segurança e Controle de Acesso](#7-segurança-e-controle-de-acesso)
8. [Plano de Execução por Fases](#8-plano-de-execução-por-fases)
9. [Estratégia de Migração de Dados](#9-estratégia-de-migração-de-dados)
10. [Infraestrutura e DevOps](#10-infraestrutura-e-devops)
11. [Qualidade e Testes](#11-qualidade-e-testes)
12. [Riscos e Mitigações](#12-riscos-e-mitigações)
13. [Estimativas e Prioridades](#13-estimativas-e-prioridades)

---

## 1. DIAGNÓSTICO DO SISTEMA ATUAL

### 1.1 Resumo do Sistema Desktop

O Sistema de Portaria v1.7.0 é uma aplicação **Java Swing** desktop, multiplataforma (Windows, macOS, Linux), que gerencia o controle de acesso e serviços de condomínios residenciais. Utiliza **SQLite** como banco de dados local com arquitetura **MVC-S (Model-View-Controller-Service)** e padrões **DAO + SOLID**.

### 1.2 Módulos Mapeados

| # | Módulo | Descrição | Complexidade |
|---|--------|-----------|--------------|

| 1 | **Moradores** | CRUD completo com veículos, ocupantes e animais de estimação | Alta |
| 2 | **Visitantes** | Registro de entrada/saída, perfis de visitantes frequentes | Média |
| 3 | **Encomendas** | Recebimento, notificação via WhatsApp, relatório PDF, retirada | Alta |
| 4 | **Ocorrências** | Registro com anexos de imagens (até 10 fotos, 5MB cada) | Alta |
| 5 | **Prestadores de Serviço** | Cadastro com categorização, limpeza automática, controle de entrada/saída | Alta |
| 6 | **Agendamentos** | Reserva de áreas comuns, envio de termo de responsabilidade via WhatsApp | Média |
| 7 | **Relatórios** | Frequência, visitas, ex-moradores, encomendas (PDF) | Alta |
| 8 | **Usuários** | Gerenciamento de usuários com perfis (admin, síndico, porteiro) | Média |
| 9 | **Configurações** | Backup, detecção de placas, papéis de parede, textos customizáveis | Baixa |
| 10 | **Detecção de Placas** | OCR via Tesseract + OpenCV, integração Python, câmera IP/USB | Muito Alta |
| 11 | **Ex-Moradores** | Consulta e relatório de histórico | Baixa |
| 12 | **Perfil de Visitante** | Cadastro de visitantes frequentes com foto | Média |

### 1.3 Base de Dados — Tabelas Identificadas

usuarios                        — Usuários e autenticação
morador                         — Moradores com dados completos
veiculos                        — Veículos vinculados a moradores
ocupantes                       — Dependentes/ocupantes adicionais
visitantes                      — Registro de visitas
perfil_visitante                — Visitantes frequentes
encomendas                      — Controle de entregas
notificacoes                    — Histórico de notificações WhatsApp
ocorrencias                     — Registro de ocorrências
anexos_ocorrencias              — Imagens BLOB vinculadas às ocorrências
prestadores                     — Registro de prestadores de serviço
perfil_prestador                — Perfis permanentes de prestadores
configuracao_limpeza_prestadores — Configuração de retenção por categoria
agendamentos                    — Reservas de áreas comuns
notificacoes_agendamento        — Notificações de agendamentos
lista_convidados_agendamento    — Convidados de eventos
termo_responsabilidade_agendamento — Termos de responsabilidade
ex_moradores                    — Histórico de moradores
documentos_agendamento          — Documentos vinculados a agendamentos

### 1.4 Funcionalidades Especiais do Desktop

| Feature | Situação no Desktop | Complexidade para Web |
|---------|---------------------|-----------------------|

| Notificação WhatsApp (link wa.me) | ✅ Implementado | Baixa — URL simples |
| Relatório PDF (PDFBox) | ✅ Implementado | Média — biblioteca equivalente |
| Anexos de imagem BLOB | ✅ Implementado | Média — multipart upload |
| Detecção de placas (OCR/OpenCV) | ✅ Implementado | Alta — microsserviço Python |
| Backup automático | ✅ Implementado | Baixa — estratégia de cloud |
| Integração SuperLógica API | 🟡 Proposto | Média — REST client |

### 1.5 Limitações do Sistema Atual que a Web Resolve

- **Multi-usuário concorrente**: SQLite não escala para múltiplos porteiros simultâneos
- **Acesso remoto**: Não há acesso de fora do computador local
- **Atualizações**: Requer redistribuição de JAR em cada máquina
- **Backup centralizado**: Dados ficam somente na máquina local
- **Integração com síndico/moradores**: Moradores não têm acesso ao sistema
- **Notificações push**: WhatsApp manual, sem push nativo
- **Escalabilidade**: SQLite tem limite prático para volumes altos

---

## 2. VISÃO GERAL DA SOLUÇÃO WEB

### 2.1 Conceito

A versão web do Sistema de Portaria será uma aplicação **SaaS multi-tenant** acessível via navegador, mantendo **100% das funcionalidades** do desktop e adicionando novas capacidades nativas da web:

- Acesso simultâneo por múltiplos porteiros
- Portal do morador (consulta de visitas, agendamentos, encomendas)
- Notificações push em tempo real
- Dashboard analítico
- API REST para integração com terceiros (SuperLógica, etc.)
- App mobile responsivo (PWA)

### 2.2 Perfis de Usuário

| Perfil | Descrição | Acessos |
|--------|-----------|---------|

| `ADMIN` | Administrador do sistema | Tudo |
| `SINDICO` | Síndico do condomínio | Gestão completa, relatórios |
| `SUBSINDICO` | Subsíndico do condomínio | Gestão operacional, relatórios |
| `PORTEIRO` | Operador da portaria | Módulos operacionais |
| `ZELADOR` | Zelador do condomínio | Módulos operacionais |

### 2.3 Princípios de Arquitetura

1. **Domain-Driven Design (DDD)** — Organização por domínios de negócio
2. **API-First** — Backend como API REST antes de qualquer UI
3. **Separation of Concerns** — Frontend e backend desacoplados
4. **Twelve-Factor App** — Configuração via ambiente, stateless
5. **Security by Design** — OWASP Top 10 desde o início
6. **Cloud-Native** — Containerizado, horizontalmente escalável

---

## 3. ARQUITETURA PROPOSTA

### 3.1 Visão Macro

┌─────────────────────────────────────────────────────────────────┐
│                         USUÁRIOS                                │
│  [Porteiro Browser]  [Síndico Browser]  [Morador Mobile/PWA]   │
└───────────────────────────┬─────────────────────────────────────┘
                            │ HTTPS
┌───────────────────────────▼─────────────────────────────────────┐
│                      CDN / WAF / Load Balancer                  │
│                    (Cloudflare / AWS CloudFront)                 │
└───────────────────────────┬─────────────────────────────────────┘
                            │
┌───────────────────────────▼─────────────────────────────────────┐
│                    API GATEWAY (Kong / AWS API GW)               │
│         Rate Limiting | Auth | Routing | SSL Termination        │
└───────┬───────────────────┬──────────────┬──────────────────────┘
        │                   │              │
┌───────▼──────┐  ┌─────────▼──────┐  ┌───▼──────────────────┐
│   Frontend   │  │  Backend API   │  │  OCR/Detecção Placas  │
│  (Next.js)   │  │  (Spring Boot) │  │  Microsserviço Python │
│   Port 3000  │  │   Port 8080    │  │      Port 5000        │
└───────────── ┘  └──────┬─────────┘  └──────────────────────┘
                         │
              ┌──────────┼──────────────┐
              │          │              │
       ┌──────▼──┐  ┌────▼────┐  ┌─────▼─────┐
       │PostgreSQL│  │  Redis  │  │  MinIO /  │
       │(Principal)│  │ (Cache/ │  │  S3       │
       │           │  │ Session)│  │ (Arquivos)│
       └──────────┘  └─────────┘  └───────────┘

### 3.2 Padrões Arquiteturais por Camada

#### Backend (Spring Boot)

com.ghg.portaria/
├── config/           # Configurações Spring, Security, CORS, Swagger
├── domain/           # Entidades JPA por domínio
│   ├── morador/
│   │   ├── Morador.java          (Entity)
│   │   ├── MoradorRepository.java (Spring Data JPA)
│   │   ├── MoradorService.java
│   │   ├── MoradorController.java
│   │   └── dto/
│   │       ├── MoradorRequest.java
│   │       └── MoradorResponse.java
│   ├── visitante/
│   ├── encomenda/
│   ├── ocorrencia/
│   ├── prestador/
│   ├── agendamento/
│   └── ...
├── shared/           # Utilitários compartilhados
│   ├── exception/    # GlobalExceptionHandler
│   ├── pagination/   # PageRequest padronizado
│   ├── audit/        # @CreatedAt, @UpdatedAt, @CreatedBy
│   └── validation/   # Validators customizados
├── infra/
│   ├── security/     # JWT, OAuth2, filtros
│   ├── storage/      # Integração MinIO/S3
│   ├── messaging/    # WebSocket, eventos
│   └── notification/ # WhatsApp, Email, Push
└── PortariaApplication.java

#### Frontend (Next.js)

src/
├── app/              # App Router (Next.js 14+)
│   ├── (auth)/       # Páginas públicas (login, forgot-password)
│   ├── (dashboard)/  # Páginas protegidas
│   │   ├── moradores/
│   │   ├── visitantes/
│   │   ├── encomendas/
│   │   ├── ocorrencias/
│   │   ├── prestadores/
│   │   ├── agendamentos/
│   │   ├── relatorios/
│   │   └── configuracoes/
│   └── api/          # Route handlers Next.js
├── components/
│   ├── ui/           # shadcn/ui base components
│   ├── forms/        # Formulários reutilizáveis
│   ├── tables/       # Tabelas com paginação/filtros
│   ├── charts/       # Gráficos do dashboard
│   └── layout/       # Navbar, Sidebar, Footer
├── hooks/            # Custom React hooks
├── lib/
│   ├── api.ts        # Axios client configurado
│   ├── auth.ts       # NextAuth configuration
│   └── validations/  # Zod schemas
└── types/            # TypeScript types/interfaces

### 3.3 Comunicação em Tempo Real

Para funcionalidades que exigem atualização em tempo real (nova encomenda, visitante chegando, etc.), será utilizado **WebSocket com STOMP** (Spring WebSocket + Sockjs):

Porteiro registra encomenda
        ↓
Backend emite evento WebSocket
        ↓
Todos os browsers conectados recebem notificação
(ex: síndico vê badge "+1 encomenda pendente" em tempo real)

---

## 4. STACK TECNOLÓGICA

### 4.1 Backend

| Componente | Tecnologia | Justificativa |
|------------|------------|---------------|

| Framework | **Spring Boot 3.5** | Maturidade, ecossistema, familiaridade com Java do projeto |
| Java | **Java 25** | Virtual Threads, Records, novos recursos de linguagem |
| ORM | **Spring Data JPA + Hibernate** | Produtividade, tipagem, migrações |
| Banco de Dados | **PostgreSQL 16** | ACID, JSON nativo, melhor que SQLite para concorrência |
| Migrações DB | **Flyway** | Versionamento de schema, rollback |
| Cache | **Redis** | Sessões, cache de queries frequentes, rate limiting |
| Armazenamento de Arquivos | **MinIO** (self-hosted) ou **AWS S3** | Fotos de ocorrências, documentos |
| Autenticação | **Spring Security + JWT** | Stateless, escalável |
| Documentação API | **SpringDoc OpenAPI 3 (Swagger UI)** | Contrato de API auto-documentado |
| Validação | **Jakarta Validation (Bean Validation)** | Já familiar no ecossistema Spring |
| Logging | **SLF4J + Logback** | Mesmo padrão do desktop |
| Testes | **JUnit 5 + Mockito + Testcontainers** | Testes reais com banco em container |
| Build | **Maven** | Mesmo do projeto desktop |

### 4.2 Frontend

| Componente | Tecnologia | Justificativa |
|------------|------------|---------------|

| Framework | **Next.js 15 (React 19)** | SSR/SSG, performance, SEO, App Router |
| Linguagem | **TypeScript** | Tipagem forte, menos bugs em tempo de compilação |
| UI Components | **shadcn/ui + Radix UI** | Acessibilidade, customizável, sem lock-in |
| Estilização | **Tailwind CSS** | Produtividade, design consistente |
| Estado Global | **Zustand** | Leve, sem boilerplate (alternativa ao Redux) |
| Formulários | **React Hook Form + Zod** | Validação client-side tipada |
| Cliente HTTP | **Axios + React Query (TanStack)** | Cache, retry, sincronização automática |
| Tabelas | **TanStack Table** | Paginação, ordenação, filtros performáticos |
| Gráficos | **Recharts** | Leve, React-first |
| Datas | **date-fns** | Leve, imutável, sem Moment.js |
| Internacionalização | **next-intl** | Suporte pt-BR nativo |
| PWA | **next-pwa** | Service worker, offline parcial |
| Testes | **Vitest + React Testing Library + Playwright** | Unit + E2E |

### 4.3 Microsserviço de Detecção de Placas

| Componente | Tecnologia |
|------------|------------|

| Framework | **FastAPI (Python 3.12)** |
| OCR | **Tesseract 5 + pytesseract** |
| Visão Computacional | **OpenCV 4** |
| Filas de Processamento | **Celery + Redis** |
| Comunicação | **REST WebHook → Spring Boot** |
| Container | **Docker com CUDA support (opcional GPU)** |

### 4.4 Infraestrutura

| Componente | Tecnologia |
|------------|------------|

| Containerização | **Docker + Docker Compose** (dev) |
| Orquestração | **Kubernetes** (produção) ou **Docker Swarm** (menor custo) |
| CI/CD | **GitHub Actions** |
| Reverse Proxy | **Nginx** |
| Monitoramento | **Prometheus + Grafana** |
| Logs Centralizados | **Loki + Grafana** |
| Tracing | **OpenTelemetry** |

---

## 5. MODELO DE DADOS — MIGRAÇÃO PARA CLOUD

### 5.1 Estratégia de Migração SQLite → PostgreSQL

O SQLite do desktop será migrado para PostgreSQL com as seguintes adaptações:

#### Mapeamento de Tipos

| SQLite | PostgreSQL | Observação |
|--------|------------|------------|

| `TEXT` | `VARCHAR` / `TEXT` | Direto |
| `INTEGER` | `INTEGER` / `BIGINT` | Adicionar sequences |
| `BLOB` | Removido | → MinIO/S3 (ver abaixo) |
| `BOOLEAN` | `BOOLEAN` | Direto |
| `REAL` | `DECIMAL` | Para valores monetários |
| `TEXT` (datas) | `TIMESTAMP WITH TIME ZONE` | Normalizar para ISO 8601 |

#### Mudança Crítica: Imagens BLOB → Object Storage

No desktop as imagens ficam em BLOB no SQLite. Na versão web:

SQLite BLOB (imagem_blob BYTEA)
            ↓ MIGRAÇÃO
MinIO/S3 (bucket: portaria-ocorrencias)

 PostgreSQL (url_arquivo VARCHAR(500))

**Benefícios:**

- Banco de dados enxuto e rápido
- Servir imagens via CDN
- Custos menores de armazenamento
- Facilidade de backup independente

### 5.2 Schema Principal (PostgreSQL simplificado)

```sql
-- Multi-tenancy: cada condomínio é um tenant
CREATE TABLE condominios (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    nome        VARCHAR(255) NOT NULL,
    cnpj        VARCHAR(18),
    ativo       BOOLEAN DEFAULT true,
    created_at  TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP
);

-- Usuários do sistema
CREATE TABLE usuarios (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    condominio_id   UUID NOT NULL REFERENCES condominios(id),
    nome            VARCHAR(255) NOT NULL,
    email           VARCHAR(255) NOT NULL UNIQUE,
    senha_hash      VARCHAR(255) NOT NULL,
    perfil          VARCHAR(50) NOT NULL, -- ADMIN, SINDICO, PORTEIRO, MORADOR
    ativo           BOOLEAN DEFAULT true,
    criado_em       TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP,
    atualizado_em   TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP
);

-- Moradores
CREATE TABLE moradores (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    condominio_id       UUID NOT NULL REFERENCES condominios(id),
    nome                VARCHAR(255) NOT NULL,
    bloco               VARCHAR(10),
    apartamento         VARCHAR(10) NOT NULL,
    telefone            VARCHAR(20),
    email               VARCHAR(255),
    possui_animais      BOOLEAN,
    ativo               BOOLEAN DEFAULT true,
    data_entrada        DATE,
    data_saida          DATE,
    observacoes         TEXT,
    criado_em           TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP,
    atualizado_em       TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP
);

-- Veículos dos moradores
CREATE TABLE veiculos (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    morador_id  UUID NOT NULL REFERENCES moradores(id) ON DELETE CASCADE,
    placa       VARCHAR(10) NOT NULL,
    modelo      VARCHAR(100),
    cor         VARCHAR(50),
    criado_em   TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP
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
    protocolo               VARCHAR(30) UNIQUE,
    nome_destinatario       VARCHAR(255) NOT NULL,
    morador_id              UUID REFERENCES moradores(id),
    tipo_encomenda          VARCHAR(100),
    remetente               VARCHAR(255),
    codigo_rastreio         VARCHAR(50),
    data_hora_recebimento   TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    quem_retirou            VARCHAR(255),
    data_hora_retirada      TIMESTAMPTZ,
    observacoes             TEXT,
    notificacao_enviada     BOOLEAN DEFAULT false
);

-- Ocorrências
CREATE TABLE ocorrencias (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    condominio_id       UUID NOT NULL REFERENCES condominios(id),
    numero_protocolo    VARCHAR(30) UNIQUE,
    tipo                VARCHAR(100) NOT NULL,
    descricao           TEXT NOT NULL,
    data_hora           TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    registrado_por      UUID REFERENCES usuarios(id),
    status              VARCHAR(50) DEFAULT 'ABERTA',
    resolvida_em        TIMESTAMPTZ,
    observacoes         TEXT,
    criado_em           TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP
);

-- Anexos de ocorrências (referências no object storage, não BLOB)
CREATE TABLE anexos_ocorrencias (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    ocorrencia_id       UUID NOT NULL REFERENCES ocorrencias(id) ON DELETE CASCADE,
    nome_arquivo        VARCHAR(255) NOT NULL,
    tipo_mime           VARCHAR(50) NOT NULL,
    url_arquivo         VARCHAR(500) NOT NULL,   -- URL no MinIO/S3
    tamanho_bytes       BIGINT NOT NULL,
    descricao           TEXT,
    ordem_exibicao      INTEGER DEFAULT 1,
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
    categoria           VARCHAR(50),  -- FUNCIONARIO_FIXO, PRESTADOR_CONDOMINIO, etc.
    servico             VARCHAR(255),
    morador_id          UUID REFERENCES moradores(id),
    data_hora_entrada   TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    data_hora_saida     TIMESTAMPTZ,
    quem_autorizou      VARCHAR(255),
    observacoes         TEXT,
    criado_em           TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP
);

-- Agendamentos
CREATE TABLE agendamentos (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    condominio_id       UUID NOT NULL REFERENCES condominios(id),
    codigo              VARCHAR(20) UNIQUE,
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
```

---

## 6. MÓDULOS E FUNCIONALIDADES

### 6.1 Módulo: Autenticação e Acesso

**Funcionalidades:**

- Login com email/senha (JWT Bearer Token)
- Refresh token automático (sem re-login forçado)
- Recuperação de senha via email
- Logout com invalidação de token (Redis blacklist)
- Proteção de rotas por perfil (RBAC)
- Audit log de acessos

**Endpoints REST:**
POST /api/v1/auth/login
POST /api/v1/auth/refresh
POST /api/v1/auth/logout
POST /api/v1/auth/forgot-password
POST /api/v1/auth/reset-password
GET  /api/v1/auth/me

---

### 6.2 Módulo: Moradores

**Funcionalidades (paridade com desktop):**

- CRUD completo de moradores
- Gestão de veículos por morador (multiple)
- Gestão de ocupantes/dependentes
- Campo "possui animais de estimação"
- Soft-delete (inativação, não exclusão)
- Histórico de ex-moradores
- Busca por nome, bloco, apartamento
- Busca parcial de telefone

**Funcionalidades novas (web):**

- Upload de foto do morador
- Portal do morador (auto-cadastro de visitas agendadas)
- Notificação push quando encomenda chega
- Download de histórico em CSV/PDF

**Endpoints REST:**

GET    /api/v1/moradores              ?page=&size=&search=
POST   /api/v1/moradores
GET    /api/v1/moradores/{id}
PUT    /api/v1/moradores/{id}
DELETE /api/v1/moradores/{id}         (soft-delete)
GET    /api/v1/moradores/{id}/veiculos
POST   /api/v1/moradores/{id}/veiculos
DELETE /api/v1/moradores/{id}/veiculos/{veiculoId}
GET    /api/v1/moradores/{id}/historico

---

### 6.3 Módulo: Visitantes

**Funcionalidades (paridade com desktop):**

- Registro de entrada com data/hora automática
- Registro de saída com delta de tempo
- Perfis de visitantes frequentes (evitar redigitar dados)
- Busca por nome, morador visitado
- Detalhes de cada visita em popup/drawer

**Funcionalidades novas (web):**

- Check-in/check-out via QR Code (gerado para visitante)
- Pré-autorização de visitas pelo morador (portal)
- Foto do documento via câmera do celular/webcam
- Dashboard de visitantes do dia em tempo real (WebSocket)

**Endpoints REST:**

GET    /api/v1/visitantes             ?page=&search=&dataInicio=&dataFim=
POST   /api/v1/visitantes             (registro de entrada)
PATCH  /api/v1/visitantes/{id}/saida  (registro de saída)
GET    /api/v1/visitantes/{id}
GET    /api/v1/perfis-visitantes
POST   /api/v1/perfis-visitantes

---

### 6.4 Módulo: Encomendas

**Funcionalidades (paridade com desktop):**

- Registro de encomenda com protocolo automático
- Busca por nome do destinatário
- Exibição automática de pendentes ao abrir a tela
- Registro de retirada com nome de quem retirou
- Notificação WhatsApp (link automático wa.me)
- Relatório PDF por período (mensal, semestral, anual, personalizado)
- Controle de acesso: relatório PDF somente para admin/síndico

**Funcionalidades novas (web):**

- Notificação push web quando morador cadastrado
- Email automático de notificação (JavaMail → SMTP)
- Upload de foto da etiqueta da encomenda
- Histórico completo por morador

**Endpoints REST:**

GET    /api/v1/encomendas             ?page=&search=&status=pendente
POST   /api/v1/encomendas
GET    /api/v1/encomendas/{id}
PATCH  /api/v1/encomendas/{id}/retirada
POST   /api/v1/encomendas/{id}/notificar
GET    /api/v1/encomendas/relatorio/pdf  ?inicio=&fim=

---

### 6.5 Módulo: Ocorrências

**Funcionalidades (paridade com desktop):**

- Registro de ocorrências com tipo, descrição, data/hora
- Anexar até 10 fotos por ocorrência (JPG, PNG, GIF, máx. 5MB)
- Validação por magic bytes (segurança)
- Preview de imagens
- Busca e listagem com filtros
- Detalhes em painel lateral

**Funcionalidades novas (web):**

- Câmera integrada para tirar foto direto do browser
- Status de ocorrência (Aberta → Em Andamento → Resolvida)
- Atribuição a um resolvedor
- Timeline de eventos por ocorrência
- Exportação do registro em PDF

**Endpoints REST:**

GET    /api/v1/ocorrencias            ?page=&status=&tipo=
POST   /api/v1/ocorrencias
GET    /api/v1/ocorrencias/{id}
PATCH  /api/v1/ocorrencias/{id}
POST   /api/v1/ocorrencias/{id}/anexos   (multipart/form-data)
GET    /api/v1/ocorrencias/{id}/anexos
DELETE /api/v1/ocorrencias/{id}/anexos/{anexoId}
GET    /api/v1/ocorrencias/{id}/anexos/{anexoId}/download

---

### 6.6 Módulo: Prestadores de Serviço

**Funcionalidades (paridade com desktop):**

- Registro de entrada/saída de prestadores
- 6 categorias: FUNCIONARIO_FIXO, FUNCIONARIO_EVENTUAL, PRESTADOR_CONDOMINIO, PRESTADOR_MORADOR, VISITANTE_COMERCIAL, OUTROS
- Perfis permanentes de prestadores frequentes
- Limpeza automática configurável por categoria
- Filtros avançados: nome, RG, data, categoria

**Funcionalidades novas (web):**

- Foto do crachá/documento via câmera
- Notificação push para morador quando prestador chega
- Histórico de visitas por prestador
- Dashboard de prestadores presentes em tempo real

**Endpoints REST (implementados):**

GET    /api/v1/perfis-prestador                            # Lista perfis (busca por termo)
POST   /api/v1/perfis-prestador                            # Cria perfil
PUT    /api/v1/perfis-prestador/{id}                       # Atualiza perfil
PATCH  /api/v1/perfis-prestador/{id}/desativar             # Soft-delete (ADMIN, SINDICO)

GET    /api/v1/prestadores   ?termo=&categoria=&inicio=&fim= # Lista com paginação e filtros
GET    /api/v1/prestadores/{id}                            # Detalhe completo
POST   /api/v1/prestadores                                 # Registrar entrada
PATCH  /api/v1/prestadores/{id}/saida                      # Registrar saída (409 se já registrada)
PUT    /api/v1/prestadores/{id}                            # Editar registro
DELETE /api/v1/prestadores/{id}                            # Excluir (sem SUBSINDICO)

---

### 6.7 Módulo: Agendamentos

**Funcionalidades (paridade com desktop):**

- Reserva de áreas comuns por período
- Campos: local, data, período (manhã/tarde/noite), morador
- Envio de Termo de Responsabilidade via WhatsApp
- Cadastro de lista de convidados
- Notificações de lembrete

**Funcionalidades novas (web):**

- Calendário visual de disponibilidade
- Self-service para moradores (portal)
- Aceite digital do Termo de Responsabilidade
- Envio de email com termo em PDF
- Integração com API SuperLógica (sincronização)
- Lista de convidados com formulário web compartilhável

**Endpoints REST:**

GET    /api/v1/agendamentos           ?mes=&area=&morador=
POST   /api/v1/agendamentos
GET    /api/v1/agendamentos/{id}
PATCH  /api/v1/agendamentos/{id}
DELETE /api/v1/agendamentos/{id}
POST   /api/v1/agendamentos/{id}/termo/enviar
GET    /api/v1/agendamentos/{id}/termo/status
GET    /api/v1/agendamentos/disponibilidade?data=&local=

---

### 6.8 Módulo: Relatórios

**Funcionalidades (paridade com desktop):**

- Relatório de frequência (visitantes por período)
- Relatório de visitas com filtros avançados
- Relatório de ex-moradores
- Relatório PDF de encomendas (mensal/semestral/anual/personalizado)

**Funcionalidades novas (web):**

- Dashboard com KPIs em tempo real:
  - Visitantes do dia / da semana
  - Encomendas pendentes
  - Agendamentos do mês
  - Ocorrências abertas
- Gráficos interativos com Recharts
- Download em CSV além de PDF
- Agendamento de relatórios por email

**Endpoints REST:**

GET /api/v1/relatorios/frequencia?inicio=&fim=
GET /api/v1/relatorios/visitas?inicio=&fim=&morador=
GET /api/v1/relatorios/encomendas/pdf?periodo=&inicio=&fim=
GET /api/v1/relatorios/dashboard/kpis
GET /api/v1/relatorios/ex-moradores

---

### 6.9 Módulo: Detecção de Placas (Microsserviço)

**Funcionalidades (paridade com desktop):**

- OCR de câmera IP ou USB via Tesseract 5
- Processamento OpenCV (pré-processamento, threshold adaptativo)
- Modo real e modo simulação
- Configuração de confiança mínima (%)
- Intervalo de captura configurável

**Funcionalidades novas (web):**

- Interface web para configurar câmeras
- Feed de vídeo em tempo real via WebRTC/HLS
- Histórico de placas detectadas com timestamp
- Alerta automático quando placa reconhecida (veículo cadastrado)
- Integração com módulo de Visitantes/Moradores

**Arquitetura do Microsserviço:**

```python
# FastAPI endpoint
POST /detect         # Envia frame para OCR
GET  /stream/{cam_id}  # Stream MJPEG
GET  /history        # Histórico de detecções
WS   /ws/alerts      # WebSocket de alertas em tempo real
```

---

### 6.10 Módulo: Administração

**Funcionalidades (paridade com desktop):**

- CRUD de usuários com perfis
- Backup manual do banco
- Configurações gerais do sistema
- Textos customizáveis (termos, mensagens)

**Funcionalidades novas (web):**

- Painel multi-tenant (um sistema para múltiplos condomínios)
- Configurações de notificação por push/email/WhatsApp
- Log de auditoria completo (quem fez o quê e quando)
- Configuração de integração SuperLógica
- Gerenciamento de camerascadastradas

---

## 7. SEGURANÇA E CONTROLE DE ACESSO

### 7.1 Autenticação

- **JWT** com access token (15 min) + refresh token (7 dias)
- **Refresh token rotation**: a cada renovação, um novo refresh token é emitido
- **Redis blacklist** para invalidação imediata no logout
- Senhas com **BCrypt** (custo 12)
- **Proteção contra força bruta**: Rate limiting por IP (10 tentativas/minuto → Redis)

### 7.2 Autorização (RBAC)

```java
@RestController
@PreAuthorize("hasAnyRole('ADMIN', 'SINDICO', 'PORTEIRO')")
public class OcorrenciaController {

    @PreAuthorize("hasAnyRole('ADMIN', 'SINDICO')")
    @GetMapping("/relatorio/pdf")
    public ResponseEntity<byte[]> gerarRelatorio(...) { ... }
}
```

### 7.3 OWASP Top 10 Mitigações

| Risco | Mitigação |
|-------|-----------|

| **A01 Broken Access Control** | RBAC + @PreAuthorize + testes de autorização |
| **A02 Cryptographic Failures** | HTTPS obrigatório, BCrypt, JWT assinado RS256 |
| **A03 Injection** | Spring Data JPA (parametrizado), sem SQL nativo crú |
| **A04 Insecure Design** | Threat modeling na fase de design |
| **A05 Security Misconfiguration** | Headers de segurança (HSTS, CSP, X-Frame-Options) |
| **A06 Vulnerable Components** | Dependabot + OWASP Dependency Check no CI |
| **A07 Auth Failures** | Refresh rotation, MFA opcional, rate limiting |
| **A08 Data Integrity** | Verificação de MIME type (magic bytes) no upload |
| **A09 Logging Failures** | Audit log completo, OpenTelemetry tracing |
| **A10 SSRF** | Whitelist de URLs para WebHooks externos |

### 7.4 Validação de Upload de Arquivos

```java
// Mantendo a validação por magic bytes do desktop
@Service
public class AnexoValidationService {

    private static final Map<String, byte[]> MAGIC_BYTES = Map.of(
        "image/jpeg", new byte[]{(byte)0xFF, (byte)0xD8},
        "image/png",  new byte[]{(byte)0x89, 0x50, 0x4E, 0x47},
        "image/gif",  new byte[]{0x47, 0x49, 0x46, 0x38}
    );

    public void validar(MultipartFile file) {
        if (file.getSize() > 5 * 1024 * 1024)
            throw new ValidationException("Arquivo excede 5MB");

        byte[] header = Arrays.copyOf(file.getBytes(), 4);
        boolean tipoValido = MAGIC_BYTES.entrySet().stream()
            .anyMatch(e -> startsWith(header, e.getValue()));

        if (!tipoValido)
            throw new ValidationException("Formato não permitido");
    }
}
```

### 7.5 Multi-Tenancy

Cada request conterá o `condominio_id` extraído do JWT. Todas as queries incluirão o filtro de tenant via Hibernate Filter:

```java
@FilterDef(name = "condominioFilter",
           parameters = @ParamDef(name = "condominioId", type = UUID.class))
@Filter(name = "condominioFilter",
        condition = "condominio_id = :condominioId")
@Entity
public class Morador { ... }
```

---

## 8. PLANO DE EXECUÇÃO POR FASES

### FASE 0 — Preparação e Infraestrutura (Semanas 1-2)

**Objetivo:** Ambiente base funcionando com CI/CD e banco configurado.

- [ ] Configurar repositório separado `portaria-web`
- [ ] Setup Docker Compose: PostgreSQL + Redis + MinIO + pgAdmin
- [ ] Projeto Spring Boot 3.4 com estrutura base (Maven multi-módulo)
- [ ] Projeto Next.js 15 com Tailwind + shadcn/ui instalados
- [ ] Pipeline CI/CD no GitHub Actions (build + test + lint)
- [ ] Flyway: migration inicial com schema base
- [ ] Configurar Swagger/OpenAPI no Spring Boot
- [ ] README com instruções de desenvolvimento local

**Entregáveis:** Ambiente local rodando, CI verde, documentação inicial de setup.

---

### FASE 1 — Autenticação e Fundação ✅ CONCLUÍDA

**Objetivo:** Login funcionando, estrutura de segurança estabelecida.

- [x] Spring Security + JWT (access + refresh token)
- [x] Endpoints de auth (`/login`, `/refresh`, `/logout`, `/forgot-password`, `/reset-password`)
- [x] RBAC com perfis: ADMIN, SINDICO, SUBSINDICO, PORTEIRO, ZELADOR
- [x] Tela de login Angular com Reactive Forms + Angular Material
- [x] Proteção de rotas no frontend (authGuard + roleGuard)
- [x] Layout base do dashboard (Sidenav + Toolbar + tema claro/escuro)
- [x] Recuperação de senha por e-mail (token com expiração)

**Entregáveis:** Login funcional, proteção de rotas, refresh automático de token.

---

### FASE 2 — Módulo de Moradores ✅ CONCLUÍDA

**Objetivo:** CRUD completo de moradores com veículos e ocupantes.

- [x] Entities JPA: Morador, Veiculo, OcupanteUnidade
- [x] Repository, Service, Controller, DTOs
- [x] Flyway V4 migration das tabelas
- [x] Tela de listagem com paginação + busca
- [x] Formulário de cadastro/edição com validação
- [x] FormArray para veículos e ocupantes
- [x] Soft-delete via campo `ativo`
- [x] Registro de `data_saida` e `motivo_saida` no momento da desativação
- [x] Tela de Ex-Moradores com busca, colunas Saída/Motivo e botão de reativação (ADMIN/SINDICO)
- [x] Endpoint `GET /api/v1/moradores/ex-moradores` com `ExMoradorResumoResponse`
- [x] Endpoint `PATCH /api/v1/moradores/{id}/reativar` (limpa data_saida e motivo_saida)
- [x] Flyway V10: colunas `data_saida` e `motivo_saida` na tabela `moradores`

**Entregáveis:** CRUD de moradores funcional na web, com histórico de ex-moradores e reativação.

---

### FASE 3 — Visitantes e Encomendas (Semanas 7-9)

**Objetivo:** Dois módulos mais usados no dia a dia da portaria.

**Visitantes** ✅ CONCLUÍDO:

- [x] Entities JPA: PerfilVisitante, Visita
- [x] Repository, Service (`resolverCodigo()`, `registrarSaida()`), Controller, DTOs
- [x] Flyway V5 migration (`perfis_visitante`, `visitas`)
- [x] Perfis de visitantes frequentes (`/api/v1/perfis-visitante`)
- [x] Tela de registro de entrada com formulário completo
- [x] Registro de saída via PATCH (`/api/v1/visitas/{id}/saida`)
- [x] Lista de visitas com busca por nome e código
- [x] Código de acesso: 8 chars UUID gerado no servidor
- [x] Exclusão restrita: ADMIN, SINDICO, PORTEIRO, ZELADOR (SUBSINDICO não pode excluir)
- [x] Frontend Angular: VisitantesComponent com tabela, form, ações protegidas por perfil
- [x] Rota `/visitantes` com lazy loading

**Encomendas** ✅ CONCLUÍDO:

- [x] Entity + Service + Controller
- [x] Protocolo automático (UUID curto gerado no servidor)
- [x] Tela com padrão "abre mostrando pendentes"
- [x] Registro de retirada com nome de quem retirou
- [x] Geração de link WhatsApp (wa.me com mensagem pré-formatada)
- [x] Controle de permissão para exclusão (ADMIN, SINDICO)
- [x] Frontend: EncomendasComponent com listagem, filtros, formulário e ações

**Entregáveis:** Porteiro consegue fazer o fluxo completo do dia pela web.

---

### FASE 4 — Ocorrências com Anexos ✅ CONCLUÍDA

**Objetivo:** Módulo de ocorrências com upload de imagens.

- [x] Entity + Service + Controller de ocorrências
- [x] Endpoint de upload multipart (POST /api/v1/ocorrencias — multipart/form-data)
- [x] Validação magic bytes no backend (JPG, PNG, GIF; máx. 5MB; até 10 anexos)
- [x] Imagens armazenadas como BYTEA no PostgreSQL (MinIO como etapa futura)
- [x] Endpoint de download de anexo (GET /api/v1/ocorrencias/{protocolo}/anexos/{id})
- [x] Tela de ocorrências com lista + painel de detalhes
- [x] Upload de fotos na tela com preview e validação client-side
- [x] Exclusão restrita a ADMIN e SINDICO
- [x] Número de protocolo automático gerado no servidor

**Entregáveis:** Ocorrências com fotos armazenadas no banco.

---

### FASE 5 — Prestadores e Agendamentos (Semanas 12-14)

**Objetivo:** Módulos de prestadores com categorização e agendamentos com calendário.

**Prestadores** ✅ CONCLUÍDO:

- [x] Entities: PerfilPrestador, Prestador com enums CategoriaPrestador, Periodicidade, LocalServico
- [x] Auto-criação de PerfilPrestador por RG na primeira visita
- [x] Auto-lookup de Morador por bloco+apartamento quando local = APARTAMENTO
- [x] Filtros: termo (empresa/prestador), categoria, período (início/fim)
- [x] Filtros rápidos de período: Hoje, Ontem, 7 dias, 30 dias
- [x] Controle de acesso: exclusão bloqueada para SUBSINDICO; relatório PDF restrito a ADMIN+SINDICO
- [x] Frontend: PrestadoresComponent com formulário, tabela (12 colunas), painel de detalhes
- [x] Rota /prestadores com lazy loading

**Agendamentos** ✅ CONCLUÍDO:

- [x] Entity + Service + Controller
- [x] Flyway V9: tabelas `agendamentos`, `lista_convidados_agendamento`
- [x] Geração de código automático com prefixo `AG-`
- [x] Geração de link WhatsApp para Termo de Responsabilidade
- [x] Lookup de morador por bloco+apartamento
- [x] Filtros: status, período, morador, local
- [x] Frontend: AgendamentosComponent com formulário, tabela e painel de detalhes
- [x] Rota `/agendamentos` com lazy loading

**Entregáveis:** Operação completa de prestadores ✅ e agendamentos ✅.

---

### FASE 6 — Relatórios e Dashboard (Semanas 15-16)

**Objetivo:** Relatórios completos e dashboard executivo.

- [ ] Relatório de frequência de visitantes (ChartJS/Recharts)
- [ ] Relatório de visitas com filtros avançados
- [ ] Relatório de ex-moradores
- [ ] Relatório PDF de encomendas (paridade com desktop)
- [ ] Dashboard KPIs: visitantes do dia, encomendas pendentes, agendamentos
- [ ] Gráficos: visitas por hora do dia, por dia da semana
- [ ] Download CSV para todas as listagens

**Entregáveis:** Dashboard analítico e relatórios completos.

---

### FASE 7 — Funcionalidades Avançadas (Semanas 17-20)

**Objetivo:** Funcionalidades que superam o desktop.

- [ ] Portal do Morador (login separado, consultas próprias)
- [ ] Microsserviço Python de detecção de placas (FastAPI)
- [ ] WebSocket: notificações em tempo real (nova encomenda, visitante)
- [ ] Push Notifications (Web Push API)
- [ ] PWA offline parcial (last state cacheado)
- [ ] Integração SuperLógica API (sincronização de agendamentos)
- [ ] Aceite digital de Termo de Responsabilidade (link único por agendamento)

**Entregáveis:** Plataforma completa e diferenciada.

---

### FASE 8 — Qualidade, Performance e Go-Live (Semanas 21-24)

**Objetivo:** Produção estável com monitoramento.

- [ ] Testes E2E completos (Playwright)
- [ ] Testes de carga (k6 ou Gatling): 50 usuários simultâneos
- [ ] Performance tuning: índices PostgreSQL, query optimization
- [ ] Setup Kubernetes (minikube → GKE/EKS)
- [ ] Prometheus + Grafana: dashboards de métricas
- [ ] Loki: logs centralizados
- [ ] SLA definido e monitorado (uptime 99.9%)
- [ ] Runbook de operação e incidentes
- [ ] Treinamento dos usuários
- [ ] Go-live com rollout gradual (portaria piloto primeiro)

**Entregáveis:** Produção, monitoramento, treinamento. Sistema web em uso real.

---

## 9. ESTRATÉGIA DE MIGRAÇÃO DE DADOS

### 9.1 Abordagem: Big Bang com Período de Convivência

[Semanas 1-20]   Desktop continua em produção
[Semana 21]      Script de migração executado (SQLite → PostgreSQL)
[Semanas 21-24]  Ambos sistemas ativos (web + desktop lendo o mesmo dado)
[Semana 24+]     Desktop descomissionado, apenas web

### 9.2 Script de Migração

```java
// Ferramenta: Java CLI standalone (sem Spring)
public class MigradorSQLiteParaPostgres {

    public static void main(String[] args) {
        // 1. Conectar ao SQLite local
        try (Connection sqlite = DriverManager.getConnection("jdbc:sqlite:" + args[0]);
             Connection postgres = DriverManager.getConnection(args[1])) {

            // 2. Migrar em ordem (respeitando FK)
            migrarTabela(sqlite, postgres, "condominios",  new CondominioMapper());
            migrarTabela(sqlite, postgres, "usuarios",     new UsuarioMapper());
            migrarTabela(sqlite, postgres, "moradores",    new MoradorMapper());
            migrarTabela(sqlite, postgres, "visitantes",   new VisitanteMapper());
            migrarTabela(sqlite, postgres, "encomendas",   new EncomendaMapper());
            migrarTabela(sqlite, postgres, "ocorrencias",  new OcorrenciaMapper());
            migrarAnexosBlobParaMinIO(sqlite, postgres);  // Caso especial: BLOB → S3
            // ... demais tabelas

            System.out.println("Migração concluída com sucesso!");
        }
    }

    private static void migrarAnexosBlobParaMinIO(...) {
        // Lê BLOB do SQLite
        // Faz upload no MinIO
        // Salva URL no PostgreSQL
    }
}
```

### 9.3 Conversão de IDs

O desktop usa IDs `INTEGER AUTOINCREMENT`. A web usará `UUID`. O mapeamento será feito em uma tabela transitória:

```sql
CREATE TABLE id_mapping_legacy (
    entidade    VARCHAR(50),
    id_antigo   INTEGER,
    id_novo     UUID,
    PRIMARY KEY (entidade, id_antigo)
);
```

---

## 10. INFRAESTRUTURA E DEVOPS

### 10.1 Docker Compose — Desenvolvimento Local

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

  backend:
    build: ./backend
    ports: ["8080:8080"]
    environment:
      SPRING_DATASOURCE_URL: jdbc:postgresql://postgres:5432/portaria_dev
      SPRING_REDIS_HOST: redis
      MINIO_URL: http://minio:9000
    depends_on: [postgres, redis, minio]

  frontend:
    build: ./frontend
    ports: ["3000:3000"]
    environment:
      NEXT_PUBLIC_API_URL: http://localhost:8080
    depends_on: [backend]
```

### 10.2 Pipeline CI/CD (GitHub Actions)

```yaml
# .github/workflows/main.yml
name: CI/CD Pipeline
on: [push, pull_request]

jobs:
  backend:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-java@v4
        with: { java-version: '25' }
      - run: mvn verify                     # build + tests
      - run: mvn dependency-check:check     # OWASP CVE scan
      - uses: docker/build-push-action@v5

  frontend:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-node@v4
        with: { node-version: '20' }
      - run: npm ci && npm run build
      - run: npm run lint && npm run test
      - run: npx playwright test           # E2E tests

  deploy:
    needs: [backend, frontend]
    if: github.ref == 'refs/heads/main'
    runs-on: ubuntu-latest
    steps:
      - run: kubectl apply -f k8s/
```

### 10.3 Kubernetes — Produção

```yaml
# k8s/backend/deployment.yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: portaria-backend
spec:
  replicas: 2              # Horizontal scaling
  selector:
    matchLabels:
      app: portaria-backend
  template:
    spec:
      containers:
      - name: backend
        image: ghg/portaria-backend:latest
        resources:
          requests: { memory: "512Mi", cpu: "500m" }
          limits:   { memory: "1Gi",   cpu: "1" }
        livenessProbe:
          httpGet: { path: /actuator/health/liveness, port: 8080 }
        readinessProbe:
          httpGet: { path: /actuator/health/readiness, port: 8080 }
```

---

## 11. QUALIDADE E TESTES

| Tipo | Cobertura Mínima |
|------|------------------|

| Testes unitários (Services) | 80% |
| Testes de integração (Controllers) | 70% |
| Testes E2E (fluxos críticos) | 10 cenários core |

### 11.3 Testes E2E Críticos (Playwright)

1. Login como porteiro → Registrar visitante → Registrar saída
2. Login como porteiro → Registrar encomenda → Enviar notificação WhatsApp
3. Login como porteiro → Criar ocorrência → Adicionar foto
4. Login como admin → Gerar relatório PDF de encomendas
5. Login como síndico → Criar agendamento → Visualizar calendário
6. Login como morador → Consultar encomendas pendentes (portal)
7. Tentativa de login com senha errada (bloqueio por rate limiting)
8. Upload de arquivo inválido em ocorrência (deve rejeitar)

### 11.4 Testes de Carga

- **Ferramenta:** k6
- **Cenário:** 50 porteiros simultâneos registrando visitantes
- **Meta:** P95 < 500ms, zero erros 5xx
- **Pré-go-live obrigatório**

---

## 12. RISCOS E MITIGAÇÕES

| Risco | Probabilidade | Impacto | Mitigação |
|-------|---------------|---------|-----------|

| Perda de dados na migração SQLite→PG | Baixa | Alto | Script testado em staging, backup completo antes |
| Resistência dos porteiros (mudança de interface) | Média | Médio | Protótipo com usuários reais na Fase 1, treinamento gradual |
| Performance inadequada com concorrência | Baixa | Alto | Testes de carga antes do go-live, índices otimizados |
| Microsserviço de placas instável | Média | Baixo | Sempre tem modo fallback/stub como no desktop |
| Dependência do wa.me (WhatsApp) mudar | Baixa | Médio | Encapsular em service, fácil trocar para API oficial |
| Custos de cloud acima do esperado | Média | Médio | Começar self-hosted (VPS), migrar para cloud gradualmente |
| LGPD: dados de visitantes/moradores | Alta | Alto | Consent management, dados mínimos, criptografia em repouso |

---

## 13. ESTIMATIVAS E PRIORIDADES

### 13.1 Timeline Resumida

| Fase | Duração | Módulos |
|------|---------|---------|

| 0 — Infraestrutura | 2 semanas | Setup, CI/CD, banco |
| 1 — Auth | 2 semanas | Login, segurança, layout |
| 2 — Moradores | 2 semanas | CRUD moradores, veículos |
| 3 — Visitantes + Encomendas | 3 semanas | Core operacional da portaria |
| 4 — Ocorrências | 2 semanas | Upload de fotos, MinIO |
| 5 — Prestadores + Agendamentos | 3 semanas | Categorias, calendário |
| 6 — Relatórios | 2 semanas | Dashboard, PDFs, KPIs |
| 7 — Funcionalidades Avançadas | 4 semanas | Portal morador, PWA, placas |
| 8 — Go-Live | 4 semanas | Testes, performance, produção |
| **TOTAL** | **~24 semanas** | **Plataforma completa** |

### 13.2 MVP (Viável para uso na portaria) — Fases 0 a 5

Com as fases 0 a 5 concluídas (~14 semanas), o sistema já cobre todas as operações diárias críticas da portaria:

- ✅ Login e perfis de acesso
- ✅ Moradores cadastrados
- ✅ Visitantes: entrada e saída
- ✅ Encomendas com notificação WhatsApp
- ✅ Ocorrências com fotos
- ✅ Prestadores e agendamentos

### 13.3 Prioridade das Funcionalidades

| Prioridade | Funcionalidade |
|------------|----------------|

| 🔴 P0 — Crítico | Auth, Moradores, Visitantes, Encomendas |
| 🟠 P1 — Importante | Ocorrências, Prestadores, Relatórios básicos |
| 🟡 P2 — Relevante | Agendamentos, Dashboard, PDF |
| 🟢 P3 — Desejável | Portal Morador, PWA, Detecção Placas Web |
| ⚪ P4 — Futuro | Integração SuperLógica, Push Notifications, ML placas |

---

## APÊNDICE A — Estrutura de Repositórios Sugerida

GitHub Organization: GilmarGomes12/

portaria-web/                   (Monorepo principal)
├── backend/                    (Spring Boot 3.5, Java 25)
├── frontend/                   (Next.js 15, TypeScript)
├── ocr-service/                (FastAPI + Python, detecção de placas)
├── migrador/                   (Ferramenta CLI de migração)
├── k8s/                        (Manifests Kubernetes)
├── docker-compose.yml          (Ambiente de desenvolvimento)
└── docs/                       (Documentação técnica)

---

## APÊNDICE B — Decisões Arquiteturais Registradas (ADRs)

| ADR | Decisão | Justificativa |
|-----|---------|---------------|

| ADR-001 | PostgreSQL em vez de MySQL | Suporte nativo a UUID, JSONB, melhor performance com concorrência |
| ADR-002 | Next.js em vez de Angular/Vue | SSR nativo, App Router, melhor DX, mercado crescente |
| ADR-003 | JWT stateless em vez de sessão | Escalabilidade horizontal, sem servidor de sessão centralizado |
| ADR-004 | MinIO em vez de BLOB no banco | Performance, custo, backup independente, CDN-ready |
| ADR-005 | Monorepo em vez de repos separados | Facilidade de desenvolvimento local, versionamento sincronizado |
| ADR-006 | Flyway em vez de Liquibase | Menor curva de aprendizado, SQL puro mais legível |
| ADR-007 | Zustand em vez de Redux | Menos boilerplate, adequado para o tamanho do projeto |
| ADR-008 | UUID em vez de AUTO_INCREMENT | Evita colisão em multi-tenant, melhor para APIs públicas |

---

## APÊNDICE C — Glossário

| Termo | Definição |
|-------|-----------|

| **Desktop** | Sistema atual Java Swing (v1.7.0) |
| **Web** | Nova plataforma web (v2.0) |
| **Tenant** | Um condomínio = um tenant no sistema multi-tenant |
| **MinIO** | Object storage compatível com S3 para auto-hospedagem |
| **PWA** | Progressive Web App — web com comportamento de app nativo |
| **BLOB** | Binary Large Object — como imagens estão armazenadas no desktop |
| **Magic Bytes** | Bytes iniciais de um arquivo que identificam seu tipo real |
| **ADR** | Architectural Decision Record — registro de decisão arquitetural |
| **RBAC** | Role-Based Access Control — controle de acesso por perfil |
| **SaaS** | Software as a Service — modelo de entrega via web |

---

*Documento preparado com base na análise completa do Sistema de Portaria v1.7.0*
*Todas as funcionalidades do desktop foram mapeadas e priorizadas neste plano.*
*Próxima etapa recomendada: Validação deste documento com stakeholders e início da Fase 0.*
