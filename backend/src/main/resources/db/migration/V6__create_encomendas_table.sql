-- =============================================================================
-- V6: Módulo de Encomendas
-- Tabela: encomendas
-- =============================================================================

CREATE TABLE encomendas (
    id                      BIGSERIAL       PRIMARY KEY,

    -- Identificação
    protocolo               VARCHAR(30)     NOT NULL UNIQUE,
    data_hora_recebimento   TIMESTAMPTZ     NOT NULL DEFAULT NOW(),

    -- Destinatário
    nome_destinatario       VARCHAR(150)    NOT NULL,
    bloco                   VARCHAR(10)     NOT NULL,
    apartamento             VARCHAR(10)     NOT NULL,
    telefone                VARCHAR(20),

    -- Dados da encomenda
    tipo_encomenda          VARCHAR(20)     NOT NULL DEFAULT 'PACOTE'
                                            CHECK (tipo_encomenda IN ('PACOTE', 'CARTA', 'OBJETO_GRANDE')),
    codigo_rastreio         VARCHAR(100),
    empresa_entrega         VARCHAR(100),
    nome_entregador         VARCHAR(150),
    rg_entregador           VARCHAR(15),

    -- Portaria
    nome_porteiro           VARCHAR(150)    NOT NULL,
    observacoes             TEXT,

    -- Retirada
    quem_retirou            VARCHAR(150),
    data_hora_retirada      TIMESTAMPTZ,

    -- FK para morador (opcional — vinculação automática por bloco+apartamento)
    morador_id              BIGINT          REFERENCES moradores(id) ON DELETE SET NULL,

    -- Controle
    criado_em               TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    atualizado_em           TIMESTAMPTZ     NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_encomendas_protocolo         ON encomendas (protocolo);
CREATE INDEX idx_encomendas_nome_destinatario ON encomendas (nome_destinatario);
CREATE INDEX idx_encomendas_data_recebimento  ON encomendas (data_hora_recebimento);
CREATE INDEX idx_encomendas_pendentes         ON encomendas (data_hora_recebimento) WHERE quem_retirou IS NULL;
CREATE INDEX idx_encomendas_morador_id        ON encomendas (morador_id);
CREATE INDEX idx_encomendas_bloco_apto        ON encomendas (bloco, apartamento);
