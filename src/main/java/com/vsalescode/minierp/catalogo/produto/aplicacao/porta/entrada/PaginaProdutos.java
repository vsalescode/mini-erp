package com.vsalescode.minierp.catalogo.produto.aplicacao.porta.entrada;

import java.util.List;

public record PaginaProdutos(
		List<DadosProduto> conteudo,
		int pagina,
		int tamanho,
		long totalElementos,
		int totalPaginas) {

	public PaginaProdutos {
		conteudo = List.copyOf(conteudo);
	}

	public static PaginaProdutos criar(List<DadosProduto> conteudo, int pagina, int tamanho, long totalElementos) {
		int totalPaginas = totalElementos == 0 ? 0 : (int) Math.ceil((double) totalElementos / tamanho);
		return new PaginaProdutos(conteudo, pagina, tamanho, totalElementos, totalPaginas);
	}

}
