CREATE TABLE usuarios (
    id         BIGSERIAL PRIMARY KEY,
    nome       VARCHAR(150)        NOT NULL,
    email      VARCHAR(255)        NOT NULL UNIQUE,
    senha      VARCHAR(255)        NOT NULL,
    perfil     VARCHAR(20)         NOT NULL DEFAULT 'PORTEIRO',
    ativo      BOOLEAN             NOT NULL DEFAULT TRUE,
    criado_em  TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    atualizado_em TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- Usuário admin inicial (senha: Admin@123 — trocar no primeiro login)
INSERT INTO usuarios (nome, email, senha, perfil)
VALUES (
    'Administrador',
    'admin@portaria.local',
    '$2a$12$K9bHLrb8v5P6mHx9VZtPiOV7YnA1YdWLPKP5sdB7etB5HefJmqjhi',
    'ADMIN'
);
