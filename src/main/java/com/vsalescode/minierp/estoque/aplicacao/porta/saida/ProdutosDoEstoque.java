package com.vsalescode.minierp.estoque.aplicacao.porta.saida;

import java.util.UUID;

/**
 * O que o estoque precisa saber sobre produtos.
 */
public interface ProdutosDoEstoque {

	boolean existe(UUID identificadorProduto);

}
