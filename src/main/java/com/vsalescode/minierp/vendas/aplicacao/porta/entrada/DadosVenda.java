package com.vsalescode.minierp.vendas.aplicacao.porta.entrada;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import com.vsalescode.minierp.vendas.dominio.ItemVenda;
import com.vsalescode.minierp.vendas.dominio.Venda;

public record DadosVenda(UUID identificador, List<Item> itens, BigDecimal total, Instant registradaEm) {

	public static DadosVenda aPartirDe(Venda venda) {
		return new DadosVenda(
				venda.identificador().valor(),
				venda.itens().stream().map(Item::aPartirDe).toList(),
				venda.total(),
				venda.registradaEm());
	}

	public record Item(UUID identificadorProduto, int quantidade, BigDecimal precoUnitario, BigDecimal subtotal) {

		static Item aPartirDe(ItemVenda item) {
			return new Item(item.identificadorProduto(), item.quantidade(), item.precoUnitario(), item.subtotal());
		}

	}

}
