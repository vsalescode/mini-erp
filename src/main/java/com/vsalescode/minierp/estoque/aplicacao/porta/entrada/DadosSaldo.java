package com.vsalescode.minierp.estoque.aplicacao.porta.entrada;

import java.time.Instant;
import java.util.UUID;

/**
 * Saldo atual de um produto. {@code atualizadoEm} é nulo enquanto o produto nunca foi movimentado.
 */
public record DadosSaldo(UUID identificadorProduto, int quantidade, Instant atualizadoEm) {
}
