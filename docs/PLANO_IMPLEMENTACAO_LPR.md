# Plano de Implementação: Detecção de Placas (LPR)

Este documento detalha a estratégia para implementar o sistema de Reconhecimento de Placas de Veículos (LPR - License Plate Recognition) no Sistema de Portaria Web, utilizando Inteligência Artificial (Google Gemini) e mantendo a independência de hardware.

## 1. Visão Geral

O objetivo é identificar automaticamente placas de veículos de moradores e visitantes autorizados, disparando alertas em tempo real na tela do porteiro. O sistema deve ser agnóstico ao modelo da câmera, utilizando protocolos padrão de mercado (RTSP/ONVIF).

## 2. Arquitetura Proposta

### 2.1. Captura de Imagem (Hardware Agnóstico)

Em vez de depender de hardware específico (como ESP32-CAM), o sistema se conectará a câmeras IP via:

   **RTSP (Real Time Streaming Protocol):** Para captura de frames em tempo real.
   **OpenCV:** Biblioteca utilizada no `ocr-service` para processar o stream e extrair frames para análise.
   **Gatilhos:** A captura será disparada por:
       Detecção de movimento via software (OpenCV).
       Comando manual do porteiro ("Ler Placa").
       Eventos HTTP enviados pela própria câmera (se suportado).

### 2.2. Processamento (OCR Service)

Um microserviço em Python (`ocr-service`) será responsável por:

1. Receber/Capturar o frame da câmera.
2. Interagir com a **API do Google Gemini** (Modelo Multimodal) enviando a imagem.
3. Receber o texto da placa extraído pela IA.
4. Retornar o resultado estruturado para o Backend.

### 2.3. Integração Backend (Spring Boot)

O backend receberá a placa detectada e realizará:

1. **Consulta:** `SELECT * FROM veiculos WHERE placa = ?`.
2. **Validação:** Identificar se o veículo pertence a um Morador, Visitante ou Prestador com acesso ativo.
3. **Persistência:** Registrar o evento de detecção no banco de dados e salvar a imagem no **MinIO** para auditoria.
4. **Notificação:** Disparar um alerta via **WebSocket** para o Frontend.

### 2.4. Interface (Angular)

O Dashboard do porteiro terá um componente de monitoramento que:
   Exibe alertas visuais imediatos (Sucesso/Atenção).
   Mostra os dados do proprietário do veículo detectado.
   Permite a abertura manual da cancela (integração futura).

## 3. Stack Tecnológica

   **Linguagem:** Python 3.12+ (ocr-service) e Java 25 (Backend).
   **IA:** Google Gemini API (modelo `gemini-1.5-flash` ou superior).
   **Processamento de Imagem:** OpenCV.
   **Comunicação:** REST API e WebSockets (STOMP).
   **Armazenamento de Imagens:** MinIO (S3-compatible).

## 4. Etapas de Desenvolvimento

### Fase 1: MVP do OCR Service

- [x] Configuração do ambiente Python e OpenCV.
- [x] Implementação da integração com Google Gemini SDK.
- [x] Criação de endpoint para receber imagem e retornar placa.

### Fase 2: Integração Backend & Banco

- [x] Criação de tabelas/campos para logs de detecção de placa (Em progresso: VeiculoRepository implementado).
- [x] Implementação do serviço de busca de veículos por placa.
- [x] Integração do Backend com o `ocr-service` via `RestClient`.

### Fase 3: Real-time & Frontend

- [x] Configuração de WebSocket no Spring Boot.
- [x] Desenvolvimento do componente de alerta no Angular usando `MatSnackBar`.
- [x] Testes de fluxo ponta a ponta (Câmera -> IA -> Tela).

## 5. Considerações de Segurança e Performance

   **Latência:** O uso do Gemini Flash é recomendado para manter o tempo de resposta abaixo de 2 segundos.
   **Privacidade:** As imagens capturadas devem ser armazenadas seguindo as diretrizes da LGPD, com expiração automática configurada no MinIO.
   **Custos:** Monitorar o consumo de tokens da API do Gemini para garantir a viabilidade financeira do projeto.
