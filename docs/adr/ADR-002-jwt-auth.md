# ADR-002 — Autenticação com JWT (access + refresh token)

**Data:** 2026-03-06
**Status:** Aceito

## Contexto

A API precisa ser stateless para suportar escalabilidade horizontal e ser consumida tanto pelo frontend Angular quanto por integrações futuras.

## Decisão

Usar **JWT** com dois tokens:

- **Access token** — validade de 15 minutos, transportado no header `Authorization: Bearer <token>`
- **Refresh token** — validade de 7 dias, armazenado em cookie `HttpOnly; Secure; SameSite=Strict`

O **Redis** mantém a blacklist de tokens revogados (logout/invalidação imediata).

## Consequências

- **Positivas:** API stateless, revogação imediata via blacklist, superfície de ataque reduzida com cookie HttpOnly.
- **Negativas:** dependência do Redis para invalidação; rotação de chaves exige re-login de todos os usuários.
