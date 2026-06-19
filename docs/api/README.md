# API — Contratos e Especificações

A especificação OpenAPI 3 é gerada automaticamente pelo **SpringDoc** durante o build do backend.

## Acessar em desenvolvimento

- **Swagger UI:** `http://localhost:8080/swagger-ui.html`
- **JSON raw:** `http://localhost:8080/v3/api-docs`
- **YAML raw:** `http://localhost:8080/v3/api-docs.yaml`

---

## Endpoints implementados

### Auth (`/api/v1/auth`)

| Método | Endpoint | Autenticação | Descrição |
|--------|----------|--------------|-----------|

| POST | `/api/v1/auth/login` | Pública | Retorna `accessToken` + `refreshToken` |
| POST | `/api/v1/auth/refresh` | Bearer refreshToken | Gera novo `accessToken` |
| POST | `/api/v1/auth/logout` | Bearer accessToken | Invalida tokens no cliente |
| POST | `/api/v1/auth/usuarios` | Bearer (ADMIN) | Cria novo usuário |
| GET  | `/api/v1/auth/usuarios` | Bearer (ADMIN) | Lista todos os usuários |
| PUT  | `/api/v1/auth/usuarios/{id}` | Bearer (ADMIN) | Atualiza usuário |
| DELETE | `/api/v1/auth/usuarios/{id}` | Bearer (ADMIN) | Remove usuário |
| POST | `/api/v1/auth/forgot-password` | Pública | Envia código de recuperação de senha |
| POST | `/api/v1/auth/reset-password` | Pública | Redefine senha com código |

#### Perfis de usuário disponíveis

| Valor | Descrição |
|-------|-----------|

| `ADMIN` | Administrador do sistema |
| `SINDICO` | Síndico do condomínio |
| `SUBSINDICO` | Subsíndico do condomínio |
| `PORTEIRO` | Operador da portaria |
| `ZELADOR` | Zelador do condomínio |

#### Exemplo — Login

```http
POST http://localhost:8080/api/v1/auth/login
Content-Type: application/json

{
  "email": "admin@portaria.local",
  "senha": "Admin@123"
}
```

Resposta `200 OK`:

```json
{
  "accessToken": "<jwt>",
  "refreshToken": "<jwt>",
  "tokenType": "Bearer",
  "expiresIn": 900000,
  "nome": "Administrador",
  "perfil": "ADMIN"
}
```

## Estrutura do frontend

src/app/
├── core/
│   ├── models/auth.models.ts       # LoginRequest, LoginResponse, PerfilUsuario
│   ├── services/
│   │   ├── auth.service.ts         # Login, logout, refresh, signal usuarioLogado
│   │   ├── token.service.ts        # localStorage (SSR-safe)
│   │   └── theme.service.ts        # Tema claro/escuro (Signal + localStorage)
│   ├── interceptors/
│   │   └── auth.interceptor.ts     # JWT no header + refresh automático no 401
│   └── guards/
│       └── auth.guard.ts           # authGuard + roleGuard(...perfis)
├── features/
│   ├── auth/login/               # Tela de login (Reactive Forms + Material)
│   └── dashboard/                # Dashboard placeholder (Fase 1)
└── layout/
    └── shell/                    # ShellComponent — Sidenav + Toolbar

## Proxy de desenvolvimento

O arquivo `proxy.conf.json` redireciona `/api/*` para `http://localhost:8080`,
evitando problemas de CORS em desenvolvimento:

```json
{ "/api": { "target": "http://localhost:8080", "changeOrigin": true } }
```

---

## Estrutura do frontend (atualizada — módulo Ex-Moradores incluído)

