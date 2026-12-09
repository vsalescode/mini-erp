# ADR 002 — Saldo de estoque com instruções atômicas

**Status:** aceito  
**Data:** 09/12/2026

## Contexto

O saldo de um produto muda a cada entrada e saída, e várias requisições podem tentar retirar o mesmo produto ao mesmo tempo. O saldo nunca pode ficar negativo, e uma requisição repetida (por timeout, clique duplo ou nova tentativa do cliente) não pode mexer no saldo duas vezes. Essas mesmas garantias vão sustentar a baixa de estoque das vendas.

O caminho mais comum, ler o saldo, calcular na aplicação e gravar o valor novo, tem uma janela entre a leitura e a gravação. Duas saídas simultâneas leem o mesmo saldo e as duas passam na validação.

## Decisão

- **Saída condicional:** a retirada é um único `update ... set quantidade = quantidade - :q where quantidade >= :q returning quantidade`. O PostgreSQL trava a linha e reavalia a condição depois de esperar quem chegou antes. Se nenhuma linha for alterada, o saldo era insuficiente e a operação responde `409`.
- **Entrada com upsert:** `insert ... on conflict do update set quantidade = quantidade + excluded.quantidade` cria o saldo na primeira entrada e soma nas seguintes, sem corrida entre "não existe" e "criar".
- **Idempotência pela própria movimentação:** cada movimentação guarda a chave do cabeçalho `Idempotency-Key` numa coluna única e é gravada antes de mexer no saldo, com `on conflict do nothing`. Só a transação que gravou a chave altera o saldo; as repetições recebem a movimentação original. Se a saída falhar por saldo insuficiente, a transação inteira é desfeita e a chave fica livre para uma nova tentativa.
- **Última barreira no banco:** a tabela `saldo_estoque` tem `check (quantidade >= 0)`.
- **SQL direto no adapter:** o estoque usa `JdbcClient` em vez de JPA, porque as regras dependem dessas instruções específicas do PostgreSQL.

## Alternativas consideradas

- **Lock otimista com `@Version`:** funciona, mas sob disputa as transações falham e precisam de novas tentativas na aplicação.
- **`select ... for update` e cálculo na aplicação:** correto, mas exige duas idas ao banco e mais código para chegar ao mesmo resultado.

## Consequências

- o teste de concorrência dispara 25 saídas de 1 unidade contra um saldo de 10: exatamente 10 passam e o saldo termina em zero
- o saldo é sempre consistente com o histórico de movimentações, que registra o saldo após cada uma
- as regras ficam acopladas ao PostgreSQL, o que é aceitável porque ele é o banco do projeto e os testes rodam contra ele
