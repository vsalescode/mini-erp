package com.vsalescode.minierp.estoque.aplicacao.porta.entrada;

import java.time.Instant;
import java.util.UUID;

import com.vsalescode.minierp.estoque.dominio.TipoMovimentacao;

public record DadosMovimentacao(
		UUID identificador,
		UUID identificadorProduto,
		TipoMovimentacao tipo,
		int quantidade,
		String observacao,
		int saldoApos,
		Instant registradaEm) {
}
