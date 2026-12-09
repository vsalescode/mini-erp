package com.vsalescode.minierp.estoque.aplicacao.servico;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;

import com.vsalescode.minierp.estoque.aplicacao.ExcecaoEstoqueInsuficiente;
import com.vsalescode.minierp.estoque.aplicacao.porta.entrada.ComandoRegistrarMovimentacao;
import com.vsalescode.minierp.estoque.aplicacao.porta.entrada.ConsultarSaldoCasoDeUso;
import com.vsalescode.minierp.estoque.aplicacao.porta.entrada.DadosMovimentacao;
import com.vsalescode.minierp.estoque.aplicacao.porta.entrada.RegistrarMovimentacaoCasoDeUso;
import com.vsalescode.minierp.estoque.dominio.TipoMovimentacao;
import com.vsalescode.minierp.suporte.DadosDeTeste;
import com.vsalescode.minierp.suporte.TesteIntegracao;

/**
 * Dispara várias movimentações ao mesmo tempo contra o PostgreSQL real.
 */
class ConcorrenciaEstoqueTestes extends TesteIntegracao {

	@Autowired
	private RegistrarMovimentacaoCasoDeUso registrar;

	@Autowired
	private ConsultarSaldoCasoDeUso consultarSaldo;

	@Autowired
	private JdbcClient jdbc;

	private UUID produto;

	@BeforeEach
	void preparar() {
		DadosDeTeste dados = new DadosDeTeste(jdbc);
		dados.limparBanco();
		produto = dados.produto("CAD", "Caderno", dados.categoria("Papelaria", true));
	}

	@Test
	void saidasSimultaneasNuncaDeixamOSaldoNegativo() throws Exception {
		registrar.executar(comando("entrada", TipoMovimentacao.ENTRADA, 10));
		int saidas = 25;

		List<Future<DadosMovimentacao>> respostas = disparar(saidas,
				i -> comando("saida-" + i, TipoMovimentacao.SAIDA, 1));

		int aceitas = 0;
		int recusadas = 0;
		for (Future<DadosMovimentacao> resposta : respostas) {
			try {
				resposta.get();
				aceitas++;
			} catch (ExecutionException excecao) {
				assertThat(excecao.getCause()).isInstanceOf(ExcecaoEstoqueInsuficiente.class);
				recusadas++;
			}
		}

		assertThat(aceitas).isEqualTo(10);
		assertThat(recusadas).isEqualTo(15);
		assertThat(consultarSaldo.executar(produto).quantidade()).isZero();
	}

	@Test
	void aMesmaEntradaRepetidaAoMesmoTempoSomaUmaVezSo() throws Exception {
		List<Future<DadosMovimentacao>> respostas = disparar(8,
				i -> comando("mesma-chave", TipoMovimentacao.ENTRADA, 5));

		DadosMovimentacao primeira = respostas.getFirst().get();
		for (Future<DadosMovimentacao> resposta : respostas) {
			assertThat(resposta.get().identificador()).isEqualTo(primeira.identificador());
		}
		assertThat(consultarSaldo.executar(produto).quantidade()).isEqualTo(5);
	}

	private List<Future<DadosMovimentacao>> disparar(int quantidade, Fabrica fabrica) throws InterruptedException {
		CountDownLatch largada = new CountDownLatch(1);
		List<Future<DadosMovimentacao>> respostas = new ArrayList<>();
		try (ExecutorService executor = Executors.newFixedThreadPool(quantidade)) {
			for (int i = 0; i < quantidade; i++) {
				ComandoRegistrarMovimentacao comando = fabrica.criar(i);
				respostas.add(executor.submit(() -> {
					largada.await();
					return registrar.executar(comando);
				}));
			}
			largada.countDown();
		}
		return respostas;
	}

	private ComandoRegistrarMovimentacao comando(String chave, TipoMovimentacao tipo, int quantidade) {
		return new ComandoRegistrarMovimentacao(chave, produto, tipo, quantidade, null);
	}

	@FunctionalInterface
	private interface Fabrica {
		ComandoRegistrarMovimentacao criar(int indice);
	}

}
