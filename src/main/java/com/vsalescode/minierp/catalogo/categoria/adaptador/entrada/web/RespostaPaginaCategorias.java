package com.vsalescode.minierp.catalogo.categoria.adaptador.entrada.web;

import java.util.List;

import com.vsalescode.minierp.catalogo.categoria.aplicacao.porta.entrada.PaginaCategorias;

record RespostaPaginaCategorias(
		List<RespostaCategoria> conteudo,
		int pagina,
		int tamanho,
		long totalElementos,
		int totalPaginas) {

	static RespostaPaginaCategorias aPartirDe(PaginaCategorias pagina) {
		return new RespostaPaginaCategorias(
				pagina.conteudo().stream().map(RespostaCategoria::aPartirDe).toList(),
				pagina.pagina(),
				pagina.tamanho(),
				pagina.totalElementos(),
				pagina.totalPaginas());
	}

}
