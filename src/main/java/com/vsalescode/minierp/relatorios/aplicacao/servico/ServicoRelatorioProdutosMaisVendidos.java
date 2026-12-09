package com.vsalescode.minierp.relatorios.aplicacao.servico;

import java.time.Instant;
import java.time.ZoneOffset;

import com.vsalescode.minierp.relatorios.aplicacao.porta.entrada.ConsultaProdutosMaisVendidos;
import com.vsalescode.minierp.relatorios.aplicacao.porta.entrada.GerarRelatorioProdutosMaisVendidosCasoDeUso;
import com.vsalescode.minierp.relatorios.aplicacao.porta.entrada.RelatorioProdutosMaisVendidos;
import com.vsalescode.minierp.relatorios.aplicacao.porta.saida.ConsultasDeVendas;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public final class ServicoRelatorioProdutosMaisVendidos implements GerarRelatorioProdutosMaisVendidosCasoDeUso {

	private final ConsultasDeVendas consultas;

	@Override
	public RelatorioProdutosMaisVendidos executar(ConsultaProdutosMaisVendidos consulta) {
		Instant inicio = consulta.inicio().atStartOfDay().toInstant(ZoneOffset.UTC);
		Instant fimExclusivo = consulta.fim().plusDays(1).atStartOfDay().toInstant(ZoneOffset.UTC);

		ConsultasDeVendas.Totais totais = consultas.totais(inicio, fimExclusivo);
		return new RelatorioProdutosMaisVendidos(
				consulta.inicio(),
				consulta.fim(),
				consulta.criterio(),
				totais.vendas(),
				totais.faturamento(),
				consultas.produtosMaisVendidos(inicio, fimExclusivo, consulta.criterio(), consulta.limite()));
	}

}
