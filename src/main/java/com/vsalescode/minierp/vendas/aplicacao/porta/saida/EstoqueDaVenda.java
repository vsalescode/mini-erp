package com.vsalescode.minierp.vendas.aplicacao.porta.saida;

import java.util.UUID;

/**
 * O que a venda precisa do estoque.
 */
public interface EstoqueDaVenda {

	/**
	 * Retira a quantidade do saldo. A mesma chave nunca retira duas vezes.
	 *
	 * @throws com.vsalescode.minierp.vendas.aplicacao.ExcecaoEstoqueInsuficienteParaVenda
	 *         se o saldo não for suficiente
	 */
	void baixar(UUID identificadorProduto, int quantidade, String chave, String observacao);

}
