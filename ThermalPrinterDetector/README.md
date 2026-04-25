# Detector de Impressora Térmica (Android Nativo)

Este é um aplicativo Android simples desenvolvido em Java para detectar impressoras térmicas na rede local e realizar testes de impressão via porta TCP 9100.

## Funcionalidades
- Escaneamento automático da rede local.
- Detecção de dispositivos com porta 9100 aberta.
- Interface moderna e responsiva.
- Teste de impressão com texto formatado.
- Multi-threading para escaneamento rápido (1-2 segundos para toda a rede).

## Como Gerar o APK via GitHub
Como solicitado, o projeto já inclui um arquivo de Workflow do GitHub Actions. Para gerar o APK automaticamente:
1. Crie um novo repositório no seu GitHub.
2. Faça o upload de todos os arquivos da pasta `ThermalPrinterDetector`.
3. Vá na aba **Actions** do seu repositório.
4. O build será iniciado automaticamente.
5. Ao finalizar, clique no build e baixe o **Artifact** chamado `app-debug`.

## Estrutura Técnica
- **Linguagem**: Java
- **Networking**: `java.net.Socket` para comunicação TCP.
- **Concorrência**: `ExecutorService` com thread pool de 30 canais para escanear de 192.168.x.1 a 192.168.x.254 simultaneamente.
- **Permissões**: `INTERNET`, `ACCESS_WIFI_STATE`.

## Requisitos de Execução
O dispositivo Android deve estar conectado à mesma rede Wi-Fi que a impressora.

---
Desenvolvido por Antigravity.
