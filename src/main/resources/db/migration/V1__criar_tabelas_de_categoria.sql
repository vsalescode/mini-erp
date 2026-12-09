create table categoria (
    identificador uuid primary key,
    nome varchar(120) not null,
    descricao varchar(500),
    ativa boolean not null,
    criada_em timestamptz not null,
    atualizada_em timestamptz not null,
    versao bigint not null,
    constraint ck_categoria_datas check (atualizada_em >= criada_em)
);

create table idempotencia_criacao_categoria (
    chave varchar(255) primary key,
    assinatura_solicitacao char(64) not null,
    identificador_categoria uuid references categoria (identificador),
    criada_em timestamptz not null default now()
);
