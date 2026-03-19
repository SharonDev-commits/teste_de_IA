# Desafio Itaú - API de Transações 🏦

API REST em Java + Spring Boot que recebe transações financeiras e retorna estatísticas em tempo real.

## Tecnologias

- Java 17
- Spring Boot 3.2
- Maven
- SpringDoc (Swagger UI)
- Spring Actuator (Healthcheck)
- Docker

---

## Como executar

### Pré-requisitos
- Java 17+
- Maven 3.9+

### Rodando localmente

```bash
# Clonar o repositório
git clone <url-do-seu-repo>
cd desafio-itau

# Compilar e executar
mvn spring-boot:run
```

A API estará disponível em: `http://localhost:8080`

### Rodando com Docker

```bash
# Build da imagem
docker build -t desafio-itau .

# Rodar o container
docker run -p 8080:8080 desafio-itau
```

### Rodando os testes

```bash
mvn test
```

---

## Endpoints

### POST /transacao
Recebe e armazena uma transação.

**Request body:**
```json
{
  "valor": 123.45,
  "dataHora": "2024-03-01T10:30:00.000-03:00"
}
```

**Respostas:**
| Status | Descrição |
|--------|-----------|
| `201 Created` | Transação aceita e armazenada |
| `422 Unprocessable Entity` | Transação inválida (valor negativo, data futura, etc.) |
| `400 Bad Request` | JSON malformado ou campos ausentes |

---

### DELETE /transacao
Remove todas as transações da memória.

**Resposta:** `200 OK`

---

### GET /estatistica
Retorna estatísticas das transações nos últimos 60 segundos.

**Response body:**
```json
{
  "count": 3,
  "sum": 345.67,
  "avg": 115.22,
  "min": 10.00,
  "max": 200.00
}
```

> Quando não há transações recentes, todos os valores retornam `0`.

---

## Configurações

O arquivo `src/main/resources/application.properties` permite configurar:

```properties
# Janela de tempo para estatísticas (padrão: 60 segundos)
estatistica.janela-segundos=60

# Porta do servidor
server.port=8080
```

---

## Documentação da API (Swagger)

Após iniciar a aplicação, acesse:

```
http://localhost:8080/swagger-ui.html
```

---

## Healthcheck

```
http://localhost:8080/actuator/health
```

---

## Estrutura do projeto

```
src/
├── main/java/com/itau/desafio/
│   ├── DesafioApplication.java       # Ponto de entrada
│   ├── controller/
│   │   ├── TransacaoController.java  # POST e DELETE /transacao
│   │   └── EstatisticaController.java# GET /estatistica
│   ├── service/
│   │   └── TransacaoService.java     # Lógica de negócio (armazenamento em memória)
│   ├── model/
│   │   ├── Transacao.java            # DTO da transação
│   │   └── Estatistica.java          # DTO das estatísticas
│   ├── exception/
│   │   └── GlobalExceptionHandler.java # Tratamento global de erros
│   └── config/
│       └── OpenApiConfig.java        # Configuração Swagger
└── test/java/com/itau/desafio/
    ├── TransacaoServiceTest.java     # Testes unitários do service
    └── TransacaoControllerTest.java  # Testes de integração dos endpoints
```
