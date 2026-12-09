package com.vsalescode.minierp.catalogo.categoria.adaptador.entrada.web;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

record RequisicaoCriarCategoria(
		@NotBlank @Size(max = 120) String nome,
		@Size(max = 500) String descricao) {
}
