# ADR-003 — Angular 19 em vez de Next.js 15 como framework frontend

**Data:** 2026-03-06
**Status:** Aceito
**Substitui:** ADR-002 do PLANO_MIGRACAO_WEB_v2.0.md (que propunha Next.js)

## Contexto

O plano de migração original (v2.0) sugeria **Next.js 15 (React 19)** com shadcn/ui, Tailwind CSS e Zustand como stack frontend. Ao iniciar a implementação, a escolha foi revisada.

## Decisão

Adotar **Angular 19** com os seguintes componentes:

| Aspecto | Plano Original | Decisão Final |
|---------|----------------|---------------|

| Framework | Next.js 15 (React 19) | **Angular 19** |
| UI Components | shadcn/ui + Radix UI | **Angular Material 19** |
| Estilização | Tailwind CSS | **SCSS** (built-in Angular) |
| Estado global | Zustand | **Signals + BehaviorSubject** (NgRx se necessário) |
| Formulários | React Hook Form + Zod | **Angular Reactive Forms** |
| Cliente HTTP | Axios + React Query | **Angular HttpClient + interceptors** |
| Tabelas | TanStack Table | **Angular Material Table + CDK** |
| Gráficos | Recharts | **ng2-charts + Chart.js** |
| Testes unitários | Vitest + React Testing Library | **Jasmine + Karma** |
| Testes E2E | Playwright | **Cypress** |
| Renderização | SSR (Next.js App Router) | **SPA** (Angular Router) |

## Justificativa

- Equipe já possui familiaridade com Java/Spring; Angular (TypeScript, injeção de dependência, estrutura similar ao Spring) tem curva de aprendizado menor nesse contexto.
- Angular é **opinionado by design** — estrutura padronizada reduz decisões de arquitetura no frontend.
- **Standalone Components + Signals** (Angular 17+) eliminam a necessidade de NgModules e aproximam o modelo reativo do React moderno.
- Angular Material entrega componentes enterprise prontos (tabelas com paginação, formulários, dialogs) sem configuração adicional.
- A aplicação é uma **SPA administrativa interna** — SSR do Next.js não agrega valor relevante para esse caso de uso.

## Consequências

- **Positivas:** stack coesa, TypeScript strict end-to-end, sem decisões de "qual lib de formulário usar", CLI robusta (`ng generate`).
- **Neutras:** sem SSR/SSG — não há necessidade pois a aplicação não requer SEO.
- **Negativas:** bundle inicial maior que React/Next.js; ecossistema de UI components menor que o React.
