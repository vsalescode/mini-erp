package com.vsalescode.minierp.catalogo.produto.adaptador.entrada.web;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import com.vsalescode.minierp.catalogo.produto.aplicacao.porta.entrada.DadosProduto;

record RespostaProduto(
		UUID identificador,
		String sku,
		String nome,
		BigDecimal precoVenda,
		UUID identificadorCategoria,
		boolean ativo,
		Instant criadoEm,
		Instant atualizadoEm) {

	static RespostaProduto aPartirDe(DadosProduto dados) {
		return new RespostaProduto(
				dados.identificador(),
				dados.sku(),
				dados.nome(),
				dados.precoVenda(),
				dados.identificadorCategoria(),
				dados.ativo(),
				dados.criadoEm(),
				dados.atualizadoEm());
	}

}
