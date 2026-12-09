package com.vsalescode.minierp.catalogo.produto.adaptador.entrada.web;

import java.math.BigDecimal;
import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

record RequisicaoCriarProduto(
		@NotBlank @Size(max = 40) String sku,
		@NotBlank @Size(max = 150) String nome,
		@NotNull BigDecimal precoVenda,
		@NotNull UUID identificadorCategoria) {
}
