# Mini ERP

[![CI](https://github.com/vsalescode/mini-erp/actions/workflows/ci.yml/badge.svg)](https://github.com/vsalescode/mini-erp/actions/workflows/ci.yml)

API de um mini ERP para controle de estoque e vendas, feita com Spring Boot, PostgreSQL e Flyway, organizada como um monólito modular com arquitetura hexagonal. Tem catálogo (categorias e produtos), controle de estoque, vendas com baixa de estoque e um relatório de produtos mais vendidos escrito em SQL.

## Funcionalidades

- Criação de categorias com idempotência: repetir a mesma requisição não duplica o registro, mesmo com chamadas simultâneas
- Nome de categoria único sem diferenciar maiúsculas, garantido pelo banco
- Listagem de categorias com filtro por nome e status, ordenação e paginação
- Cadastro de produtos com SKU único, preço com duas casas decimais e categoria ativa obrigatória
- Estoque por produto, com entradas e saídas registradas como movimentações
- Saldo que nunca fica negativo, nem com saídas simultâneas, e movimentações idempotentes
- Vendas com vários itens e baixa de estoque na mesma transação: se faltar estoque de um item, nada é gravado
- Venda repetida não baixa o estoque duas vezes, e o preço de cada item fica guardado como era no momento da venda
- Relatório de produtos mais vendidos num período, com ranking, participação no faturamento e saldo atual
- Erros no formato Problem Details (RFC 9457), com mensagens em português
- Documentação interativa da API com Swagger UI (OpenAPI 3)
- Health check pelo Spring Boot Actuator

## Tecnologias

Java 21, Spring Boot 4, Spring Data JPA, PostgreSQL 18, Flyway, springdoc-openapi (Swagger), Testcontainers, JUnit 5, AssertJ, Lombok, Docker Compose, Maven e GitHub Actions.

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

Com a aplicação no ar, a documentação interativa fica em [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html). Por ela dá para ver todos os endpoints, os campos de cada requisição e testar as chamadas direto no navegador. A especificação OpenAPI em JSON fica em `/v3/api-docs`, e pode ser importada no Postman ou no Insomnia.

| Método | Rota | Descrição |
|---|---|---|
| `POST` | `/api/categorias` | Cria uma categoria. Exige o cabeçalho `Idempotency-Key` |
| `GET` | `/api/categorias` | Lista com `nome`, `ativa`, `pagina`, `tamanho`, `ordenarPor` e `direcao` |
| `POST` | `/api/produtos` | Cria um produto |
| `GET` | `/api/produtos/{id}` | Busca um produto |
| `GET` | `/api/produtos` | Lista com `nome`, `sku`, `identificadorCategoria`, `pagina` e `tamanho`, ordenado por nome |
| `GET` | `/api/produtos/{id}/estoque` | Saldo atual do produto |
| `POST` | `/api/produtos/{id}/estoque/movimentacoes` | Registra uma entrada ou saída. Exige o cabeçalho `Idempotency-Key` |
| `POST` | `/api/vendas` | Registra uma venda e baixa o estoque. Exige o cabeçalho `Idempotency-Key` |
| `GET` | `/api/vendas/{id}` | Busca uma venda |
| `GET` | `/api/vendas` | Lista com `pagina` e `tamanho`, da mais recente para a mais antiga |
| `GET` | `/api/relatorios/produtos-mais-vendidos` | Ranking com `inicio`, `fim`, `limite` e `criterio` |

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

Venda:

```powershell
Invoke-RestMethod -Method Post http://localhost:8080/api/vendas `
  -Headers @{ 'Idempotency-Key' = [guid]::NewGuid() } `
  -ContentType 'application/json' `
  -Body '{ "itens": [ { "identificadorProduto": "<id do produto>", "quantidade": 2 } ] }'
```

Falta de estoque em qualquer item responde `409` e não grava nada. Produto inexistente ou inativo responde `422`, e o mesmo produto em dois itens responde `400`.

Relatório:

```powershell
Invoke-RestMethod 'http://localhost:8080/api/relatorios/produtos-mais-vendidos?inicio=2026-12-01&fim=2026-12-31&limite=10&criterio=FATURAMENTO'
```

As datas são `yyyy-MM-dd`, incluídas, em UTC, com no máximo 366 dias. `criterio` aceita `FATURAMENTO` (padrão) ou `QUANTIDADE`, e `limite` vai de 1 a 100. A resposta traz o total de vendas e o faturamento do período e, para cada produto, a posição (empates ficam na mesma posição), as unidades vendidas, o faturamento, a participação percentual e o saldo atual. A consulta usa CTEs e as funções de janela `rank()` e `sum() over ()`, em [AdaptadorConsultasDeVendas](src/main/java/com/vsalescode/minierp/relatorios/adaptador/saida/persistencia/AdaptadorConsultasDeVendas.java).

## Testes

```powershell
.\mvnw.cmd clean verify
```

A suíte tem testes unitários do domínio e dos casos de uso e testes de integração da persistência e da API com um PostgreSQL real, criado pelo Testcontainers (precisa do Docker ativo). Os testes de concorrência disparam requisições simultâneas: oito com a mesma chave criam uma única categoria, 25 saídas de uma unidade contra um saldo de 10 deixam passar exatamente 10, e 20 vendas com os mesmos produtos em ordens diferentes terminam sem deadlock. O relatório é testado com vendas nas bordas do período, empates no ranking e período sem vendas. O CI roda a suíte completa em cada pull request.

## Decisões de projeto

- **Monólito modular e hexagonal:** o código é dividido por área de negócio, e o domínio não depende de Spring, HTTP ou JPA. Detalhes no [ADR 001](docs/adr/001-modular-hexagonal-architecture.md).
- **Idempotência no banco:** a chave é reservada com `insert ... on conflict do nothing`, então duas requisições iguais ao mesmo tempo não criam dois registros. A mesma técnica protege as movimentações de estoque.
- **Regras garantidas pelo banco:** o nome único é um índice em `lower(nome)`, que vale mesmo com concorrência.
- **Saldo com instruções atômicas:** a saída é um `update` que só subtrai quando há quantidade suficiente, então não existe janela entre ler e gravar o saldo. Detalhes no [ADR 002](docs/adr/002-saldo-de-estoque-com-instrucoes-atomicas.md).
- **Venda e estoque na mesma transação:** a baixa de cada item entra na transação da venda, sempre na ordem dos produtos, o que evita deadlock entre vendas simultâneas. Detalhes no [ADR 003](docs/adr/003-venda-e-baixa-de-estoque-na-mesma-transacao.md).
- **Módulos conversam por casos de uso:** produto consulta categoria, estoque consulta produto e vendas consulta catálogo e estoque pelos casos de uso públicos de cada módulo, sem ler as tabelas um do outro. A exceção são os relatórios, que só leem e agregam, e por isso consultam as tabelas direto numa única instrução SQL.
- **Schema versionado:** todas as tabelas nascem de migrations do Flyway, e o Hibernate só valida o mapeamento.

## Limitações e próximos passos

- Cancelamento de venda com devolução ao estoque
- Estoque mínimo por produto e relatório de produtos abaixo dele
- Edição e desativação de produtos, e consulta do histórico de movimentações
- Autenticação

## Licença

[MIT](LICENSE)
