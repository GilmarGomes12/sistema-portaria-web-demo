# Guia de Setup — Portaria Web

## Pré-requisitos

| Ferramenta | Versão mínima |
|------------|---------------|

| Java | 21 (Temurin/OpenJDK) |
| Maven | 3.9+ (ou use o `mvnw` incluído) |
| Node.js | 24 LTS |
| npm | 11+ |
| Python | 3.11+ |
| Docker + Compose | 24+ |

---

## 1. Clonar o repositório

```bash
git clone <url-do-repositório>
cd portaria-web
```

---

## 2. Subir a infraestrutura (PostgreSQL, Redis, MinIO)

```bash
docker compose up -d postgres redis minio
```

Aguarde os healthchecks ficarem `healthy`:

```bash
docker compose ps
```

---

## 3. Backend (Spring Boot)

```bash
cd backend
./mvnw spring-boot:run -Dspring-boot.run.profiles=local
```

A API ficará disponível em `http://localhost:8080`.
Swagger UI: `http://localhost:8080/swagger-ui.html`

> **Credencial admin inicial criada pelo Flyway:**
>
> - E-mail: `admin@portaria.local`
> - Senha: `Admin@123`
>
> Troque a senha no primeiro acesso.

---

## 4. Frontend (Angular)

```bash
cd frontend
npm install
npm start
```

A aplicação ficará disponível em `http://localhost:4200`.

---

## 5. OCR Service (FastAPI + Gemini)

```bash
cd ocr-service
python -m venv .venv
source .venv/bin/activate   # Windows: .venv\Scripts\activate
pip install -r requirements.txt
```

Crie o arquivo `ocr-service/.env` (não versionado) a partir do exemplo:

```bash
cp .env.example .env
# edite .env e insira sua GOOGLE_API_KEY
```

Inicie o serviço:

```bash
python main.py
```

O serviço ficará disponível em `http://localhost:8001`.

> **Nota:** a chave de API do Google Gemini pode ser obtida em [aistudio.google.com](https://aistudio.google.com/app/apikey).
> O tier gratuito possui limite de requisições por minuto/dia. Em caso de erro 429, aguarde o reset da cota ou habilite o faturamento no Google Cloud.

---

## 6. Variáveis de ambiente (backend)

Crie um arquivo `backend/src/main/resources/application-local.properties` (não versionado) com:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/portaria
spring.datasource.username=portaria
spring.datasource.password=portaria

spring.data.redis.host=localhost
spring.data.redis.port=6379
spring.data.redis.password=portaria

minio.endpoint=http://localhost:9000
minio.access-key=portaria
minio.secret-key=portaria123

app.jwt.secret=TROQUE-POR-UMA-CHAVE-SECRETA-FORTE-COM-256-BITS
app.jwt.access-token-expiration=900000
app.jwt.refresh-token-expiration=604800000
```

Ative o perfil:

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=local
```

---

## 7. Testes

### Backend

```bash
cd backend
./mvnw verify
```

### Frontend (unitários)

```bash
cd frontend
npm test
```

### Frontend (E2E)

```bash
cd frontend
npm run e2e
```
