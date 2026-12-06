# Sistema de chamados inteligentes

API REST Spring Boot para criar e gerenciar chamados. Ao criar ou editar um chamado, a API usa o Gemini para classificar automaticamente o departamento e a prioridade e salva os dados no PostgreSQL.

## Requisitos

- Java 17 ou superior
- Maven 3.6 ou superior
- PostgreSQL
- Uma chave Gemini do [Google AI Studio](https://aistudio.google.com/apikey)

## Banco de dados

Crie o banco antes de iniciar a aplicação:

```sql
CREATE DATABASE chamados;
```

Por padrão, a aplicação conecta em `localhost:5432` com usuário e senha `postgres`. Configure outras credenciais por variáveis de ambiente no PowerShell:

```powershell
$env:DATABASE_URL = "jdbc:postgresql://localhost:5432/chamados"
$env:DATABASE_USERNAME = "postgres"
$env:DATABASE_PASSWORD = "sua-senha"
$env:GEMINI_API_KEY = "sua-chave-gemini"
mvn spring-boot:run
```

O Hibernate cria e atualiza a tabela `tickets` automaticamente (`spring.jpa.hibernate.ddl-auto=update`). O modelo Gemini padrão é `gemini-3.5-flash-lite`; para alterar, defina `GEMINI_MODEL`.

## Chamados

### Criar chamado

`POST /api/tickets`

```json
{
  "title": "Computador não liga",
  "description": "Meu computador não liga e não consigo trabalhar."
}
```

A resposta inclui o ID, departamento, prioridade, status inicial (`ABERTO`) e datas de criação e atualização.

### Listar chamados

`GET /api/tickets`

### Buscar um chamado

`GET /api/tickets/{id}`

### Editar chamado

`PUT /api/tickets/{id}`

Recebe `title` e `description`; departamento e prioridade são classificados novamente pelo Gemini.

### Atualizar status

`PATCH /api/tickets/{id}/status`

```json
{
  "status": "EM_ANDAMENTO"
}
```

Status aceitos: `ABERTO`, `EM_ANDAMENTO`, `RESOLVIDO` e `CANCELADO`.

### Excluir chamado

`DELETE /api/tickets/{id}`

Retorna `204 No Content` quando excluído.

## Classificação isolada

`POST /api/gemini/classify`

```json
{
  "description": "Meu computador não liga."
}
```

Departamentos: `TI`, `RH`, `FINANCEIRO`, `ADMINISTRATIVO`, `INFRAESTRUTURA`, `COMERCIAL` e `OUTRO`. Prioridades: `BAIXA`, `MEDIA`, `ALTA` e `CRITICA`.
