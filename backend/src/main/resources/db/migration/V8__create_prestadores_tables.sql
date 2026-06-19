-- =============================================================================
-- V8: Módulo de Prestadores de Serviço (Fase 3)
-- Tabelas: perfis_prestador, prestadores
-- =============================================================================

-- Perfil permanente e reutilizável do prestador
CREATE TABLE perfis_prestador (
    id              BIGSERIAL       PRIMARY KEY,

    -- Identificação
    nome_empresa    VARCHAR(150)    NOT NULL,
    nome_prestador  VARCHAR(150)    NOT NULL,
    rg              VARCHAR(30)     NOT NULL UNIQUE,
    telefone        VARCHAR(20)     NOT NULL,

    -- Classificação
    categoria       VARCHAR(30)     NOT NULL DEFAULT 'OUTROS'
                                    CHECK (categoria IN (
                                        'FUNCIONARIO_FIXO',
                                        'FUNCIONARIO_EVENTUAL',
                                        'PRESTADOR_CONDOMINIO',
                                        'PRESTADOR_MANUTENCAO',
                                        'PRESTADOR_ENTREGA',
                                        'OUTROS'
                                    )),
    periodicidade   VARCHAR(20)     NOT NULL DEFAULT 'ESPORADICA'
                                    CHECK (periodicidade IN (
                                        'DIARIA','SEMANAL','QUINZENAL',
                                        'MENSAL','BIMESTRAL','ESPORADICA'
                                    )),
    servico_padrao  VARCHAR(200),

    -- Controle
    observacoes     TEXT,
    ativo           BOOLEAN         NOT NULL DEFAULT TRUE,
    total_visitas   INT             NOT NULL DEFAULT 0,
    ultima_visita   TIMESTAMPTZ,
    data_cadastro   TIMESTAMPTZ     NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_perfil_prestador_rg       ON perfis_prestador (rg);
CREATE INDEX idx_perfil_prestador_empresa  ON perfis_prestador (nome_empresa);
CREATE INDEX idx_perfil_prestador_nome     ON perfis_prestador (nome_prestador);
CREATE INDEX idx_perfil_prestador_ativo    ON perfis_prestador (ativo);

-- =============================================================================

-- Registro pontual de cada visita/execução de serviço
CREATE TABLE prestadores (
    id                  BIGSERIAL       PRIMARY KEY,

    -- Dados do prestador (desnormalizados para histórico resiliente)
    nome_prestador      VARCHAR(150)    NOT NULL,
    rg                  VARCHAR(30)     NOT NULL,
    telefone            VARCHAR(20)     NOT NULL,
    nome_empresa        VARCHAR(150),
    servico             VARCHAR(200),

    -- Destino do serviço
    local_servico       VARCHAR(20)     NOT NULL DEFAULT 'CONDOMINIO'
                                        CHECK (local_servico IN ('APARTAMENTO','CONDOMINIO')),
    bloco               VARCHAR(10),    -- NULL quando local = CONDOMINIO
    apartamento         VARCHAR(10),    -- NULL quando local = CONDOMINIO

    -- Temporalidade
    data_hora_entrada   TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    data_hora_saida     TIMESTAMPTZ,

    -- Autorização
    quem_autorizou      VARCHAR(150)    NOT NULL,
    observacoes         TEXT,

    -- Relacionamentos opcionais
    perfil_id           BIGINT          REFERENCES perfis_prestador(id) ON DELETE SET NULL,
    morador_id          BIGINT          REFERENCES moradores(id)        ON DELETE SET NULL,

    -- Controle
    criado_em           TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    atualizado_em       TIMESTAMPTZ     NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_prestadores_rg           ON prestadores (rg);
CREATE INDEX idx_prestadores_nome         ON prestadores (nome_prestador);
CREATE INDEX idx_prestadores_empresa      ON prestadores (nome_empresa);
CREATE INDEX idx_prestadores_entrada      ON prestadores (data_hora_entrada);
CREATE INDEX idx_prestadores_perfil_id    ON prestadores (perfil_id);
CREATE INDEX idx_prestadores_morador_id   ON prestadores (morador_id);
CREATE INDEX idx_prestadores_bloco_apto   ON prestadores (bloco, apartamento);