src/app/
├── core/
│   ├── models/
│   │   ├── auth.models.ts          # LoginRequest, LoginResponse, PerfilUsuario
│   │   ├── morador.models.ts       # Morador, ExMoradorResumo, Veiculo, OcupanteUnidade, PageResponse
│   │   ├── visitante.models.ts     # PerfilVisitante, Visita, VisitaResumo
│   │   ├── encomenda.models.ts     # Encomenda, EncomendaResumo, EncomendaRequest
│   │   ├── ocorrencia.models.ts    # Ocorrencia, AnexoOcorrencia, OcorrenciaRequest
│   │   └── prestador.models.ts     # PerfilPrestador, Prestador, enums + labels
│   ├── services/
│   │   ├── auth.service.ts         # login/logout/refresh, signal usuarioLogado
│   │   ├── token.service.ts        # localStorage SSR-safe
│   │   ├── theme.service.ts        # Tema claro/escuro — Signal + persiste no localStorage
│   │   ├── morador.service.ts      # HTTP CRUD moradores + listarExMoradores() + reativar()
│   │   ├── visitante.service.ts    # HTTP CRUD visitas + perfis
│   │   ├── encomenda.service.ts    # HTTP CRUD encomendas + notificar
│   │   ├── ocorrencia.service.ts   # HTTP CRUD ocorrências + upload/download anexos
│   │   └── prestador.service.ts    # HTTP CRUD prestadores + perfis
│   ├── interceptors/
│   │   └── auth.interceptor.ts     # JWT no header + refresh automático no 401
│   └── guards/
│       └── auth.guard.ts           # authGuard + roleGuard(...perfis)
├── features/
│   ├── auth/login/                 # Tela de login (Reactive Forms + Material)
│   ├── dashboard/                  # Dashboard placeholder
│   ├── moradores/                  # CRUD moradores com veículos e ocupantes
│   ├── ex-moradores/               # Consulta de ex-moradores + reativação
│   ├── visitantes/                 # Registro entrada/saída, busca, perfis
│   ├── encomendas/                 # Registro, retirada, notificação WhatsApp
│   ├── ocorrencias/                # Registro com upload de fotos, painel de detalhes
│   ├── prestadores/                # Entrada/saída, perfis, filtros rápidos por período
│   └── agendamentos/               # Reserva de áreas comuns, WhatsApp
└── layout/
    └── shell/                      # ShellComponent — Sidenav + Toolbar + toggle de tema

---

---

### Moradores (`/api/v1/moradores`) — Fase 2

| Método | Endpoint | Perfis | Descrição |
|--------|----------|--------|-----------|

| GET | `/api/v1/moradores` | Todos autenticados | Lista moradores ativos com paginação (`?page=&size=&termo=`) |
| GET | `/api/v1/moradores/{id}` | Todos autenticados | Detalhe de morador |
| GET | `/api/v1/moradores/unidade` | Todos autenticados | Busca morador ativo por `?bloco=&apartamento=` |
| POST | `/api/v1/moradores` | ADMIN, SINDICO, SUBSINDICO | Cadastra morador com veículos e ocupantes |
| PUT | `/api/v1/moradores/{id}` | ADMIN, SINDICO, SUBSINDICO | Atualiza morador |
| DELETE | `/api/v1/moradores/{id}` | ADMIN, SINDICO | Soft-delete: registra `ativo=false`, `data_saida` e `motivo_saida="Exclusão manual pelo sistema"` |

### Ex-Moradores (`/api/v1/moradores/ex-moradores`)

| Método | Endpoint | Perfis | Descrição |
|--------|----------|--------|-----------|

| GET | `/api/v1/moradores/ex-moradores` | ADMIN, SINDICO, SUBSINDICO | Lista ex-moradores (inativos) com paginação (`?page=&size=&termo=`) |
| PATCH | `/api/v1/moradores/{id}/reativar` | ADMIN, SINDICO | Reativa ex-morador (limpa `data_saida` e `motivo_saida`) |

**Campos retornados em `ExMoradorResumoResponse`:**

| Campo | Tipo | Descrição |
|-------|------|-----------|

| `id` | Long | Identificador |
| `bloco` | String | Bloco do apartamento |
| `apartamento` | String | Número do apartamento |
| `nome` | String | Nome do ex-morador |
| `tipoOcupacao` | String | `PROPRIETARIO` ou `LOCATARIO` |
| `dataCadastro` | LocalDate | Data de entrada no condomínio |
| `dataSaida` | OffsetDateTime | Data/hora em que foi desativado |
| `motivoSaida` | String | Motivo registrado na saída |

