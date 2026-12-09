package com.vsalescode.minierp;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;
import org.springframework.web.context.WebApplicationContext;

import com.vsalescode.minierp.suporte.TesteIntegracao;

class DocumentacaoApiTestes extends TesteIntegracao {

	@Autowired
	private WebApplicationContext contexto;

	private MockMvcTester mvc;

	@BeforeEach
	void preparar() {
		mvc = MockMvcTester.from(contexto);
	}

	@Test
	void publicaAEspecificacaoOpenApiComTodosOsEndpoints() {
		MvcTestResult resultado = mvc.get().uri("/v3/api-docs").exchange();

		assertThat(resultado).hasStatusOk();
		var json = assertThat(resultado).bodyJson();
		json.extractingPath("$.info.title").isEqualTo("Mini ERP");
		json.extractingPath("$.paths").asMap().containsKeys(
				"/api/categorias",
				"/api/produtos",
				"/api/produtos/{identificador}",
				"/api/produtos/{identificadorProduto}/estoque",
				"/api/produtos/{identificadorProduto}/estoque/movimentacoes",
				"/api/vendas",
				"/api/vendas/{identificador}",
				"/api/relatorios/produtos-mais-vendidos");
		json.extractingPath("$.paths['/api/vendas'].post.summary")
				.isEqualTo("Registra uma venda e baixa o estoque (exige Idempotency-Key)");
	}

	@Test
	void serveOSwaggerUi() {
		assertThat(mvc.get().uri("/swagger-ui/index.html").exchange()).hasStatusOk();
	}

}
