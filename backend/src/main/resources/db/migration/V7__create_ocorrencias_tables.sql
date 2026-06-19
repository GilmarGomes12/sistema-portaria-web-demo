-- =============================================================================
-- V7: Módulo de Ocorrências
-- Tabelas: ocorrencias, anexos_ocorrencias
-- =============================================================================

CREATE TABLE ocorrencias (
    protocolo           VARCHAR(36)     PRIMARY KEY,             -- UUID v4
    data_hora           TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    nome_funcionario    VARCHAR(150)    NOT NULL,
    descricao           TEXT            NOT NULL,
    status              VARCHAR(20)     NOT NULL DEFAULT 'ATIVO'
                                        CHECK (status IN ('ATIVO', 'ENCERRADO')),
    criado_em           TIMESTAMPTZ     NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_ocorrencias_data_hora        ON ocorrencias (data_hora DESC);
CREATE INDEX idx_ocorrencias_nome_funcionario  ON ocorrencias (nome_funcionario);
CREATE INDEX idx_ocorrencias_status            ON ocorrencias (status);

-- =============================================================================

CREATE TABLE anexos_ocorrencias (
    id                      BIGSERIAL       PRIMARY KEY,
    protocolo_ocorrencia    VARCHAR(36)     NOT NULL
                                            REFERENCES ocorrencias(protocolo)
                                            ON DELETE CASCADE,
    imagem_blob             BYTEA           NOT NULL,
    nome_arquivo            VARCHAR(255)    NOT NULL,
    tipo_mime               VARCHAR(100)    NOT NULL
                                            CHECK (tipo_mime IN ('image/jpeg','image/png','image/gif')),
    tamanho_bytes           BIGINT          NOT NULL,
    data_upload             TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    descricao_anexo         VARCHAR(500),
    ordem_exibicao          INTEGER         NOT NULL DEFAULT 0
);

CREATE INDEX idx_anexos_protocolo ON anexos_ocorrencias (protocolo_ocorrencia);
