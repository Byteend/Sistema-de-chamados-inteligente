# API Spring Boot com Gemini

API REST que recebe a descrição de um chamado e usa a API Gemini do Google para classificá-lo em um departamento e uma prioridade. O projeto usa o modelo `gemini-3.5-flash-lite` por padrão; disponibilidade e limites gratuitos dependem da região e das condições atuais do Google AI Studio.

## Requisitos

- Java 17 ou superior
- Maven 3.6 ou superior
- Uma chave da API Gemini criada no [Google AI Studio](https://aistudio.google.com/apikey)

## Configuração e execução

Configure a chave como variável de ambiente; não a coloque no código-fonte:

```powershell
$env:GEMINI_API_KEY="sua-chave"
mvn spring-boot:run
```

Opcionalmente, escolha outro modelo com `GEMINI_MODEL`. A aplicação inicia na porta `8080`; para alterar, defina `PORT`.

## Endpoint

`POST /api/gemini/classify`

Requisição:

```json
{
  "description": "Meu computador não liga desde esta manhã e não consigo trabalhar."
}
```

Resposta:

```json
{
  "department": "TI",
  "priority": "ALTA"
}
```

O Gemini é configurado para retornar JSON estruturado. Departamentos aceitos: `TI`, `RH`, `FINANCEIRO`, `ADMINISTRATIVO`, `INFRAESTRUTURA`, `COMERCIAL` e `OUTRO`. Prioridades: `BAIXA`, `MEDIA`, `ALTA` e `CRITICA`.

Exemplo de chamada:

```bash
curl -X POST http://localhost:8080/api/gemini/classify \
  -H "Content-Type: application/json" \
  -d "{\"description\":\"Meu computador não liga desde esta manhã.\"}"
```

Se a chave não estiver definida, a API retorna `503`. Falhas da API Gemini ou de conexão retornam `502`.
