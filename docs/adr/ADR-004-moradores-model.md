# ADR-004 — Modelo de Dados do Módulo Moradores

**Status:** Aceito
**Data:** 23 de março de 2026
**Autores:** Equipe Portaria Web

---

## Contexto

O módulo de Moradores é o primeiro módulo de negócio implementado na Fase 2.
A tela de referência é o formulário "Registro de Morador" do sistema desktop v1.7.0 (Swing/SQLite),
que concentra todas as informações do morador numa única tela.

---

## Decisão: três tabelas relacionadas

| Tabela | Propósito |
|--------|-----------|

| `moradores` | Dados do titular (proprietário ou locatário), cônjuge, contato de emergência, animais, observações |
| `ocupantes_unidade` | Dependentes/moradores adicionais da unidade (n:1 com morador) |
| `veiculos` | Veículos vinculados ao morador (n:1 com morador) |

Alternativa considerada: usar colunas JSONB para ocupantes e veículos.  
**Rejeitada** porque dificulta consultas por placa de veículo (uso em controle de acesso) e
inviabiliza validações de unicidade futuras.

---

## Decisão: soft-delete em vez de exclusão física

O campo `ativo BOOLEAN NOT NULL DEFAULT TRUE` em `moradores` é setado para `false`
ao "excluir". Isso preserva o histórico para ex-moradores e auditoria.
Será aproveitado pelo módulo de Ex-Moradores (Fase futura).

---

## Decisão: controle de acesso por perfil

| Operação | Perfis permitidos |
|----------|-------------------|

| Consultar / listar | Todos os perfis autenticados |
| Criar / Editar | ADMIN, SINDICO, SUBSINDICO |
| Desativar (excluir) | ADMIN, SINDICO |

Implementado via `@PreAuthorize` no `MoradorController` + `@EnableMethodSecurity`
já habilitado no `SecurityConfig`.

---

## Decisão: validação de entrada no backend

Todos os campos do `MoradorRequest` usam anotações Bean Validation:

- `@NotBlank` + `@Size(max)` em campos de texto para prevenir payloads excessivos
- `@Email` em endereços de e-mail
- `@Min(0) @Max(99)` em `quantidadeAnimais`
- `@Valid` em listas aninhadas (`ocupantes`, `veiculos`)

Erros de validação retornam HTTP 422 tratados pelo `GlobalExceptionHandler` existente.

---

## Decisão: Angular FormArray para ocupantes e veículos

O formulário Angular usa `FormArray` para permitir número dinâmico de
ocupantes e veículos, sem limitações artificiais de 3/2 linhas da versão desktop.
A lista cresce/encolhe conforme o usuário adiciona ou remove itens.

---

## Consequências

- **Positivas:** consultas por placa, busca por nome/bloco/apto, histórico de ex-moradores preservado.
- **Negativas:** joins nas consultas de detalhe (mitigado com `FetchType.LAZY` + `@Transactional`).
- **Futuro:** índice em `veiculos.placa` já criado para a feature de controle de acesso por veículo.
