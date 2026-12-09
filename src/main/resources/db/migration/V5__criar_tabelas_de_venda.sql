-- A chave de idempotência única garante que a mesma requisição, repetida, registre uma única venda
-- e baixe o estoque uma única vez.
create table venda (
    identificador uuid primary key,
    chave_idempotencia varchar(255) not null,
    assinatura_solicitacao char(64) not null,
    total numeric(14, 2) not null,
    registrada_em timestamptz not null,
    constraint uk_venda_chave unique (chave_idempotencia),
    constraint ck_venda_total_nao_negativo check (total >= 0)
);

create index ix_venda_registrada_em on venda (registrada_em desc, identificador desc);

-- O preço unitário é copiado do produto no momento da venda; mudar o preço depois não altera a venda.
create table item_venda (
    identificador_venda uuid not null references venda (identificador),
    identificador_produto uuid not null references produto (identificador),
    quantidade integer not null,
    preco_unitario numeric(12, 2) not null,
    subtotal numeric(14, 2) not null,
    primary key (identificador_venda, identificador_produto),
    constraint ck_item_venda_quantidade check (quantidade > 0),
    constraint ck_item_venda_subtotal check (subtotal = preco_unitario * quantidade)
);

create index ix_item_venda_produto on item_venda (identificador_produto);