**Migration Flyway:**

- V10: adiciona `data_saida TIMESTAMPTZ` e `motivo_saida VARCHAR(255)` à tabela `moradores`

**Observações:**

- Nenhum dado é perdido na exclusão: todos os campos (cônjuge, ocupantes, veículos, animais) ficam preservados
- `data_saida` é registrada automaticamente com `OffsetDateTime.now()` no momento da exclusão
- `motivo_saida` padrão: `"Exclusão manual pelo sistema"` (suporta motivo customizado via sobrecarga do service)
- Reativação limpa `data_saida` e `motivo_saida` e restaura `ativo=true`

---

### Visitantes (`/api/v1/visitas` + `/api/v1/perfis-visitante`) — Fase 3

| Método | Endpoint | Perfis | Descrição |
|--------|----------|--------|-----------|

| GET | `/api/v1/visitas` | Todos autenticados | Lista visitas com paginação (`?page=&size=&termo=`) |
| POST | `/api/v1/visitas` | ADMIN, SINDICO, SUBSINDICO, PORTEIRO, ZELADOR | Registra entrada de visitante |
| PUT | `/api/v1/visitas/{id}` | ADMIN, SINDICO, SUBSINDICO, PORTEIRO, ZELADOR | Edita dados da visita |
| PATCH | `/api/v1/visitas/{id}/saida` | ADMIN, SINDICO, SUBSINDICO, PORTEIRO, ZELADOR | Registra hora de saída (409 se já registrada) |
| DELETE | `/api/v1/visitas/{id}` | ADMIN, SINDICO, PORTEIRO, ZELADOR | Exclui visita (**SUBSINDICO não pode excluir**) |
| GET | `/api/v1/perfis-visitante` | Todos autenticados | Lista perfis de visitantes frequentes |
| POST | `/api/v1/perfis-visitante` | ADMIN, SINDICO, SUBSINDICO, PORTEIRO, ZELADOR | Cadastra perfil de visitante |
| PUT | `/api/v1/perfis-visitante/{id}` | ADMIN, SINDICO, SUBSINDICO, PORTEIRO, ZELADOR | Atualiza perfil |

**Observações Fase 3 — Visitantes:**

- `codigo` da visita: 8 caracteres UUID gerado automaticamente pelo servidor se não enviado
- `dataVisita` e `horaEntrada` assumem data/hora atual se não informados no POST
- Tabelas Flyway: `perfis_visitante` (V5), `visitas` (V5)

---

### Encomendas (`/api/v1/encomendas`)

| Método | Endpoint | Perfis | Descrição |
|--------|----------|--------|-----------|

| GET | `/api/v1/encomendas` | Todos autenticados | Lista encomendas (`?page=&size=&termo=&status=pendente`) |
| GET | `/api/v1/encomendas/{id}` | Todos autenticados | Detalhe de encomenda |
| POST | `/api/v1/encomendas` | Todos autenticados | Registra nova encomenda (protocolo gerado automaticamente) |
| PUT | `/api/v1/encomendas/{id}` | Todos autenticados | Edita dados da encomenda |
| PATCH | `/api/v1/encomendas/{id}/retirada` | Todos autenticados | Registra retirada (quem retirou + data/hora) |
| PATCH | `/api/v1/encomendas/{id}/notificar` | Todos autenticados | Gera link WhatsApp `wa.me` com mensagem pré-formatada |
| DELETE | `/api/v1/encomendas/{id}` | **ADMIN, SINDICO** | Exclui encomenda |

**Observações:**

- Protocolo: gerado automaticamente no servidor (UUID curto)
- Listagem padrão filtra `status=pendente` ao abrir a tela
- Tabela Flyway: `encomendas` (V6)

---

### Ocorrências (`/api/v1/ocorrencias`)

| Método | Endpoint | Perfis | Descrição |
|--------|----------|--------|-----------|

