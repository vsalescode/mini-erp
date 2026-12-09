-- O nome da categoria é único sem diferenciar maiúsculas e minúsculas.
-- O índice fica no banco para valer também com requisições simultâneas.
create unique index uk_categoria_nome on categoria (lower(nome));
