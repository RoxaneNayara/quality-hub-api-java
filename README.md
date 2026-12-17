# Quality Hub API Java

API REST autoral em **Java + Spring Boot**, em desenvolvimento, criada para aprofundar a compreensão técnica necessária para testar APIs e integrações: como as regras de negócio, as validações e o tratamento de erros são implementados do lado do servidor.

O domínio é a própria gestão de qualidade: **projetos** e **casos de teste**.

## Status

Projeto de estudo **em desenvolvimento**.

- ✅ CRUD de projetos exposto na API (`/api/projects`)
- ✅ Endpoint de saúde da aplicação (`/api/status`)
- 🚧 Casos de teste: modelo, repositório e serviço implementados; endpoints REST ainda não expostos

## Stack

| Camada | Tecnologias |
| --- | --- |
| Linguagem e framework | Java 21, Spring Boot 4 (Web MVC) |
| Validação | Bean Validation (spring-boot-starter-validation) |
| Persistência | Spring Data JPA + H2 em memória |
| Testes | JUnit 5, testes de controller (Web MVC) e de repositório (Data JPA) |
| Build | Maven (Maven Wrapper) |

## Arquitetura

```
src/main/java/br/com/roxanenayara/qualityhub
├── controller   → endpoints REST
├── dto          → contratos de entrada e saída (request/response) e ErrorResponse
├── exception    → exceções de negócio e GlobalExceptionHandler
├── model        → entidades e enums (status e prioridade)
├── repository   → acesso a dados (Spring Data JPA)
└── service      → regras de negócio
```

As entidades não são expostas diretamente: a API recebe e devolve DTOs, e os erros são tratados de forma centralizada.

## Endpoints

| Método | Rota | Descrição |
| --- | --- | --- |
| GET | `/api/status` | Verifica se a API está no ar |
| GET | `/api/projects` | Lista os projetos |
| GET | `/api/projects/{id}` | Consulta um projeto por id |
| POST | `/api/projects` | Cria um projeto |
| PUT | `/api/projects/{id}` | Atualiza um projeto |
| DELETE | `/api/projects/{id}` | Exclui um projeto |

## Testes

**Automatizados** (`src/test`): testes de controller, serviço e repositório para projetos e casos de teste.

**Exploratórios da API** (`requests.http`): 43 requisições prontas para executar no IntelliJ ou no VS Code (extensão REST Client), cobrindo:

- cenários positivos de criação, consulta, atualização e exclusão;
- campos obrigatórios ausentes, vazios ou só com espaços;
- valores-limite (nome com 1 caractere e com mais de 100 caracteres);
- caracteres especiais;
- ids inexistentes, zero, negativos, decimais e não numéricos.

## Como executar

Pré-requisito: Java 21.

```bash
# subir a API em http://localhost:8080
./mvnw spring-boot:run

# rodar os testes automatizados
./mvnw test
```

O banco H2 é recriado a cada inicialização. O console fica em `http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:mem:qualityhub`).

## Autora

**Roxane Nayara**, QA Lead · [LinkedIn](https://www.linkedin.com/in/roxane-nayara/) · [Portfólio](https://roxanenayara.github.io/)
