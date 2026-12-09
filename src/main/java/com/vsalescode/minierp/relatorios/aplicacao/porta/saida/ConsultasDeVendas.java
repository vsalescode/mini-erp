package com.vsalescode.minierp.relatorios.aplicacao.porta.saida;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import com.vsalescode.minierp.relatorios.aplicacao.porta.entrada.CriterioRanking;
import com.vsalescode.minierp.relatorios.aplicacao.porta.entrada.RelatorioProdutosMaisVendidos.Linha;

/**
 * Consultas de leitura para relatórios. O intervalo é fechado no início e aberto no fim.
 */
public interface ConsultasDeVendas {

	List<Linha> produtosMaisVendidos(Instant inicio, Instant fimExclusivo, CriterioRanking criterio, int limite);

	Totais totais(Instant inicio, Instant fimExclusivo);

	record Totais(long vendas, BigDecimal faturamento) {
	}

}
