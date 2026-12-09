package com.vsalescode.minierp.vendas.aplicacao.porta.saida;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

/**
 * O que a venda precisa do catálogo: o preço atual de um produto que pode ser vendido.
 */
public interface CatalogoDaVenda {

	/** @return o preço de venda, ou vazio se o produto não existe ou está inativo */
	Optional<BigDecimal> precoDeProdutoAtivo(UUID identificadorProduto);

}
