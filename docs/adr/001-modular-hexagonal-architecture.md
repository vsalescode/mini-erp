# ADR 001 — Arquitetura modular e hexagonal

**Status:** aceito  
**Data:** 31/08/2026

## Contexto

O sistema terá áreas com regras diferentes, como catálogo, estoque, clientes e vendas. Se todo o código for separado apenas em pastas globais de controller, service e repository, essas áreas acabam misturadas conforme o projeto cresce.

Também não queremos criar uma camada de abstrações antes de saber se ela será usada. A estrutura precisa ajudar a manter os limites do negócio sem transformar uma operação simples em várias classes genéricas.

## Decisão

O backend será um monólito modular. A primeira divisão de pacotes será pelo contexto de negócio (`catalogo`, `estoque`, `vendas` etc.), e não pelo tipo técnico da classe.

Dentro de um módulo, a direção esperada é:

```text
adaptador.entrada.web
  -> aplicacao.porta.entrada
    -> aplicacao.servico
      -> dominio
      -> aplicacao.porta.saida
        <- adaptador.saida.persistencia ou adaptador.saida.seguranca
```

Na prática:

- `dominio` concentra as regras e não depende de Spring, HTTP ou JPA
- `aplicacao.porta.entrada` define o que o módulo oferece
- `aplicacao.servico` coordena o caso de uso
- `aplicacao.porta.saida` define o que o caso de uso precisa do lado de fora, como persistência ou relógio
- `adaptador.entrada.web` trata HTTP, validação de entrada e conversão de dados
- `adaptador.saida.*` contém implementações técnicas, como JPA e segurança
- `configuracao` faz a ligação dessas peças com o Spring

Não serão criados pacotes globais de controller, service, repository ou entity. Pacotes vazios para módulos futuros também não serão adicionados; cada parte nasce junto com a primeira funcionalidade que precisa dela.

O domínio e as portas não conhecem os adapters. Um módulo também não acessa diretamente o repository ou a entidade JPA de outro módulo. Quando essa comunicação for necessária, ela será feita por um contrato explícito.

A transação fica na fronteira Spring do caso de uso, e não nas classes de domínio nem nos serviços. Desde a primeira funcionalidade vertical (categoria), a classe de `configuracao` de cada módulo envolve o caso de uso num `TransactionTemplate`, e os serviços seguem sem anotações do Spring.

## Consequências

- fica mais fácil localizar o código de uma área do sistema
- regras de domínio podem ser testadas sem subir Spring ou banco
- a troca de um detalhe técnico tende a ficar restrita ao adapter
- haverá algum código de mapeamento entre HTTP, domínio e persistência
- os limites só funcionam se forem respeitados nas revisões; quando os primeiros módulos existirem, adicionaremos testes de arquitetura para ajudar nisso

## Atualização em 09/12/2026

Os nomes de pacotes foram padronizados em português junto com o restante do código. A estrutura e as regras de dependência continuam as mesmas.
