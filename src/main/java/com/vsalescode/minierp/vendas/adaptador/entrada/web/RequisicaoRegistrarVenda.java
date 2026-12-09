package com.vsalescode.minierp.vendas.adaptador.entrada.web;

import java.util.List;
import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

record RequisicaoRegistrarVenda(@NotEmpty @Size(max = 100) List<@Valid @NotNull Item> itens) {

	record Item(@NotNull UUID identificadorProduto, @NotNull @Positive @Max(1_000_000) Integer quantidade) {
	}

}
