-- =============================================================================
-- V4: Módulo de Moradores
-- Tabelas: moradores, ocupantes_unidade, veiculos
-- =============================================================================

CREATE TABLE moradores (
    id                      BIGSERIAL       PRIMARY KEY,

    -- Identificação da unidade
    bloco                   VARCHAR(10)     NOT NULL,
    apartamento             VARCHAR(10)     NOT NULL,
    tipo_ocupacao           VARCHAR(20)     NOT NULL CHECK (tipo_ocupacao IN ('PROPRIETARIO','LOCATARIO')),
    imobiliaria             VARCHAR(150),

    -- Dados do proprietário/locatário
    nome                    VARCHAR(150)    NOT NULL,
    data_nasc               DATE,
    fone_residencial        VARCHAR(20),
    fone_comercial          VARCHAR(20),
    celular                 VARCHAR(20),
    email                   VARCHAR(255),
    profissao               VARCHAR(100),

    -- Dados do cônjuge
    nome_conjuge            VARCHAR(150),
    data_nasc_conjuge       DATE,
    celular_conjuge         VARCHAR(20),
    fone_comercial_conjuge  VARCHAR(20),
    email_conjuge           VARCHAR(255),

    -- Contato de emergência
    contato_emergencia      VARCHAR(150),
    celular_emergencia      VARCHAR(20),

    -- Animais domésticos
    possui_animais          BOOLEAN         NOT NULL DEFAULT FALSE,
    quantidade_animais      SMALLINT,
    quais_animais           VARCHAR(255),

    -- Observações gerais
    observacoes             TEXT,

    -- Controle
    ativo                   BOOLEAN         NOT NULL DEFAULT TRUE,
    data_cadastro           DATE            NOT NULL DEFAULT CURRENT_DATE,
    criado_em               TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    atualizado_em           TIMESTAMPTZ     NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_moradores_bloco_apto    ON moradores (bloco, apartamento);
CREATE INDEX idx_moradores_nome          ON moradores (nome);
CREATE INDEX idx_moradores_ativo         ON moradores (ativo);

-- =============================================================================

CREATE TABLE ocupantes_unidade (
    id          BIGSERIAL   PRIMARY KEY,
    morador_id  BIGINT      NOT NULL REFERENCES moradores(id) ON DELETE CASCADE,
    nome        VARCHAR(150) NOT NULL,
    parentesco  VARCHAR(50),
    data_nasc   DATE,
    celular     VARCHAR(20)
);

CREATE INDEX idx_ocupantes_morador ON ocupantes_unidade (morador_id);

-- =============================================================================

CREATE TABLE veiculos (
    id          BIGSERIAL   PRIMARY KEY,
    morador_id  BIGINT      NOT NULL REFERENCES moradores(id) ON DELETE CASCADE,
    marca       VARCHAR(50),
    modelo      VARCHAR(50),
    cor         VARCHAR(30),
    placa       VARCHAR(10)
);

CREATE INDEX idx_veiculos_morador ON veiculos (morador_id);
CREATE INDEX idx_veiculos_placa   ON veiculos (placa);
