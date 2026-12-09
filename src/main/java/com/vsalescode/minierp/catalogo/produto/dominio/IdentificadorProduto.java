package com.vsalescode.minierp.catalogo.produto.dominio;

import java.util.Objects;
import java.util.UUID;

public record IdentificadorProduto(UUID valor) {

	public IdentificadorProduto {
		Objects.requireNonNull(valor, "O identificador do produto não pode ser nulo");
	}

	public static IdentificadorProduto novo() {
		return new IdentificadorProduto(UUID.randomUUID());
	}

}
