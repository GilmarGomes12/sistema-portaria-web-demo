# 🌐 Sistema de Portaria Web - Plataforma SaaS Multi-Tenant & DevOps

[![Java Version](https://img.shields.io/badge/Java-21-orange?logo=openjdk)](https://jdk.java.net/21/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5-brightgreen?logo=springboot)](https://spring.io/projects/spring-boot)
[![Angular](https://img.shields.io/badge/Angular-19-red?logo=angular)](https://angular.dev/)
[![Docker](https://img.shields.io/badge/Docker-Compose-blue?logo=docker)](https://www.docker.com/)
[![Kubernetes](https://img.shields.io/badge/Kubernetes-K8s-blue?logo=kubernetes)](https://kubernetes.io/)

Este repositório apresenta o **Fork de Demonstração da Versão Web SaaS** do Sistema de Portaria. Este projeto representa a evolução arquitetural de uma plataforma legado desktop (Java Swing + SQLite) para uma aplicação Web distribuída, moderna e orquestrada na nuvem.

> [!IMPORTANT]
> **Nota sobre Propriedade Intelectual & Segurança:** 
> Para proteção de segredos comerciais e regras de negócio do produto original, este repositório de portfólio demonstra principalmente a **infraestrutura, engenharia de migração de dados, padrões de segurança (JWT/RBAC), DevOps (Docker/K8s) e design de microsserviços**. Dados e chaves reais de produção estão protegidos por placeholders e variáveis de ambiente.

---

## 🛠️ Destaques Técnicos & Engenharia de Sistemas

Este projeto foi desenhado para expor práticas sênior em desenvolvimento full stack, arquitetura de microsserviços, inteligência artificial e engenharia de confiabilidade (SRE):

### 1. ☕ Backend Distribuído & Escalável (Spring Boot)
* **Segurança Baseada em Tokens (JWT):** Autenticação stateless via Spring Security com par de tokens (*Access Token* de 15 min e *Refresh Token* de 7 dias armazenado com expiração) e controle de acesso granular baseado em perfis (RBAC - Admin, Síndico, Porteiro, Morador).
* **Cache & Rate Limiting:** Integração com **Redis** para caching de alta performance e proteção contra abusos de requisições.
* **Object Storage Decoupled:** Integração com **MinIO** (S3-compatible API) para armazenamento distribuído de mídias e anexos de ocorrências, removendo o gargalo de persistir binários diretamente no banco relacional.
* **Migração de Schema Evolutiva:** Utilização do **Flyway** para versionar a estrutura do banco de dados PostgreSQL 16, garantindo migrações consistentes e auditáveis.

### 2. 🅰️ Frontend Responsivo & Reativo (Angular 19)
* **Arquitetura Moderna:** Desenvolvido em **Angular 19** com TypeScript strict mode, utilizando a biblioteca de componentes **Angular Material 19** e estilização baseada no tema dinâmico **Material 3 (M3)** (suporte nativo a temas claro e escuro).
* **Comunicação em Tempo Real:** Suporte a **WebSockets (STOMP)** para notificação instantânea e alertas automáticos na tela da portaria sempre que uma placa for detectada ou uma ocorrência for registrada.
* **Guards & Interceptors:** Controle estrito de rotas através de Angular Router Guards e inclusão transparente de tokens JWT em requisições através de interceptores HTTP.

### 3. 🧠 Microsserviço de OCR & LPR com IA (Python FastAPI)
* **Detecção Inteligente de Placas:** Microsserviço independente em Python (**FastAPI**) que recebe imagens das câmeras da portaria e utiliza a IA do **Google Gemini** (`gemini-2.0-flash-lite`) para realizar leitura automatizada e extração de caracteres (LPR) de forma veloz e precisa.

### 4. 🔀 Engenharia de Migração de Dados (Migrador CLI)
* Para demonstrar a viabilidade da transição do legado para a web, o projeto inclui uma ferramenta CLI em Java ([migrador/](file:///home/gilmar/Projetos/Sistema_Portaria_Web_demo/migrador)) projetada para extrair os dados da base SQLite desktop original, normalizá-los, mapear IDs e inseri-los com consistência transacional no novo banco PostgreSQL distribuído.

### 5. 🐳 DevOps, Infraestrutura & CI/CD
* **Orquestração de Desenvolvimento:** Arquivo `docker-compose.yml` completo contendo toda a infraestrutura local necessária pré-configurada (PostgreSQL, Redis, MinIO).
* **Pronto para Produção (Cloud-Native):** Manifestos declarativos do **Kubernetes (k8s)** ([k8s/](file:///home/gilmar/Projetos/Sistema_Portaria_Web_demo/k8s)) para deploy e escalabilidade automática de pods, services e volumes na nuvem.
* **Automação (CI/CD):** Workflows em **GitHub Actions** configurados para validação de builds do backend e testes integrados.

---

## 📂 Estrutura do Repositório

```text
Sistema_Portaria_Web/
├── backend/              # Spring Boot (Java 21) & Hibernate/JPA
├── frontend/             # Angular 19 (TypeScript) & Angular Material 19
├── ocr-service/          # Microsserviço de OCR (Python FastAPI + Gemini AI)
├── migrador/             # Utilitário CLI Java de migração (SQLite -> PostgreSQL)
├── k8s/                  # Arquivos de manifestos Kubernetes para deploy
├── docs/                 # Documentação de arquitetura e decisões de projeto (ADRs)
└── docker-compose.yml    # Orquestrador local de infraestrutura
```

---

## 🚀 Como Executar o Ambiente Local de Desenvolvimento

### Pré-requisitos
* JDK 21+ instalado
* Node.js v24+ e npm instalados
* Docker & Docker Compose instalados

### Passo 1: Subir os Serviços de Infraestrutura
Inicie os containers do banco de dados, cache e storage em segundo plano:
```bash
docker compose up -d postgres redis minio
```

### Passo 2: Inicializar o Backend
1. Navegue até a pasta do backend:
   ```bash
   cd backend
   ```
2. Crie uma cópia do arquivo de configurações locais e configure suas variáveis locais (se aplicável):
   ```bash
   cp src/main/resources/application-local.properties.example src/main/resources/application-local.properties
   ```
3. Execute o backend com o perfil local ativo:
   ```bash
   ./mvnw spring-boot:run -Dspring-boot.run.profiles=local
   ```
* O Swagger (documentação interativa da API) estará disponível em: `http://localhost:8080/swagger-ui.html`

### Passo 3: Inicializar o Frontend
1. Navegue até a pasta do frontend:
   ```bash
   cd ../frontend
   ```
2. Instale as dependências:
   ```bash
   npm install
   ```
3. Inicie o servidor de desenvolvimento:
   ```bash
   npm start
   ```
* Acesse a interface web em: `http://localhost:4200`
* **Credenciais de teste padrão:** Usuário `admin@portaria.local` / Senha `Admin@123`

### Passo 4: Inicializar o Serviço de OCR (Opcional)
1. Navegue até a pasta do serviço de OCR:
   ```bash
   cd ../ocr-service
   ```
2. Crie o ambiente virtual do Python e instale as dependências:
   ```bash
   python -m venv .venv
   source .venv/bin/activate  # Linux/macOS ou .venv\Scripts\activate no Windows
   pip install -r requirements.txt
   ```
3. Configure a sua chave de acesso no `.env` (use `.env.example` como base):
   ```bash
   cp .env.example .env
   ```
4. Execute o microsserviço:
   ```bash
   python main.py
   ```

---

## 📄 Licença

Este projeto é uma demonstração de portfólio arquitetural licenciado sob a Licença MIT.
