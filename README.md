# 📦 Logística CEP API

Esta é uma API RESTful de busca de CEPs com auditoria de consultas, desenvolvida com as melhores práticas de engenharia de software moderno. O projeto utiliza **Java 17**, **Spring Boot 3.2**, e segue os princípios da **Arquitetura Hexagonal (Ports and Adapters)**.

A aplicação adota uma abordagem **API-First**, utilizando o OpenAPI Generator para garantir que o contrato da API (`api.yaml`) seja sempre a fonte da verdade para os Controllers e DTOs gerados automaticamente.

---

## 🛠️ Tecnologias e Padrões
- **Linguagem & Framework:** Java 17 (Records, Text Blocks) + Spring Boot 3.2
- **Arquitetura:** Arquitetura Hexagonal (Domain isolado, Injeção de Ports)
- **Design API:** OpenAPI 3.0 + `openapi-generator-maven-plugin`
- **Banco de Dados:** MongoDB (com driver Sync nativo do Spring Data)
- **Resiliência:** Resilience4j (Circuit Breaker e Retry)
- **Testes:** JUnit 5, Mockito, Testcontainers (MongoDB + WireMock), ArchUnit
- **Infraestrutura:** Docker, Docker Compose, Terraform (AWS ECS, ECR, VPC, DocumentDB)

---

## 📋 Pré-requisitos
Certifique-se de ter os seguintes componentes instalados em sua máquina:
- Java 17 JDK
- Maven 3.8+
- Docker e Docker Compose
- Git

---

## 🚀 Configurando e Executando Localmente

### 1. Configuração de Variáveis de Ambiente
O projeto utiliza um arquivo `.env` para carregar as credenciais sensíveis. Crie o seu arquivo de ambiente local copiando o template:

```bash
cp .env.example .env
```
*(Você pode editar o arquivo `.env` recém-criado caso queira alterar as credenciais padrão do MongoDB).*

### 2. Subindo a Infraestrutura Local (Docker)
Para iniciar o banco de dados MongoDB e o WireMock (que simula o comportamento da API provedora de CEP externa - ViaCEP):

```bash
docker-compose up -d
```
> O Wiremock subirá na porta `8082` e o MongoDB na porta `27017`.

### 3. Compilando e Executando a Aplicação
Como o projeto é API-First, é essencial executar o ciclo do Maven para que as interfaces e DTOs do OpenAPI sejam geradas:

```bash
mvn clean install
mvn spring-boot:run
```

A API estará disponível em: `http://localhost:8080/api/v1`

---

## 💻 Como Utilizar (Endpoints)

### Buscar Endereço por CEP
**GET** `/ceps/{cep}`

Retorna os detalhes de um CEP consultado. O sistema armazena automaticamente um log (sucesso ou falha) da consulta no MongoDB.

**Exemplo de Requisição (Sucesso):**
```bash
curl -X GET http://localhost:8080/api/v1/ceps/01001-000 -H "Accept: application/json"
```

**Exemplo de Resposta (200 OK):**
```json
{
  "cep": "01001-000",
  "logradouro": "Praça da Sé",
  "complemento": "lado ímpar",
  "bairro": "Sé",
  "localidade": "São Paulo",
  "uf": "SP"
}
```

**Exemplo de Requisição (Falha - CEP Inválido):**
```bash
curl -X GET http://localhost:8080/api/v1/ceps/123 -H "Accept: application/json"
```

**Exemplo de Resposta (400 Bad Request):**
```json
{
  "status": 400,
  "message": "O CEP fornecido tem formato inválido.",
  "timestamp": "2026-04-23T20:00:00Z"
}
```

---

## 🧪 Testes e Governança

O projeto possui uma forte cultura de testes abrangendo diferentes níveis da pirâmide. 
Para executar a bateria de testes completa, execute:

```bash
mvn clean test
```

- **Testes Unitários:** Validação das regras de negócio do `ConsultCepService` usando Mocks.
- **Testes de Integração:** Validação ponta a ponta levantando contextos reais com **Testcontainers** (MongoDB e Wiremock).
- **Testes de Arquitetura (ArchUnit):** Validação estrutural contínua garantindo que a camada de Domínio nunca dependa da camada de Aplicação ou Infraestrutura.

---

## ☁️ Infraestrutura na Nuvem (AWS via Terraform)
A infraestrutura necessária para hospedar esta aplicação na AWS está declarada como código (IaC) no diretório `infra/terraform/`. O provisionamento abrange: VPC isolada, cluster ECS (Fargate), ECR (repositório de imagens Docker) e DocumentDB (compatível com MongoDB).

```bash
cd infra/terraform
terraform init
terraform plan
```
