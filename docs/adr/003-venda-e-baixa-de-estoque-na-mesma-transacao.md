# ADR 003 — Venda e baixa de estoque na mesma transação

**Status:** aceito  
**Data:** 09/12/2026

## Contexto

Uma venda tem vários itens, e cada item baixa o estoque de um produto. A venda não pode ficar registrada sem a baixa, nem a baixa sem a venda. Uma requisição repetida não pode registrar outra venda nem baixar o estoque de novo. Vendas simultâneas com os mesmos produtos não podem travar umas às outras.

## Decisão

- **Uma transação para tudo:** o caso de uso de venda abre a transação, e o caso de uso de estoque, chamado pela porta `EstoqueDaVenda`, entra nela. Se faltar estoque em qualquer item, a exceção desfaz a venda e as baixas que já tinham sido feitas.
- **Idempotência pela venda:** a venda é gravada antes das baixas, com a chave do cabeçalho `Idempotency-Key` numa coluna única e `on conflict do nothing`. Só a transação que gravou a venda baixa o estoque; as repetições recebem a venda original. Um resumo SHA-256 dos itens pedidos detecta a mesma chave usada com outro conteúdo, que responde `422`.
- **Chave própria em cada baixa:** cada item baixa o estoque com a chave `venda-<venda>-<produto>`, então a proteção do estoque (ADR 002) também vale para as baixas da venda.
- **Ordem fixa contra deadlock:** os itens são ordenados pelo identificador do produto antes da baixa. Se uma venda pedisse caderno e lápis e outra lápis e caderno, cada uma poderia travar um saldo e esperar pelo outro para sempre. Com a mesma ordem para todas, isso não acontece.
- **Preço copiado para o item:** o preço unitário vem do cadastro no momento da venda e fica gravado no item. Mudar o preço do produto depois não altera vendas passadas.

## Consequências

- o teste com 20 vendas simultâneas, metade com os produtos em cada ordem, termina sem deadlock; sem a ordenação, o mesmo teste falha com `deadlock detected` no PostgreSQL
- 20 vendas simultâneas de uma unidade contra um saldo de 5 registram exatamente 5 vendas
- o módulo de vendas depende dos casos de uso públicos de catálogo e estoque, não das tabelas deles
