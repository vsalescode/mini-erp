package com.vsalescode.minierp.catalogo.produto.aplicacao.porta.saida;

import java.util.UUID;

public record CriteriosPesquisaProdutos(String nome, String sku, UUID identificadorCategoria, int pagina, int tamanho) {
}
