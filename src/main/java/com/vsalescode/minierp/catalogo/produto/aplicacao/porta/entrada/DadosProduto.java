package com.vsalescode.minierp.catalogo.produto.aplicacao.porta.entrada;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import com.vsalescode.minierp.catalogo.produto.dominio.Produto;

public record DadosProduto(
		UUID identificador,
		String sku,
		String nome,
		BigDecimal precoVenda,
		UUID identificadorCategoria,
		boolean ativo,
		Instant criadoEm,
		Instant atualizadoEm) {

	public static DadosProduto aPartirDe(Produto produto) {
		return new DadosProduto(
				produto.identificador().valor(),
				produto.sku(),
				produto.nome(),
				produto.precoVenda(),
				produto.categoria().valor(),
				produto.estaAtivo(),
				produto.criadoEm(),
				produto.atualizadoEm());
	}

}
