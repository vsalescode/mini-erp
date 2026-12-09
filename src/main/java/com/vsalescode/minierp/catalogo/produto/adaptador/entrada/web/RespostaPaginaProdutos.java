package com.vsalescode.minierp.catalogo.produto.adaptador.entrada.web;

import java.util.List;

import com.vsalescode.minierp.catalogo.produto.aplicacao.porta.entrada.PaginaProdutos;

record RespostaPaginaProdutos(
		List<RespostaProduto> conteudo,
		int pagina,
		int tamanho,
		long totalElementos,
		int totalPaginas) {

	static RespostaPaginaProdutos aPartirDe(PaginaProdutos pagina) {
		return new RespostaPaginaProdutos(
				pagina.conteudo().stream().map(RespostaProduto::aPartirDe).toList(),
				pagina.pagina(),
				pagina.tamanho(),
				pagina.totalElementos(),
				pagina.totalPaginas());
	}

}
