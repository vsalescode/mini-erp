-- Uma linha por produto já movimentado. O check é a última barreira contra saldo negativo:
-- a aplicação já só retira quando há quantidade suficiente.
create table saldo_estoque (
    identificador_produto uuid primary key references produto (identificador),
    quantidade integer not null,
    atualizado_em timestamptz not null,
    constraint ck_saldo_estoque_nao_negativo check (quantidade >= 0)
);

-- Histórico de entradas e saídas. A chave de idempotência única impede que a mesma
-- requisição, repetida, mexa no saldo duas vezes.
create table movimentacao_estoque (
    identificador uuid primary key,
    chave_idempotencia varchar(255) not null,
    identificador_produto uuid not null references produto (identificador),
    tipo varchar(10) not null,
    quantidade integer not null,
    observacao varchar(500),
    saldo_apos integer,
    registrada_em timestamptz not null,
    constraint uk_movimentacao_estoque_chave unique (chave_idempotencia),
    constraint ck_movimentacao_estoque_tipo check (tipo in ('ENTRADA', 'SAIDA')),
    constraint ck_movimentacao_estoque_quantidade check (quantidade > 0)
);

create index ix_movimentacao_estoque_produto on movimentacao_estoque (identificador_produto, registrada_em);
