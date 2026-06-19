# ADR-001 — Migração de SQLite para PostgreSQL 16

**Data:** 2026-03-06
**Status:** Aceito

## Contexto

O sistema legado utilizava SQLite como banco de dados, armazenando inclusive imagens como BLOB. Com a migração para a web e necessidade de múltiplos usuários simultâneos, o SQLite deixou de ser adequado.

## Decisão

Adotar **PostgreSQL 16** como banco de dados principal e **MinIO** (compatível S3) para armazenamento de arquivos binários (imagens/documentos).

## Consequências

- **Positivas:** concorrência real, transações ACID robustas, suporte a JSONB, integração nativa com Spring Data JPA e Flyway.
- **Negativas:** requer serviço externo (Docker/servidor), necessidade de script de migração dos dados legados (`/migrador`).
