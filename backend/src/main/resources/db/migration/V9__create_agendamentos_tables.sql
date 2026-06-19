-- V9: Módulo de Agendamentos
-- Tabelas: agendamentos, documentos_agendamento
-- Data: 2026-03-24

-- ── Tabela principal de agendamentos ────────────────────────────────────────
CREATE TABLE agendamentos (
    id               BIGSERIAL    PRIMARY KEY,
    codigo           VARCHAR(30)  NOT NULL UNIQUE,
    nome_morador     VARCHAR(150) NOT NULL,
    bloco            VARCHAR(10)  NOT NULL,
    apartamento      VARCHAR(10)  NOT NULL,
    data_reserva     DATE         NOT NULL,
    local_reserva    VARCHAR(100) NOT NULL,
    periodo          VARCHAR(20)  NOT NULL
        CHECK (periodo IN ('MANHA', 'TARDE', 'NOITE')),
    telefone_contato VARCHAR(20),
    email_contato    VARCHAR(255),
    observacoes      TEXT,
    status           VARCHAR(20)  NOT NULL DEFAULT 'ATIVO'
        CHECK (status IN ('ATIVO', 'CANCELADO')),
    morador_id       BIGINT       REFERENCES moradores(id) ON DELETE SET NULL,
    criado_em        TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,
    atualizado_em    TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_agendamentos_codigo        ON agendamentos(codigo);
CREATE INDEX idx_agendamentos_data_reserva  ON agendamentos(data_reserva);
CREATE INDEX idx_agendamentos_nome_morador  ON agendamentos(nome_morador);
CREATE INDEX idx_agendamentos_morador_id    ON agendamentos(morador_id);
CREATE INDEX idx_agendamentos_local_periodo ON agendamentos(local_reserva, data_reserva, periodo);

-- ── Documentos oficiais (Termo e Regulamento) ────────────────────────────────
CREATE TABLE documentos_agendamento (
    id              BIGSERIAL   PRIMARY KEY,
    tipo            VARCHAR(30) NOT NULL
        CHECK (tipo IN ('TERMO_RESPONSABILIDADE', 'REGULAMENTO')),
    nome_arquivo    VARCHAR(255) NOT NULL,
    conteudo_pdf    BYTEA        NOT NULL,
    tamanho_bytes   BIGINT       NOT NULL,
    data_upload     TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,
    usuario_upload  VARCHAR(150) NOT NULL,
    versao          INTEGER      NOT NULL DEFAULT 1,
    ativo           BOOLEAN      NOT NULL DEFAULT TRUE
);

CREATE INDEX idx_documentos_agendamento_tipo  ON documentos_agendamento(tipo);
CREATE INDEX idx_documentos_agendamento_ativo ON documentos_agendamento(ativo);
