package com.vsalescode.minierp.relatorios;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;
import org.springframework.web.context.WebApplicationContext;

import com.vsalescode.minierp.suporte.DadosDeTeste;
import com.vsalescode.minierp.suporte.TesteIntegracao;

class RelatorioProdutosMaisVendidosTestes extends TesteIntegracao {

	private static final String DEZEMBRO = "/api/relatorios/produtos-mais-vendidos?inicio=2026-12-01&fim=2026-12-31";

	@Autowired
	private WebApplicationContext contexto;

	@Autowired
	private JdbcClient jdbc;

	private MockMvcTester mvc;
	private DadosDeTeste dados;
	private UUID papelaria;
	private UUID caderno;
	private UUID lapis;
	private UUID mochila;

	@BeforeEach
	void preparar() {
		mvc = MockMvcTester.from(contexto);
		dados = new DadosDeTeste(jdbc);
		dados.limparBanco();
		papelaria = dados.categoria("Papelaria", true);
		caderno = dados.produto("CAD", "Caderno", papelaria);
		lapis = dados.produto("LAP", "Lápis", papelaria);
		mochila = dados.produto("MOC", "Mochila", papelaria);
		UUID borracha = dados.produto("BOR", "Borracha", papelaria);
		dados.saldo(caderno, 7);

		dados.venda(Instant.parse("2026-11-30T23:59:59Z"), item(borracha, 3, "2.00"));
		dados.venda(Instant.parse("2026-12-05T10:00:00Z"), item(caderno, 2, "24.90"), item(lapis, 10, "1.50"));
		dados.venda(Instant.parse("2026-12-06T15:30:00Z"), item(caderno, 1, "24.90"));
		dados.venda(Instant.parse("2026-12-31T23:59:59Z"), item(mochila, 1, "150.00"));
		dados.venda(Instant.parse("2027-01-01T00:00:00Z"), item(borracha, 1, "2.00"));
	}

	@Test
	void rankeiaPorFaturamentoDentroDoPeriodo() {
		MvcTestResult resultado = mvc.get().uri(DEZEMBRO).exchange();

		assertThat(resultado).hasStatusOk();
		var json = assertThat(resultado).bodyJson();
		json.extractingPath("$.totalVendas").isEqualTo(3);
		json.extractingPath("$.faturamentoTotal").isEqualTo(239.70);
		json.extractingPath("$.produtos.length()").isEqualTo(3);
		json.extractingPath("$.produtos[0].sku").isEqualTo("MOC");
		json.extractingPath("$.produtos[0].participacaoPercentual").isEqualTo(62.58);
		json.extractingPath("$.produtos[1].sku").isEqualTo("CAD");
		json.extractingPath("$.produtos[1].posicao").isEqualTo(2);
		json.extractingPath("$.produtos[1].quantidadeVendida").isEqualTo(3);
		json.extractingPath("$.produtos[1].faturamento").isEqualTo(74.70);
		json.extractingPath("$.produtos[1].participacaoPercentual").isEqualTo(31.16);
		json.extractingPath("$.produtos[1].saldoAtual").isEqualTo(7);
		json.extractingPath("$.produtos[2].sku").isEqualTo("LAP");
		json.extractingPath("$.produtos[2].participacaoPercentual").isEqualTo(6.26);
	}

	@Test
	void rankeiaPorQuantidade() {
		MvcTestResult resultado = mvc.get().uri(DEZEMBRO + "&criterio=QUANTIDADE").exchange();

		var json = assertThat(resultado).bodyJson();
		json.extractingPath("$.produtos[0].sku").isEqualTo("LAP");
		json.extractingPath("$.produtos[1].sku").isEqualTo("CAD");
		json.extractingPath("$.produtos[2].sku").isEqualTo("MOC");
	}

	@Test
	void produtosEmpatadosFicamNaMesmaPosicao() {
		UUID estojo = dados.produto("EST", "Estojo", papelaria);
		dados.venda(Instant.parse("2026-12-10T12:00:00Z"), item(estojo, 1, "150.00"));

		var json = assertThat(mvc.get().uri(DEZEMBRO).exchange()).bodyJson();

		json.extractingPath("$.produtos[0].posicao").isEqualTo(1);
		json.extractingPath("$.produtos[1].posicao").isEqualTo(1);
		json.extractingPath("$.produtos[2].posicao").isEqualTo(3);
	}

	@Test
	void respeitaOLimite() {
		assertThat(mvc.get().uri(DEZEMBRO + "&limite=2").exchange()).bodyJson()
				.extractingPath("$.produtos.length()").isEqualTo(2);
	}

	@Test
	void periodoSemVendasDevolveRelatorioVazio() {
		var json = assertThat(mvc.get()
				.uri("/api/relatorios/produtos-mais-vendidos?inicio=2025-01-01&fim=2025-01-31").exchange()).bodyJson();

		json.extractingPath("$.totalVendas").isEqualTo(0);
		json.extractingPath("$.faturamentoTotal").isEqualTo(0);
		json.extractingPath("$.produtos.length()").isEqualTo(0);
	}

	@Test
	void recusaPeriodoInvertido() {
		MvcTestResult resultado = mvc.get()
				.uri("/api/relatorios/produtos-mais-vendidos?inicio=2026-12-31&fim=2026-12-01").exchange();

		assertThat(resultado).hasStatus(HttpStatus.BAD_REQUEST);
		assertThat(resultado).bodyJson().extractingPath("$.detail")
				.isEqualTo("A data final não pode ser anterior à inicial");
	}

	@Test
	void exigeAsDatas() {
		assertThat(mvc.get().uri("/api/relatorios/produtos-mais-vendidos").exchange())
				.hasStatus(HttpStatus.BAD_REQUEST);
	}

	private static Object[] item(UUID produto, int quantidade, String preco) {
		return new Object[] { produto, quantidade, new BigDecimal(preco) };
	}

}
