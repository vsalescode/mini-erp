package com.vsalescode.minierp.estoque.adaptador.entrada.web;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;
import org.springframework.web.context.WebApplicationContext;

import com.vsalescode.minierp.suporte.DadosDeTeste;
import com.vsalescode.minierp.suporte.TesteIntegracao;

class ControladorEstoqueTestes extends TesteIntegracao {

	@Autowired
	private WebApplicationContext contexto;

	@Autowired
	private JdbcClient jdbc;

	private MockMvcTester mvc;
	private UUID caderno;

	@BeforeEach
	void preparar() {
		mvc = MockMvcTester.from(contexto);
		DadosDeTeste dados = new DadosDeTeste(jdbc);
		dados.limparBanco();
		caderno = dados.produto("CAD", "Caderno", dados.categoria("Papelaria", true));
	}

	@Test
	void produtoNuncaMovimentadoTemSaldoZero() {
		MvcTestResult resultado = mvc.get().uri("/api/produtos/{id}/estoque", caderno).exchange();

		assertThat(resultado).hasStatusOk();
		assertThat(resultado).bodyJson().extractingPath("$.quantidade").isEqualTo(0);
		assertThat(resultado).bodyJson().extractingPath("$.atualizadoEm").isNull();
	}

	@Test
	void entradaESaidaAtualizamOSaldo() {
		MvcTestResult entrada = movimentar("e1", "ENTRADA", 10);
		MvcTestResult saida = movimentar("s1", "SAIDA", 3);

		assertThat(entrada).hasStatus(HttpStatus.CREATED);
		assertThat(entrada).bodyJson().extractingPath("$.saldoApos").isEqualTo(10);
		assertThat(saida).hasStatus(HttpStatus.CREATED);
		assertThat(saida).bodyJson().extractingPath("$.saldoApos").isEqualTo(7);
		assertThat(saldo()).isEqualTo(7);
	}

	@Test
	void recusaSaidaMaiorQueOSaldoSemRegistrarNada() {
		movimentar("e1", "ENTRADA", 2);

		MvcTestResult resultado = movimentar("s1", "SAIDA", 3);

		assertThat(resultado).hasStatus(HttpStatus.CONFLICT);
		assertThat(resultado).bodyJson().extractingPath("$.detail")
				.isEqualTo("Saldo insuficiente para retirar 3 unidade(s)");
		assertThat(saldo()).isEqualTo(2);
		assertThat(quantidadeMovimentacoes()).isEqualTo(1);
	}

	@Test
	void aChaveDeUmaSaidaRecusadaPodeSerUsadaDeNovo() {
		movimentar("s1", "SAIDA", 1);
		movimentar("e1", "ENTRADA", 1);

		MvcTestResult resultado = movimentar("s1", "SAIDA", 1);

		assertThat(resultado).hasStatus(HttpStatus.CREATED);
		assertThat(saldo()).isEqualTo(0);
	}

	@Test
	void repetirARequisicaoNaoMexeNoSaldoDeNovo() throws Exception {
		movimentar("e1", "ENTRADA", 10);
		String primeira = movimentar("s1", "SAIDA", 4).getResponse().getContentAsString();

		MvcTestResult repetida = movimentar("s1", "SAIDA", 4);

		assertThat(repetida).hasStatus(HttpStatus.CREATED);
		assertThat(repetida).bodyText().isEqualTo(primeira);
		assertThat(saldo()).isEqualTo(6);
	}

	@Test
	void recusaChaveReutilizadaComOutroConteudo() {
		movimentar("e1", "ENTRADA", 10);

		MvcTestResult resultado = movimentar("e1", "ENTRADA", 5);

		assertThat(resultado).hasStatus(HttpStatus.UNPROCESSABLE_CONTENT);
		assertThat(saldo()).isEqualTo(10);
	}

	@Test
	void recusaQuantidadeZero() {
		assertThat(movimentar("e1", "ENTRADA", 0)).hasStatus(HttpStatus.BAD_REQUEST);
	}

	@Test
	void exigeAChaveDeIdempotencia() {
		MvcTestResult resultado = mvc.post().uri("/api/produtos/{id}/estoque/movimentacoes", caderno)
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{ "tipo": "ENTRADA", "quantidade": 1 }
						""")
				.exchange();

		assertThat(resultado).hasStatus(HttpStatus.BAD_REQUEST);
	}

	@Test
	void respondeNaoEncontradoParaProdutoInexistente() {
		UUID inexistente = UUID.randomUUID();

		assertThat(mvc.get().uri("/api/produtos/{id}/estoque", inexistente).exchange())
				.hasStatus(HttpStatus.NOT_FOUND);
		assertThat(mvc.post().uri("/api/produtos/{id}/estoque/movimentacoes", inexistente)
				.header("Idempotency-Key", "e1")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{ "tipo": "ENTRADA", "quantidade": 1 }
						""")
				.exchange())
				.hasStatus(HttpStatus.NOT_FOUND);
	}

	private MvcTestResult movimentar(String chave, String tipo, int quantidade) {
		return mvc.post().uri("/api/produtos/{id}/estoque/movimentacoes", caderno)
				.header("Idempotency-Key", chave)
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{ "tipo": "%s", "quantidade": %d }
						""".formatted(tipo, quantidade))
				.exchange();
	}

	private int saldo() {
		return jdbc.sql("select coalesce(sum(quantidade), 0) from saldo_estoque where identificador_produto = :p")
				.param("p", caderno)
				.query(Integer.class)
				.single();
	}

	private long quantidadeMovimentacoes() {
		return jdbc.sql("select count(*) from movimentacao_estoque").query(Long.class).single();
	}

}
