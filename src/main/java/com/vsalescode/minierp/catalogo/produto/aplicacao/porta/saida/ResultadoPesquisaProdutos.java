package com.vsalescode.minierp.catalogo.produto.aplicacao.porta.saida;

import java.util.List;

import com.vsalescode.minierp.catalogo.produto.dominio.Produto;

public record ResultadoPesquisaProdutos(List<Produto> produtos, long totalElementos) {

	public ResultadoPesquisaProdutos {
		produtos = List.copyOf(produtos);
	}

}
