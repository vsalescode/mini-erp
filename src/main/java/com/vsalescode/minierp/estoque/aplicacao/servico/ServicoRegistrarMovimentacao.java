package com.vsalescode.minierp.estoque.aplicacao.servico;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

import com.vsalescode.minierp.compartilhado.aplicacao.Relogio;
import com.vsalescode.minierp.estoque.aplicacao.ExcecaoChaveMovimentacaoReutilizada;
import com.vsalescode.minierp.estoque.aplicacao.ExcecaoEstoqueInsuficiente;
import com.vsalescode.minierp.estoque.aplicacao.ExcecaoProdutoSemCadastro;
import com.vsalescode.minierp.estoque.aplicacao.porta.entrada.ComandoRegistrarMovimentacao;
import com.vsalescode.minierp.estoque.aplicacao.porta.entrada.DadosMovimentacao;
import com.vsalescode.minierp.estoque.aplicacao.porta.entrada.RegistrarMovimentacaoCasoDeUso;
import com.vsalescode.minierp.estoque.aplicacao.porta.saida.ProdutosDoEstoque;
import com.vsalescode.minierp.estoque.aplicacao.porta.saida.RepositorioEstoque;

import lombok.RequiredArgsConstructor;

/**
 * Registra uma entrada ou saída de estoque.
 *
 * <p>A movimentação é gravada primeiro, reservando a chave de idempotência; só quem reservou a chave
 * mexe no saldo. Repetir a requisição devolve a movimentação original sem alterar o saldo de novo.
 * Se a saída não tiver saldo suficiente, a exceção desfaz a transação inteira, inclusive a reserva.
 */
@RequiredArgsConstructor
public final class ServicoRegistrarMovimentacao implements RegistrarMovimentacaoCasoDeUso {

	private final RepositorioEstoque repositorio;
	private final ProdutosDoEstoque produtos;
	private final Relogio relogio;

	@Override
	public DadosMovimentacao executar(ComandoRegistrarMovimentacao comando) {
		if (!produtos.existe(comando.identificadorProduto())) {
			throw new ExcecaoProdutoSemCadastro("Produto não encontrado");
		}

		UUID identificador = UUID.randomUUID();
		Instant agora = relogio.agora();
		boolean reservou = repositorio.reservarMovimentacao(
				identificador,
				comando.chaveIdempotencia(),
				comando.identificadorProduto(),
				comando.tipo(),
				comando.quantidade(),
				comando.observacao(),
				agora);

		if (!reservou) {
			return movimentacaoJaRegistrada(comando);
		}

		int saldoApos = switch (comando.tipo()) {
			case ENTRADA -> repositorio.adicionar(comando.identificadorProduto(), comando.quantidade(), agora);
			case SAIDA -> repositorio.retirar(comando.identificadorProduto(), comando.quantidade(), agora)
					.orElseThrow(() -> new ExcecaoEstoqueInsuficiente(
							"Saldo insuficiente para retirar " + comando.quantidade() + " unidade(s)"));
		};
		repositorio.registrarSaldoApos(identificador, saldoApos);

		return new DadosMovimentacao(
				identificador,
				comando.identificadorProduto(),
				comando.tipo(),
				comando.quantidade(),
				comando.observacao(),
				saldoApos,
				agora);
	}

	private DadosMovimentacao movimentacaoJaRegistrada(ComandoRegistrarMovimentacao comando) {
		DadosMovimentacao existente = repositorio.buscarMovimentacaoPorChave(comando.chaveIdempotencia())
				.orElseThrow(() -> new IllegalStateException("A movimentação reservada não foi encontrada"));

		boolean mesmoConteudo = existente.identificadorProduto().equals(comando.identificadorProduto())
				&& existente.tipo() == comando.tipo()
				&& existente.quantidade() == comando.quantidade()
				&& Objects.equals(existente.observacao(), comando.observacao());
		if (!mesmoConteudo) {
			throw new ExcecaoChaveMovimentacaoReutilizada(
					"A chave de idempotência já foi usada com outro conteúdo");
		}

		return existente;
	}

}
