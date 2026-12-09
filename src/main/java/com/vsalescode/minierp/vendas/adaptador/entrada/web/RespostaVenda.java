package com.vsalescode.minierp.vendas.adaptador.entrada.web;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import com.vsalescode.minierp.vendas.aplicacao.porta.entrada.DadosVenda;

record RespostaVenda(UUID identificador, List<Item> itens, BigDecimal total, Instant registradaEm) {

	static RespostaVenda aPartirDe(DadosVenda dados) {
		return new RespostaVenda(
				dados.identificador(),
				dados.itens().stream()
						.map(item -> new Item(item.identificadorProduto(), item.quantidade(), item.precoUnitario(),
								item.subtotal()))
						.toList(),
				dados.total(),
				dados.registradaEm());
	}

	record Item(UUID identificadorProduto, int quantidade, BigDecimal precoUnitario, BigDecimal subtotal) {
	}

}
