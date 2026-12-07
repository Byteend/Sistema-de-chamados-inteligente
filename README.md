# Sistema de chamados inteligentes

API REST Spring Boot para criar e gerenciar chamados. Ao criar ou editar um chamado, a API usa o Gemini para classificar automaticamente o departamento e a prioridade e salva os dados no PostgreSQL.

## Requisitos

- Java 17 ou superior
- Maven 3.6 ou superior
- PostgreSQL
- Uma chave Gemini do [Google AI Studio](https://aistudio.google.com/apikey)

## Banco de dados

Por padrão, a aplicação conecta ao PostgreSQL do Supabase usando SSL. Defina a senha do banco (`DATABASE_PASSWORD`) no PowerShell antes de iniciar:

```powershell
$env:DATABASE_PASSWORD = "sua-senha-do-supabase"
$env:GEMINI_API_KEY = "sua-chave-gemini"
mvn spring-boot:run
```

O usuário padrão é `postgres`. Para usar outra instância ou um PostgreSQL local, configure as variáveis:

```powershell
$env:DATABASE_URL = "jdbc:postgresql://localhost:5432/chamados"
$env:DATABASE_USERNAME = "postgres"
$env:DATABASE_PASSWORD = "sua-senha"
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

## Frontend

O frontend independente fica na pasta `frontend/` e usa jQuery AJAX para consumir a API. Inicie o backend e abra `frontend/index.html` pelo VS Code Live Server, que por padrão usa `http://localhost:5500`. A interface permite criar, listar, editar, atualizar o status e excluir chamados.

O controlador aceita requisições CORS de `http://localhost:5500` e `http://127.0.0.1:5500`. Se o Live Server estiver configurado para outra porta, ajuste a origem permitida em `TicketController`.

## Executar com Docker

O Docker Compose inicia a API e o frontend; o banco continua sendo o PostgreSQL do Supabase. Configure as credenciais localmente sem adicioná-las ao repositório:

```powershell
Copy-Item .env.example .env
notepad .env
```

Preencha `DATABASE_PASSWORD` e `GEMINI_API_KEY` no arquivo `.env` e então execute:

```powershell
docker compose up --build
```

Acesse o frontend em `http://localhost:5500`. A API fica disponível em `http://localhost:8080`. Para parar os containers, pressione `Ctrl+C`; para executá-los em segundo plano, use `docker compose up --build -d` e pare-os com `docker compose down`.

O projeto também pode ser iniciado sem arquivo `.env`, definindo `DATABASE_PASSWORD` e `GEMINI_API_KEY` como variáveis de ambiente no PowerShell antes do comando. O `.env` está no `.gitignore` e não deve conter credenciais compartilhadas nem ser commitado.

## Classificação isolada

`POST /api/gemini/classify`

```json
{
  "description": "Meu computador não liga."
}
```

Departamentos: `TI`, `RH`, `FINANCEIRO`, `ADMINISTRATIVO`, `INFRAESTRUTURA`, `COMERCIAL` e `OUTRO`. Prioridades: `BAIXA`, `MEDIA`, `ALTA` e `CRITICA`.
