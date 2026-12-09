package com.vsalescode.minierp.vendas.aplicacao.porta.entrada;

public interface ListarVendasCasoDeUso {

	/** Lista as vendas da mais recente para a mais antiga. */
	PaginaVendas executar(int pagina, int tamanho);

}
