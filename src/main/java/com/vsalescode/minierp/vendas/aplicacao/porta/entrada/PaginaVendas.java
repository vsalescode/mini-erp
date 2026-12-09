package com.vsalescode.minierp.vendas.aplicacao.porta.entrada;

import java.util.List;

public record PaginaVendas(List<DadosVenda> conteudo, int pagina, int tamanho, long totalElementos, int totalPaginas) {

	public PaginaVendas {
		conteudo = List.copyOf(conteudo);
	}

	public static PaginaVendas criar(List<DadosVenda> conteudo, int pagina, int tamanho, long totalElementos) {
		int totalPaginas = totalElementos == 0 ? 0 : (int) Math.ceil((double) totalElementos / tamanho);
		return new PaginaVendas(conteudo, pagina, tamanho, totalElementos, totalPaginas);
	}

}
