package com.vsalescode.minierp.estoque.aplicacao.porta.entrada;

import java.util.UUID;

import com.vsalescode.minierp.estoque.aplicacao.ExcecaoMovimentacaoInvalida;
import com.vsalescode.minierp.estoque.dominio.TipoMovimentacao;

public record ComandoRegistrarMovimentacao(
		String chaveIdempotencia,
		UUID identificadorProduto,
		TipoMovimentacao tipo,
		int quantidade,
		String observacao) {

	public static final int TAMANHO_MAXIMO_CHAVE = 255;

	public ComandoRegistrarMovimentacao {
		if (chaveIdempotencia == null || chaveIdempotencia.isBlank()) {
			throw new ExcecaoMovimentacaoInvalida("A chave de idempotência não pode estar vazia");
		}
		if (chaveIdempotencia.length() > TAMANHO_MAXIMO_CHAVE) {
			throw new ExcecaoMovimentacaoInvalida("A chave de idempotência deve ter no máximo 255 caracteres");
		}
		if (identificadorProduto == null) {
			throw new ExcecaoMovimentacaoInvalida("O produto não pode ser nulo");
		}
		if (tipo == null) {
			throw new ExcecaoMovimentacaoInvalida("O tipo da movimentação não pode ser nulo");
		}
		if (quantidade <= 0) {
			throw new ExcecaoMovimentacaoInvalida("A quantidade deve ser maior que zero");
		}

		observacao = observacao == null || observacao.isBlank() ? null : observacao.strip();
	}

}
