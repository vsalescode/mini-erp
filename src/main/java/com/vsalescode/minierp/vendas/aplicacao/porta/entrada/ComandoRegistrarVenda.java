package com.vsalescode.minierp.vendas.aplicacao.porta.entrada;

import java.util.List;
import java.util.UUID;

import com.vsalescode.minierp.vendas.dominio.ExcecaoVendaInvalida;

public record ComandoRegistrarVenda(String chaveIdempotencia, List<Item> itens) {

	public ComandoRegistrarVenda {
		if (chaveIdempotencia == null || chaveIdempotencia.isBlank()) {
			throw new ExcecaoVendaInvalida("A chave de idempotência não pode estar vazia");
		}
		if (chaveIdempotencia.length() > 255) {
			throw new ExcecaoVendaInvalida("A chave de idempotência deve ter no máximo 255 caracteres");
		}
		itens = itens == null ? List.of() : List.copyOf(itens);
	}

	public record Item(UUID identificadorProduto, int quantidade) {

		public Item {
			if (identificadorProduto == null) {
				throw new ExcecaoVendaInvalida("O produto do item não pode ser nulo");
			}
			if (quantidade <= 0) {
				throw new ExcecaoVendaInvalida("A quantidade de cada item deve ser maior que zero");
			}
		}

	}

}
