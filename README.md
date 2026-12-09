# Mini ERP

[![CI](https://github.com/vsalescode/mini-erp/actions/workflows/ci.yml/badge.svg)](https://github.com/vsalescode/mini-erp/actions/workflows/ci.yml)

API de um mini ERP para controle de estoque e vendas, feita com Spring Boot, PostgreSQL e Flyway, organizada como um monólito modular com arquitetura hexagonal. Já tem catálogo (categorias e produtos) e controle de estoque; vendas é a próxima etapa.

## Funcionalidades

- Criação de categorias com idempotência: repetir a mesma requisição não duplica o registro, mesmo com chamadas simultâneas
- Nome de categoria único sem diferenciar maiúsculas, garantido pelo banco
- Listagem de categorias com filtro por nome e status, ordenação e paginação
- Cadastro de produtos com SKU único, preço com duas casas decimais e categoria ativa obrigatória
- Estoque por produto, com entradas e saídas registradas como movimentações
- Saldo que nunca fica negativo, nem com saídas simultâneas, e movimentações idempotentes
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
| `POST` | `/api/produtos` | Cria um produto |
| `GET` | `/api/produtos/{id}` | Busca um produto |
| `GET` | `/api/produtos` | Lista com `nome`, `identificadorCategoria`, `pagina` e `tamanho`, ordenado por nome |
| `GET` | `/api/produtos/{id}/estoque` | Saldo atual do produto |
| `POST` | `/api/produtos/{id}/estoque/movimentacoes` | Registra uma entrada ou saída. Exige o cabeçalho `Idempotency-Key` |

Repetir a mesma chave com o mesmo conteúdo devolve a categoria já criada; repetir a chave com outro conteúdo responde `422`. Um nome já usado responde `409`.

```powershell
Invoke-RestMethod -Method Post http://localhost:8080/api/categorias `
  -Headers @{ 'Idempotency-Key' = [guid]::NewGuid() } `
  -ContentType 'application/json' `
  -Body '{ "nome": "Material escolar", "descricao": "Cadernos e lápis" }'

Invoke-RestMethod 'http://localhost:8080/api/categorias?nome=material&ativa=true&pagina=0&tamanho=20&ordenarPor=NOME&direcao=ASCENDENTE'
```

Na listagem, todos os parâmetros são opcionais. `ordenarPor` aceita `NOME` ou `CRIADA_EM`, `direcao` aceita `ASCENDENTE` ou `DESCENDENTE` e `tamanho` vai de 1 a 100.

Produto e estoque:

```powershell
$produto = Invoke-RestMethod -Method Post http://localhost:8080/api/produtos `
  -ContentType 'application/json' `
  -Body '{ "sku": "CAD-10", "nome": "Caderno 10 matérias", "precoVenda": 24.90, "identificadorCategoria": "<id da categoria>" }'

Invoke-RestMethod -Method Post "http://localhost:8080/api/produtos/$($produto.identificador)/estoque/movimentacoes" `
  -Headers @{ 'Idempotency-Key' = [guid]::NewGuid() } `
  -ContentType 'application/json' `
  -Body '{ "tipo": "ENTRADA", "quantidade": 10, "observacao": "Compra do fornecedor" }'
```

O SKU é guardado em maiúsculas, e um SKU repetido responde `409`. Categoria inexistente ou inativa responde `422`. Uma saída maior que o saldo responde `409` e não registra nada. Repetir a mesma chave devolve a movimentação original sem mexer no saldo de novo.

## Testes

```powershell
.\mvnw.cmd clean verify
```

A suíte tem testes unitários do domínio e dos casos de uso e testes de integração da persistência e da API com um PostgreSQL real, criado pelo Testcontainers (precisa do Docker ativo). Os testes de concorrência disparam requisições simultâneas: oito com a mesma chave criam uma única categoria, e 25 saídas de uma unidade contra um saldo de 10 deixam passar exatamente 10. O CI roda a suíte completa em cada pull request.

## Decisões de projeto

- **Monólito modular e hexagonal:** o código é dividido por área de negócio, e o domínio não depende de Spring, HTTP ou JPA. Detalhes no [ADR 001](docs/adr/001-modular-hexagonal-architecture.md).
- **Idempotência no banco:** a chave é reservada com `insert ... on conflict do nothing`, então duas requisições iguais ao mesmo tempo não criam dois registros. A mesma técnica protege as movimentações de estoque.
- **Regras garantidas pelo banco:** o nome único é um índice em `lower(nome)`, que vale mesmo com concorrência.
- **Saldo com instruções atômicas:** a saída é um `update` que só subtrai quando há quantidade suficiente, então não existe janela entre ler e gravar o saldo. Detalhes no [ADR 002](docs/adr/002-saldo-de-estoque-com-instrucoes-atomicas.md).
- **Módulos conversam por casos de uso:** produto consulta categoria, e estoque consulta produto, pelos casos de uso públicos de cada módulo, sem ler as tabelas um do outro.
- **Schema versionado:** todas as tabelas nascem de migrations do Flyway, e o Hibernate só valida o mapeamento.

## Limitações e próximos passos

- Vendas com baixa de estoque protegida contra duplicidade
- Relatório em SQL de produtos mais vendidos e estoque abaixo do mínimo
- Edição e desativação de produtos, e consulta do histórico de movimentações
- Autenticação

## Licença

[MIT](LICENSE)
