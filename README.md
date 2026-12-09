# Mini ERP

[![CI](https://github.com/vsalescode/mini-erp/actions/workflows/ci.yml/badge.svg)](https://github.com/vsalescode/mini-erp/actions/workflows/ci.yml)

API de um mini ERP para controle de estoque e vendas, feita com Spring Boot, PostgreSQL e Flyway, organizada como um monólito modular com arquitetura hexagonal. O primeiro módulo pronto é o de categorias do catálogo; estoque e vendas são as próximas etapas.

## Funcionalidades

- Criação de categorias com idempotência: repetir a mesma requisição não duplica o registro, mesmo com chamadas simultâneas
- Nome de categoria único sem diferenciar maiúsculas, garantido pelo banco
- Listagem de categorias com filtro por nome e status, ordenação e paginação
- Erros no formato Problem Details (RFC 9457), com mensagens em português
- Health check pelo Spring Boot Actuator

## Tecnologias

Java 21, Spring Boot 4, Spring Data JPA, PostgreSQL 18, Flyway, Testcontainers, JUnit 5, AssertJ, Lombok, Docker Compose, Maven e GitHub Actions.

## Rodando localmente

Pré-requisitos: Java 21 e Docker. O Maven roda pelo wrapper do projeto.

Crie o arquivo de configuração local e troque a senha de exemplo:

```powershell
Copy-Item .env.example .env
```

Suba o banco e a aplicação com o profile `dev`:

```powershell
docker compose up -d postgres
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=dev"
```

O `.env` é usado só no ambiente local e não entra no Git. A senha do banco não tem valor padrão; se ela não estiver definida, a inicialização falha. Com a aplicação no ar, o health check fica em `http://localhost:8080/actuator/health`.

Para parar o banco sem apagar os dados:

```powershell
docker compose stop postgres
```

Profiles:

- base: configurações comuns de JPA, Flyway, UTC e Actuator
- `dev`: lê a conexão das variáveis de ambiente ou do `.env`
- `test`: usado pela suíte, com o PostgreSQL do Testcontainers

## Uso

| Método | Rota | Descrição |
|---|---|---|
| `POST` | `/api/categorias` | Cria uma categoria. Exige o cabeçalho `Idempotency-Key` |
| `GET` | `/api/categorias` | Lista com `nome`, `ativa`, `pagina`, `tamanho`, `ordenarPor` e `direcao` |

Repetir a mesma chave com o mesmo conteúdo devolve a categoria já criada; repetir a chave com outro conteúdo responde `422`. Um nome já usado responde `409`.

```powershell
Invoke-RestMethod -Method Post http://localhost:8080/api/categorias `
  -Headers @{ 'Idempotency-Key' = [guid]::NewGuid() } `
  -ContentType 'application/json' `
  -Body '{ "nome": "Material escolar", "descricao": "Cadernos e lápis" }'

Invoke-RestMethod 'http://localhost:8080/api/categorias?nome=material&ativa=true&pagina=0&tamanho=20&ordenarPor=NOME&direcao=ASCENDENTE'
```

Na listagem, todos os parâmetros são opcionais. `ordenarPor` aceita `NOME` ou `CRIADA_EM`, `direcao` aceita `ASCENDENTE` ou `DESCENDENTE` e `tamanho` vai de 1 a 100.

## Testes

```powershell
.\mvnw.cmd clean verify
```

A suíte tem testes unitários do domínio e dos casos de uso e testes de integração da persistência e da API com um PostgreSQL real, criado pelo Testcontainers (precisa do Docker ativo). Um dos testes dispara oito requisições simultâneas com a mesma chave de idempotência e confere que só uma categoria é criada. O CI roda a suíte completa em cada pull request.

## Decisões de projeto

- **Monólito modular e hexagonal:** o código é dividido por área de negócio, e o domínio não depende de Spring, HTTP ou JPA. Detalhes no [ADR 001](docs/adr/001-modular-hexagonal-architecture.md).
- **Idempotência no banco:** a chave é reservada com `insert ... on conflict do nothing`, então duas requisições iguais ao mesmo tempo não criam dois registros. A mesma técnica vai proteger a baixa de estoque nas vendas.
- **Regras garantidas pelo banco:** o nome único é um índice em `lower(nome)`, que vale mesmo com concorrência.
- **Schema versionado:** todas as tabelas nascem de migrations do Flyway, e o Hibernate só valida o mapeamento.

## Limitações e próximos passos

- Produtos e estoque, com entradas e saídas registradas como movimentos e saldo nunca negativo
- Vendas com baixa de estoque protegida contra duplicidade
- Relatório em SQL de produtos mais vendidos e estoque abaixo do mínimo
- Autenticação

## Licença

[MIT](LICENSE)
