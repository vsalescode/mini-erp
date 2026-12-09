package com.vsalescode.minierp.relatorios.aplicacao.porta.entrada;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record RelatorioProdutosMaisVendidos(
		LocalDate inicio,
		LocalDate fim,
		CriterioRanking criterio,
		long totalVendas,
		BigDecimal faturamentoTotal,
		List<Linha> produtos) {

	public RelatorioProdutosMaisVendidos {
		produtos = List.copyOf(produtos);
	}

	/**
	 * Um produto no ranking. Produtos empatados recebem a mesma posição. A participação é o
	 * percentual do faturamento do período que veio desse produto.
	 */
	public record Linha(
			int posicao,
			UUID identificadorProduto,
			String sku,
			String nome,
			long quantidadeVendida,
			BigDecimal faturamento,
			BigDecimal participacaoPercentual,
			int saldoAtual) {
	}

}
