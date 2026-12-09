package com.vsalescode.minierp.vendas.adaptador.entrada.web;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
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

import com.jayway.jsonpath.JsonPath;

import com.vsalescode.minierp.suporte.DadosDeTeste;
import com.vsalescode.minierp.suporte.TesteIntegracao;

class ControladorVendasTestes extends TesteIntegracao {

	@Autowired
	private WebApplicationContext contexto;

	@Autowired
	private JdbcClient jdbc;

	private MockMvcTester mvc;
	private DadosDeTeste dados;
	private UUID caderno;
	private UUID lapis;

	@BeforeEach
	void preparar() {
		mvc = MockMvcTester.from(contexto);
		dados = new DadosDeTeste(jdbc);
		dados.limparBanco();
		UUID papelaria = dados.categoria("Papelaria", true);
		caderno = dados.produto("CAD", "Caderno", papelaria, new BigDecimal("24.90"));
		lapis = dados.produto("LAP", "Lápis", papelaria, new BigDecimal("1.50"));
		dados.saldo(caderno, 10);
		dados.saldo(lapis, 100);
	}

	@Test
	void registraAVendaEBaixaOEstoque() {
		MvcTestResult resultado = vender("v1", itens(caderno, 2, lapis, 3));

		assertThat(resultado).hasStatus(HttpStatus.CREATED);
		assertThat(resultado).bodyJson().extractingPath("$.total").isEqualTo(54.30);
		assertThat(resultado).bodyJson().extractingPath("$.itens.length()").isEqualTo(2);
		assertThat(dados.saldoDe(caderno)).isEqualTo(8);
		assertThat(dados.saldoDe(lapis)).isEqualTo(97);
	}

	@Test
	void guardaOPrecoDoMomentoDaVenda() throws Exception {
		String corpo = vender("v1", itens(caderno, 1)).getResponse().getContentAsString();
		String identificador = JsonPath.read(corpo, "$.identificador");
		jdbc.sql("update produto set preco_venda = 99.00 where identificador = :id").param("id", caderno).update();

		MvcTestResult resultado = mvc.get().uri("/api/vendas/{id}", identificador).exchange();

		assertThat(resultado).hasStatusOk();
		assertThat(resultado).bodyJson().extractingPath("$.itens[0].precoUnitario").isEqualTo(24.90);
	}

	@Test
	void faltaDeEstoqueEmUmItemCancelaAVendaInteira() {
		MvcTestResult resultado = vender("v1", itens(lapis, 5, caderno, 11));

		assertThat(resultado).hasStatus(HttpStatus.CONFLICT);
		assertThat(dados.saldoDe(caderno)).isEqualTo(10);
		assertThat(dados.saldoDe(lapis)).isEqualTo(100);
		assertThat(dados.contar("venda")).isZero();
		assertThat(dados.contar("movimentacao_estoque")).isZero();
	}

	@Test
	void repetirARequisicaoDevolveAMesmaVendaSemBaixarDeNovo() throws Exception {
		String primeira = vender("v1", itens(caderno, 2)).getResponse().getContentAsString();

		MvcTestResult repetida = vender("v1", itens(caderno, 2));

		assertThat(repetida).hasStatus(HttpStatus.CREATED);
		assertThat(repetida).bodyText().isEqualTo(primeira);
		assertThat(dados.saldoDe(caderno)).isEqualTo(8);
		assertThat(dados.contar("venda")).isEqualTo(1);
	}

	@Test
	void recusaChaveReutilizadaComOutrosItens() {
		vender("v1", itens(caderno, 2));

		MvcTestResult resultado = vender("v1", itens(caderno, 3));

		assertThat(resultado).hasStatus(HttpStatus.UNPROCESSABLE_CONTENT);
		assertThat(dados.saldoDe(caderno)).isEqualTo(8);
	}

	@Test
	void recusaProdutoInexistente() {
		MvcTestResult resultado = vender("v1", itens(UUID.randomUUID(), 1));

		assertThat(resultado).hasStatus(HttpStatus.UNPROCESSABLE_CONTENT);
	}

	@Test
	void recusaProdutoRepetidoNaVenda() {
		MvcTestResult resultado = vender("v1", itens(caderno, 1, caderno, 2));

		assertThat(resultado).hasStatus(HttpStatus.BAD_REQUEST);
		assertThat(dados.saldoDe(caderno)).isEqualTo(10);
	}

	@Test
	void recusaVendaSemItens() {
		assertThat(vender("v1", "{ \"itens\": [] }")).hasStatus(HttpStatus.BAD_REQUEST);
	}

	@Test
	void respondeNaoEncontradoParaVendaInexistente() {
		assertThat(mvc.get().uri("/api/vendas/{id}", UUID.randomUUID()).exchange()).hasStatus(HttpStatus.NOT_FOUND);
	}

	@Test
	void listaDaMaisRecenteParaAMaisAntiga() {
		vender("v1", itens(caderno, 1));
		vender("v2", itens(lapis, 1));

		MvcTestResult resultado = mvc.get().uri("/api/vendas?tamanho=1").exchange();

		assertThat(resultado).hasStatusOk();
		assertThat(resultado).bodyJson().extractingPath("$.totalElementos").isEqualTo(2);
		assertThat(resultado).bodyJson().extractingPath("$.conteudo[0].itens[0].identificadorProduto")
				.isEqualTo(lapis.toString());
	}

	private MvcTestResult vender(String chave, String corpo) {
		return mvc.post().uri("/api/vendas")
				.header("Idempotency-Key", chave)
				.contentType(MediaType.APPLICATION_JSON)
				.content(corpo)
				.exchange();
	}

	private static String itens(Object... produtoEQuantidade) {
		StringBuilder json = new StringBuilder("{ \"itens\": [");
		for (int i = 0; i < produtoEQuantidade.length; i += 2) {
			if (i > 0) {
				json.append(", ");
			}
			json.append("{ \"identificadorProduto\": \"").append(produtoEQuantidade[i])
					.append("\", \"quantidade\": ").append(produtoEQuantidade[i + 1]).append(" }");
		}
		return json.append("] }").toString();
	}

}
