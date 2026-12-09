package com.vsalescode.minierp.vendas.aplicacao.servico;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.function.IntFunction;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;

import com.vsalescode.minierp.suporte.DadosDeTeste;
import com.vsalescode.minierp.suporte.TesteIntegracao;
import com.vsalescode.minierp.vendas.aplicacao.ExcecaoEstoqueInsuficienteParaVenda;
import com.vsalescode.minierp.vendas.aplicacao.porta.entrada.ComandoRegistrarVenda;
import com.vsalescode.minierp.vendas.aplicacao.porta.entrada.DadosVenda;
import com.vsalescode.minierp.vendas.aplicacao.porta.entrada.RegistrarVendaCasoDeUso;

/**
 * Dispara várias vendas ao mesmo tempo contra o PostgreSQL real.
 */
class ConcorrenciaVendasTestes extends TesteIntegracao {

	@Autowired
	private RegistrarVendaCasoDeUso registrarVenda;

	@Autowired
	private JdbcClient jdbc;

	private DadosDeTeste dados;
	private UUID caderno;
	private UUID lapis;

	@BeforeEach
	void preparar() {
		dados = new DadosDeTeste(jdbc);
		dados.limparBanco();
		UUID papelaria = dados.categoria("Papelaria", true);
		caderno = dados.produto("CAD", "Caderno", papelaria);
		lapis = dados.produto("LAP", "Lápis", papelaria);
	}

	@Test
	void aMesmaVendaRepetidaAoMesmoTempoBaixaOEstoqueUmaVezSo() throws Exception {
		dados.saldo(caderno, 10);

		List<Future<DadosVenda>> respostas = disparar(8, i -> venda("mesma-chave", item(caderno, 3)));

		UUID primeira = respostas.getFirst().get().identificador();
		for (Future<DadosVenda> resposta : respostas) {
			assertThat(resposta.get().identificador()).isEqualTo(primeira);
		}
		assertThat(dados.contar("venda")).isEqualTo(1);
		assertThat(dados.saldoDe(caderno)).isEqualTo(7);
	}

	@Test
	void vendasSimultaneasNaoVendemMaisDoQueOEstoque() throws Exception {
		dados.saldo(caderno, 5);

		List<Future<DadosVenda>> respostas = disparar(20, i -> venda("venda-" + i, item(caderno, 1)));

		int aceitas = 0;
		for (Future<DadosVenda> resposta : respostas) {
			try {
				resposta.get();
				aceitas++;
			} catch (ExecutionException excecao) {
				assertThat(excecao.getCause()).isInstanceOf(ExcecaoEstoqueInsuficienteParaVenda.class);
			}
		}

		assertThat(aceitas).isEqualTo(5);
		assertThat(dados.contar("venda")).isEqualTo(5);
		assertThat(dados.saldoDe(caderno)).isZero();
	}

	@Test
	void vendasComOsMesmosProdutosEmOrdemTrocadaNaoTravamUmaAOutra() throws Exception {
		dados.saldo(caderno, 1000);
		dados.saldo(lapis, 1000);

		// Metade pede caderno e lápis, a outra metade lápis e caderno. Sem uma ordem fixa de baixa,
		// duas transações poderiam esperar uma pela outra para sempre (deadlock).
		List<Future<DadosVenda>> respostas = disparar(20, i -> i % 2 == 0
				? venda("venda-" + i, item(caderno, 1), item(lapis, 1))
				: venda("venda-" + i, item(lapis, 1), item(caderno, 1)));

		for (Future<DadosVenda> resposta : respostas) {
			resposta.get();
		}
		assertThat(dados.saldoDe(caderno)).isEqualTo(980);
		assertThat(dados.saldoDe(lapis)).isEqualTo(980);
	}

	private List<Future<DadosVenda>> disparar(int quantidade, IntFunction<ComandoRegistrarVenda> fabrica)
			throws InterruptedException {
		CountDownLatch largada = new CountDownLatch(1);
		List<Future<DadosVenda>> respostas = new ArrayList<>();
		try (ExecutorService executor = Executors.newFixedThreadPool(quantidade)) {
			for (int i = 0; i < quantidade; i++) {
				ComandoRegistrarVenda comando = fabrica.apply(i);
				respostas.add(executor.submit(() -> {
					largada.await();
					return registrarVenda.executar(comando);
				}));
			}
			largada.countDown();
		}
		return respostas;
	}

	private static ComandoRegistrarVenda venda(String chave, ComandoRegistrarVenda.Item... itens) {
		return new ComandoRegistrarVenda(chave, List.of(itens));
	}

	private static ComandoRegistrarVenda.Item item(UUID produto, int quantidade) {
		return new ComandoRegistrarVenda.Item(produto, quantidade);
	}

}