| GET | `/api/v1/ocorrencias` | Todos autenticados | Lista ocorrências (`?page=&size=&termo=`) |
| GET | `/api/v1/ocorrencias/{protocolo}` | Todos autenticados | Detalhe com anexos |
| POST | `/api/v1/ocorrencias` | Todos autenticados | Registra ocorrência + fotos (`multipart/form-data`, até 10 imagens, 5 MB cada) |
| GET | `/api/v1/ocorrencias/{protocolo}/anexos/{id}` | Todos autenticados | Download/exibição de imagem (inline, `Content-Type: image/*`) |
| DELETE | `/api/v1/ocorrencias/{protocolo}` | **ADMIN, SINDICO** | Exclui ocorrência e todos os seus anexos |

**Observações:**

- Número de protocolo: gerado automaticamente (prefixo `OC-` + 6 dígitos)
- Tipos aceitos: `image/jpeg`, `image/png`, `image/gif` — validado por magic bytes
- Imagens armazenadas como BYTEA no PostgreSQL (MinIO em etapa futura)
- Tabelas Flyway: `ocorrencias`, `anexos_ocorrencia` (V7)

---

### Prestadores (`/api/v1/prestadores` + `/api/v1/perfis-prestador`)

#### Perfis de Prestador

| Método | Endpoint | Perfis | Descrição |
|--------|----------|--------|-----------|

| GET | `/api/v1/perfis-prestador` | Todos autenticados | Lista / busca perfis (`?termo=`) |
| POST | `/api/v1/perfis-prestador` | Todos autenticados | Cria perfil (ou auto-criado durante registro de entrada) |
| PUT | `/api/v1/perfis-prestador/{id}` | Todos autenticados | Atualiza perfil |
| PATCH | `/api/v1/perfis-prestador/{id}/desativar` | **ADMIN, SINDICO** | Desativa perfil (soft-delete) |

#### Registros de Entrada/Saída

| Método | Endpoint | Perfis | Descrição |
|--------|----------|--------|-----------|

| GET | `/api/v1/prestadores` | Todos autenticados | Lista registros (`?termo=&categoria=&inicio=&fim=&page=&size=`) |
| GET | `/api/v1/prestadores/{id}` | Todos autenticados | Detalhe completo com dados do perfil e morador |
| POST | `/api/v1/prestadores` | Todos autenticados | Registra entrada (auto-cria perfil por RG se não existir) |
| PATCH | `/api/v1/prestadores/{id}/saida` | Todos autenticados | Registra saída (`409` se já registrada) |
| PUT | `/api/v1/prestadores/{id}` | Todos autenticados | Edita registro |
| DELETE | `/api/v1/prestadores/{id}` | ADMIN, SINDICO, PORTEIRO, ZELADOR | Exclui registro (**SUBSINDICO não pode excluir**) |

**Enums disponíveis:**

| Enum | Valores |
|------|---------|

| `CategoriaPrestador` | `FUNCIONARIO_FIXO`, `FUNCIONARIO_EVENTUAL`, `PRESTADOR_CONDOMINIO`, `PRESTADOR_MANUTENCAO`, `PRESTADOR_ENTREGA`, `OUTROS` |
| `Periodicidade` | `DIARIA`, `SEMANAL`, `QUINZENAL`, `MENSAL`, `BIMESTRAL`, `ESPORADICA` |
| `LocalServico` | `APARTAMENTO`, `CONDOMINIO` |

**Observações:**

- Quando `localServico = APARTAMENTO`, campos `bloco` e `apartamento` são obrigatórios (HTTP 422 se ausentes)
- Morador é resolvido automaticamente por bloco+apartamento se existir no cadastro
- Tabelas Flyway: `perfis_prestador`, `prestadores` (V8)

---

## Exportar spec para este diretório

```bash
cd backend
./mvnw spring-boot:run &
sleep 15
curl -s http://localhost:8080/v3/api-docs.yaml -o ../docs/api/openapi.yaml
kill %1
```

O arquivo `openapi.yaml` exportado pode ser usado com ferramentas como **Swagger Editor**, **Redoc** ou **Postman**.
