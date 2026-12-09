package com.vsalescode.minierp.vendas.dominio;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Um produto vendido. O preço unitário é o do cadastro no momento da venda e não muda depois.
 */
public record ItemVenda(UUID identificadorProduto, int quantidade, BigDecimal precoUnitario) {

	public ItemVenda {
		if (identificadorProduto == null) {
			throw new ExcecaoVendaInvalida("O produto do item não pode ser nulo");
		}
		if (quantidade <= 0) {
			throw new ExcecaoVendaInvalida("A quantidade de cada item deve ser maior que zero");
		}
		if (precoUnitario == null || precoUnitario.signum() < 0) {
			throw new ExcecaoVendaInvalida("O preço unitário não pode ser nulo nem negativo");
		}
	}

	public BigDecimal subtotal() {
		return precoUnitario.multiply(BigDecimal.valueOf(quantidade));
	}

}
