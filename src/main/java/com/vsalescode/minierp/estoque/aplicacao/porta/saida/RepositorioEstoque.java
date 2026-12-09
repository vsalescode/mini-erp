package com.vsalescode.minierp.estoque.aplicacao.porta.saida;

import java.time.Instant;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.UUID;

import com.vsalescode.minierp.estoque.aplicacao.porta.entrada.DadosMovimentacao;
import com.vsalescode.minierp.estoque.aplicacao.porta.entrada.DadosSaldo;
import com.vsalescode.minierp.estoque.dominio.TipoMovimentacao;

/**
 * Guarda saldos e movimentações. Todas as operações devem rodar na mesma transação do caso de uso.
 */
public interface RepositorioEstoque {

	/**
	 * Grava a movimentação se a chave de idempotência ainda não foi usada. Se outra transação estiver
	 * gravando a mesma chave, espera ela terminar.
	 *
	 * @return {@code true} se gravou; {@code false} se a chave já existia
	 */
	boolean reservarMovimentacao(UUID identificador, String chaveIdempotencia, UUID identificadorProduto,
			TipoMovimentacao tipo, int quantidade, String observacao, Instant registradaEm);

	Optional<DadosMovimentacao> buscarMovimentacaoPorChave(String chaveIdempotencia);

	/** Soma ao saldo, criando-o se o produto ainda não tiver um, e devolve o saldo novo. */
	int adicionar(UUID identificadorProduto, int quantidade, Instant atualizadoEm);

	/**
	 * Subtrai do saldo só se houver quantidade suficiente, numa única instrução atômica.
	 *
	 * @return o saldo novo, ou vazio se o saldo não era suficiente
	 */
	OptionalInt retirar(UUID identificadorProduto, int quantidade, Instant atualizadoEm);

	void registrarSaldoApos(UUID identificadorMovimentacao, int saldoApos);

	Optional<DadosSaldo> buscarSaldo(UUID identificadorProduto);

}
