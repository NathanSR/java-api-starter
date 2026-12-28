# java-api-starter

API **RESTful** desenvolvida em **Java com Spring Boot**, implementando **autenticação** e operações **CRUD** para **usuários, posts e tarefas**, com banco de dados **MySQL**, suporte a **Docker Compose** e **testes automatizados**.

---

## Sobre o Projeto

Este repositório foi construído para consolidar boas práticas de desenvolvimento back-end com o ecossistema **Java / Spring Boot**, estruturando camadas de segurança, serviços e testes unitários/de integração em um ambiente containerizado.

## Funcionalidades

- Autenticação e segurança de rotas (`infra/security/`)
- CRUD RESTful de **usuários**
- CRUD RESTful de **posts**
- CRUD RESTful de **tarefas**
- Persistência relacional com **MySQL**
- Orquestração local com **Docker Compose**
- Testes automatizados nas camadas de serviço, segurança e inicialização da aplicação

## Tecnologias Utilizadas

- **Linguagem:** Java
- **Framework:** Spring Boot (Maven Wrapper — `mvnw`)
- **Banco de Dados:** MySQL
- **Containerização:** Docker & Docker Compose
- **Testes:** JUnit / Spring Test (`src/test/java/com/api_docker_crud/`)

## Estrutura de Testes

O projeto já inclui testes organizados em:

- `src/test/java/com/api_docker_crud/infra/security/` — testes da camada de segurança
- `src/test/java/com/api_docker_crud/service/` — testes das regras de negócio / serviços
- `src/test/java/com/api_docker_crud/ApplicationTests.java` — teste de contexto da aplicação

## Como Rodar Localmente

### Pré-requisitos
- Docker & Docker Compose **ou** Java JDK + Maven + MySQL local

### Executando com Docker Compose

```bash
# 1. Clone o repositório
git clone https://github.com/NathanSR/java-api-starter.git
cd java-api-starter

# 2. Suba os containers
docker compose up --build
```

### Executando os Testes (Maven Wrapper)

```bash
# Linux / macOS
./mvnw test

# Windows (PowerShell / CMD)
.\mvnw.cmd test
```

*(Adicione aqui a tabela com seus endpoints exatos, exemplos de requisições `curl` ou link do Swagger/OpenAPI.)*

## Documentação de Endpoints (modelo para preencher)

| Método | Rota | Descrição | Autenticação |
|---|---|---|---|
| `POST` | `/SUA_ROTA_AUTH` | Autentica usuário | Não |
| `POST` | `/SUA_ROTA_USUARIOS` | Cria usuário | Não |
| `GET` | `/SUA_ROTA_POSTS` | Lista posts | Sim |
| `GET` | `/SUA_ROTA_TAREFAS` | Lista tarefas | Sim |

## Próximos Passos / Melhorias Planejadas

- [ ] Documentar os endpoints automaticamente com **Swagger / OpenAPI**
- [ ] Adicionar pipeline de CI no GitHub Actions executando `./mvnw test`
- [ ] Incluir exemplo de variáveis de ambiente (`.env.example`) e collection do Postman/Insomnia

## Autor

Desenvolvido por **Nathan** — [GitHub](https://github.com/NathanSR) · [LinkedIn](https://www.linkedin.com/in/nathansr/)
