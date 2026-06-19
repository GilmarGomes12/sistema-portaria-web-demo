-- =============================================================================
-- V5: Módulo de Visitantes
-- Tabelas: perfis_visitante, visitas
-- =============================================================================

-- Perfil reutilizável do visitante (dados cadastrais permanentes)
CREATE TABLE perfis_visitante (
    id          BIGSERIAL       PRIMARY KEY,
    nome        VARCHAR(150)    NOT NULL,
    rg          VARCHAR(30),
    telefone    VARCHAR(20),
    criado_em   TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    atualizado_em TIMESTAMPTZ   NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_perfil_visitante_nome ON perfis_visitante (nome);
CREATE INDEX idx_perfil_visitante_rg   ON perfis_visitante (rg);

-- =============================================================================

-- Registro pontual de cada visita
CREATE TABLE visitas (
    id              BIGSERIAL       PRIMARY KEY,
    codigo          VARCHAR(50)     NOT NULL UNIQUE,

    -- Destino da visita
    bloco           VARCHAR(10)     NOT NULL,
    apartamento     VARCHAR(10)     NOT NULL,

    -- Datas e horários
    data_visita     DATE            NOT NULL DEFAULT CURRENT_DATE,
    hora_entrada    TIME            NOT NULL DEFAULT LOCALTIME,
    hora_saida      TIME,

    -- Autorização e observações
    quem_autorizou  VARCHAR(150)    NOT NULL,
    observacoes     TEXT,

    -- Relacionamentos opcionais
    perfil_id       BIGINT          REFERENCES perfis_visitante(id) ON DELETE SET NULL,
    morador_id      BIGINT          REFERENCES moradores(id)        ON DELETE SET NULL,

    -- Nome desnormalizado (mantém referência mesmo se perfil for removido)
    nome_visitante  VARCHAR(150)    NOT NULL,

    -- Controle
    criado_em       TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    atualizado_em   TIMESTAMPTZ     NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_visitas_codigo       ON visitas (codigo);
CREATE INDEX idx_visitas_data         ON visitas (data_visita);
CREATE INDEX idx_visitas_nome         ON visitas (nome_visitante);
CREATE INDEX idx_visitas_bloco_apto   ON visitas (bloco, apartamento);
CREATE INDEX idx_visitas_perfil_id    ON visitas (perfil_id);
CREATE INDEX idx_visitas_morador_id   ON visitas (morador_id);
