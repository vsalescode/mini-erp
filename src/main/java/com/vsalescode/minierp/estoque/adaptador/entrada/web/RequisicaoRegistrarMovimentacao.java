package com.vsalescode.minierp.estoque.adaptador.entrada.web;

import com.vsalescode.minierp.estoque.dominio.TipoMovimentacao;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

record RequisicaoRegistrarMovimentacao(
		@NotNull TipoMovimentacao tipo,
		@NotNull @Positive @Max(1_000_000) Integer quantidade,
		@Size(max = 500) String observacao) {
}
