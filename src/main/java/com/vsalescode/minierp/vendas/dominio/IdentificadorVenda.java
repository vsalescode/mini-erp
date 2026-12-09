package com.vsalescode.minierp.vendas.dominio;

import java.util.Objects;
import java.util.UUID;

public record IdentificadorVenda(UUID valor) {

	public IdentificadorVenda {
		Objects.requireNonNull(valor, "O identificador da venda não pode ser nulo");
	}

	public static IdentificadorVenda novo() {
		return new IdentificadorVenda(UUID.randomUUID());
	}

}
