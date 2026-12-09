package com.vsalescode.minierp.estoque.adaptador.entrada.web;

import java.time.Instant;
import java.util.UUID;

import com.vsalescode.minierp.estoque.aplicacao.porta.entrada.DadosMovimentacao;
import com.vsalescode.minierp.estoque.dominio.TipoMovimentacao;

record RespostaMovimentacao(
		UUID identificador,
		UUID identificadorProduto,
		TipoMovimentacao tipo,
		int quantidade,
		String observacao,
		int saldoApos,
		Instant registradaEm) {

	static RespostaMovimentacao aPartirDe(DadosMovimentacao dados) {
		return new RespostaMovimentacao(
				dados.identificador(),
				dados.identificadorProduto(),
				dados.tipo(),
				dados.quantidade(),
				dados.observacao(),
				dados.saldoApos(),
				dados.registradaEm());
	}

}
