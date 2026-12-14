package com.vsalescode.minierp.catalogo.produto.adaptador.entrada.web;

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

class ControladorProdutosTestes extends TesteIntegracao {

	@Autowired
	private WebApplicationContext contexto;

	@Autowired
	private JdbcClient jdbc;

	private MockMvcTester mvc;
	private DadosDeTeste dados;
	private UUID papelaria;

	@BeforeEach
	void preparar() {
		mvc = MockMvcTester.from(contexto);
		dados = new DadosDeTeste(jdbc);
		dados.limparBanco();
		papelaria = dados.categoria("Papelaria", true);
	}

	@Test
	void criaUmProduto() {
		MvcTestResult resultado = criar("""
				{ "sku": "cad-10", "nome": "Caderno 10 matérias", "precoVenda": 24.9, "identificadorCategoria": "%s" }
				""".formatted(papelaria));

		assertThat(resultado).hasStatus(HttpStatus.CREATED);
		assertThat(resultado).bodyJson().extractingPath("$.sku").isEqualTo("CAD-10");
		assertThat(resultado).bodyJson().extractingPath("$.precoVenda").isEqualTo(24.90);
		assertThat(resultado).bodyJson().extractingPath("$.identificadorCategoria").isEqualTo(papelaria.toString());
		assertThat(resultado).bodyJson().extractingPath("$.ativo").isEqualTo(true);
	}

	@Test
	void respondeConflitoAoRepetirOSkuSemDiferenciarMaiusculas() {
		criar(corpo("CAD-10", papelaria));

		MvcTestResult resultado = criar(corpo("cad-10", papelaria));

		assertThat(resultado).hasStatus(HttpStatus.CONFLICT);
		assertThat(resultado).bodyJson().extractingPath("$.detail")
				.isEqualTo("Já existe um produto com o SKU \"CAD-10\"");
	}

	@Test
	void recusaCategoriaInexistente() {
		MvcTestResult resultado = criar(corpo("CAD-10", UUID.randomUUID()));

		assertThat(resultado).hasStatus(HttpStatus.UNPROCESSABLE_CONTENT);
		assertThat(resultado).bodyJson().extractingPath("$.detail").isEqualTo("A categoria informada não existe");
	}

	@Test
	void recusaCategoriaInativa() {
		UUID inativa = dados.categoria("Descontinuados", false);

		MvcTestResult resultado = criar(corpo("CAD-10", inativa));

		assertThat(resultado).hasStatus(HttpStatus.UNPROCESSABLE_CONTENT);
		assertThat(resultado).bodyJson().extractingPath("$.detail").isEqualTo("A categoria informada está inativa");
	}

	@Test
	void recusaPrecoComMaisDeDuasCasas() {
		MvcTestResult resultado = criar("""
				{ "sku": "CAD", "nome": "Caderno", "precoVenda": 1.999, "identificadorCategoria": "%s" }
				""".formatted(papelaria));

		assertThat(resultado).hasStatus(HttpStatus.BAD_REQUEST);
	}

	@Test
	void recusaCamposObrigatoriosAusentes() {
		assertThat(criar("{}")).hasStatus(HttpStatus.BAD_REQUEST);
	}

	@Test
	void buscaPorIdentificador() {
		UUID produto = dados.produto("CAD-10", "Caderno", papelaria);

		MvcTestResult resultado = mvc.get().uri("/api/produtos/{id}", produto).exchange();

		assertThat(resultado).hasStatusOk();
		assertThat(resultado).bodyJson().extractingPath("$.sku").isEqualTo("CAD-10");
	}

	@Test
	void respondeNaoEncontradoParaProdutoInexistente() {
		MvcTestResult resultado = mvc.get().uri("/api/produtos/{id}", UUID.randomUUID()).exchange();

		assertThat(resultado).hasStatus(HttpStatus.NOT_FOUND);
	}

	@Test
	void listaFiltrandoPorCategoriaEOrdenandoPorNome() {
		UUID bebidas = dados.categoria("Bebidas", true);
		dados.produto("LAP", "Lápis", papelaria);
		dados.produto("CAD", "Caderno", papelaria);
		dados.produto("AGUA", "Água", bebidas);

		MvcTestResult resultado = mvc.get().uri("/api/produtos?identificadorCategoria={id}", papelaria).exchange();

		assertThat(resultado).hasStatusOk();
		assertThat(resultado).bodyJson().extractingPath("$.totalElementos").isEqualTo(2);
		assertThat(resultado).bodyJson().extractingPath("$.conteudo[0].nome").isEqualTo("Caderno");
		assertThat(resultado).bodyJson().extractingPath("$.conteudo[1].nome").isEqualTo("Lápis");
	}

	@Test
	void buscaPeloSkuSemDiferenciarMaiusculas() {
		dados.produto("CAD-10", "Caderno", papelaria);
		dados.produto("CAD-100", "Caderno grande", papelaria);

		MvcTestResult resultado = mvc.get().uri("/api/produtos?sku={sku}", " cad-10 ").exchange();

		assertThat(resultado).hasStatusOk();
		assertThat(resultado).bodyJson().extractingPath("$.totalElementos").isEqualTo(1);
		assertThat(resultado).bodyJson().extractingPath("$.conteudo[0].sku").isEqualTo("CAD-10");
	}

	@Test
	void skuInexistenteDevolvePaginaVazia() {
		MvcTestResult resultado = mvc.get().uri("/api/produtos?sku=NAO-EXISTE").exchange();

		assertThat(resultado).hasStatusOk();
		assertThat(resultado).bodyJson().extractingPath("$.totalElementos").isEqualTo(0);
	}

	private MvcTestResult criar(String corpo) {
		return mvc.post().uri("/api/produtos")
				.contentType(MediaType.APPLICATION_JSON)
				.content(corpo)
				.exchange();
	}

	private static String corpo(String sku, UUID categoria) {
		return """
				{ "sku": "%s", "nome": "Caderno", "precoVenda": 10, "identificadorCategoria": "%s" }
				""".formatted(sku, categoria);
	}

}
