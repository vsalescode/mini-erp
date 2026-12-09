create table produto (
    identificador uuid primary key,
    sku varchar(40) not null,
    nome varchar(150) not null,
    preco_venda numeric(12, 2) not null,
    identificador_categoria uuid not null references categoria (identificador),
    ativo boolean not null,
    criado_em timestamptz not null,
    atualizado_em timestamptz not null,
    versao bigint not null,
    constraint uk_produto_sku unique (sku),
    constraint ck_produto_preco_nao_negativo check (preco_venda >= 0),
    constraint ck_produto_datas check (atualizado_em >= criado_em)
);

create index ix_produto_categoria on produto (identificador_categoria);
