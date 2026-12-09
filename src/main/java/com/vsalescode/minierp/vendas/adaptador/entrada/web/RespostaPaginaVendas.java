package com.vsalescode.minierp.vendas.adaptador.entrada.web;

import java.util.List;

import com.vsalescode.minierp.vendas.aplicacao.porta.entrada.PaginaVendas;

record RespostaPaginaVendas(List<RespostaVenda> conteudo, int pagina, int tamanho, long totalElementos,
		int totalPaginas) {

	static RespostaPaginaVendas aPartirDe(PaginaVendas pagina) {
		return new RespostaPaginaVendas(
				pagina.conteudo().stream().map(RespostaVenda::aPartirDe).toList(),
				pagina.pagina(),
				pagina.tamanho(),
				pagina.totalElementos(),
				pagina.totalPaginas());
	}

}
