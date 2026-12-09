package com.vsalescode.minierp.catalogo.produto.aplicacao.porta.saida;

import java.util.Optional;

import com.vsalescode.minierp.catalogo.produto.dominio.IdentificadorProduto;
import com.vsalescode.minierp.catalogo.produto.dominio.Produto;

public interface RepositorioProdutos {

	/**
	 * Salva o produto.
	 *
	 * @throws com.vsalescode.minierp.catalogo.produto.aplicacao.ExcecaoSkuDuplicado
	 *         se outro produto já usa o mesmo SKU
	 */
	void salvar(Produto produto);

	Optional<Produto> buscarPorIdentificador(IdentificadorProduto identificador);

	ResultadoPesquisaProdutos pesquisar(CriteriosPesquisaProdutos criterios);

}
