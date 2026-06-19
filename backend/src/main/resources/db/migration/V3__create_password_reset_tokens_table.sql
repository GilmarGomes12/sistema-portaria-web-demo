CREATE TABLE tokens_reset_senha (
    id          BIGSERIAL PRIMARY KEY,
    email       VARCHAR(255) NOT NULL,
    codigo      VARCHAR(10)  NOT NULL,
    expira_em   TIMESTAMPTZ  NOT NULL,
    usado       BOOLEAN      NOT NULL DEFAULT FALSE,
    criado_em   TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_tokens_reset_email ON tokens_reset_senha(email);
CREATE INDEX idx_tokens_reset_codigo ON tokens_reset_senha(codigo);
