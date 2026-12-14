package com.vsalescode.minierp.catalogo.produto.aplicacao.porta.entrada;

import java.util.Locale;
import java.util.UUID;

import com.vsalescode.minierp.compartilhado.aplicacao.ExcecaoPaginacaoInvalida;

/**
 * Filtros opcionais por nome (trecho, sem diferenciar maiúsculas), SKU (exato) e categoria. O resultado vem
 * ordenado por nome.
 */
public record ConsultaProdutos(String nome, String sku, UUID identificadorCategoria, int pagina, int tamanho) {

	public static final int TAMANHO_MAXIMO = 100;

	public ConsultaProdutos {
		if (pagina < 0) {
			throw new ExcecaoPaginacaoInvalida("O número da página não pode ser negativo");
		}
		if (tamanho < 1 || tamanho > TAMANHO_MAXIMO) {
			throw new ExcecaoPaginacaoInvalida("O tamanho da página deve estar entre 1 e 100");
		}

		nome = nome == null || nome.isBlank() ? null : nome.strip();
		sku = sku == null || sku.isBlank() ? null : sku.strip().toUpperCase(Locale.ROOT);
	}

}
