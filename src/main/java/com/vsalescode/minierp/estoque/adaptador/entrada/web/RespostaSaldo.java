package com.vsalescode.minierp.estoque.adaptador.entrada.web;

import java.time.Instant;
import java.util.UUID;

import com.vsalescode.minierp.estoque.aplicacao.porta.entrada.DadosSaldo;

record RespostaSaldo(UUID identificadorProduto, int quantidade, Instant atualizadoEm) {

	static RespostaSaldo aPartirDe(DadosSaldo dados) {
		return new RespostaSaldo(dados.identificadorProduto(), dados.quantidade(), dados.atualizadoEm());
	}

}
