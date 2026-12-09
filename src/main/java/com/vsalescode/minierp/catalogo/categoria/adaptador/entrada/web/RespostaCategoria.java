package com.vsalescode.minierp.catalogo.categoria.adaptador.entrada.web;

import java.time.Instant;
import java.util.UUID;

import com.vsalescode.minierp.catalogo.categoria.aplicacao.porta.entrada.DadosCategoria;

record RespostaCategoria(
		UUID identificador,
		String nome,
		String descricao,
		boolean ativa,
		Instant criadaEm,
		Instant atualizadaEm) {

	static RespostaCategoria aPartirDe(DadosCategoria dados) {
		return new RespostaCategoria(
				dados.identificador(),
				dados.nome(),
				dados.descricao(),
				dados.ativa(),
				dados.criadaEm(),
				dados.atualizadaEm());
	}

}
