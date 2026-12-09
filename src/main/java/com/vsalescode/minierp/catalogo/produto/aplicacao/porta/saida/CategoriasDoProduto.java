package com.vsalescode.minierp.catalogo.produto.aplicacao.porta.saida;

import com.vsalescode.minierp.catalogo.categoria.dominio.IdentificadorCategoria;

/**
 * O que o módulo de produto precisa saber sobre categorias, sem depender de como elas são guardadas.
 */
public interface CategoriasDoProduto {

	SituacaoCategoria situacao(IdentificadorCategoria categoria);

	enum SituacaoCategoria {
		ATIVA,
		INATIVA,
		INEXISTENTE
	}

}
