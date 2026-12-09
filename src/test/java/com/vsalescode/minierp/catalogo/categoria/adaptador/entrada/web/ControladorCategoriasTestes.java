package com.vsalescode.minierp.catalogo.categoria.adaptador.entrada.web;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;
import org.springframework.web.context.WebApplicationContext;

import com.vsalescode.minierp.suporte.TesteIntegracao;

class ControladorCategoriasTestes extends TesteIntegracao {

	@Autowired
	private WebApplicationContext contexto;

	@Autowired
	private JdbcClient jdbc;

	private MockMvcTester mvc;

	@BeforeEach
	void preparar() {
		mvc = MockMvcTester.from(contexto);
		jdbc.sql("truncate table idempotencia_criacao_categoria, categoria cascade").update();
	}

	@Test
	void criaUmaCategoria() {
		MvcTestResult resultado = criar("chave-1", """
				{ "nome": "  Material   escolar ", "descricao": "Cadernos" }
				""");

		assertThat(resultado).hasStatus(HttpStatus.CREATED);
		assertThat(resultado).bodyJson().extractingPath("$.nome").isEqualTo("Material escolar");
		assertThat(resultado).bodyJson().extractingPath("$.descricao").isEqualTo("Cadernos");
		assertThat(resultado).bodyJson().extractingPath("$.ativa").isEqualTo(true);
		assertThat(resultado).bodyJson().extractingPath("$.identificador").isNotNull();
	}

	@Test
	void devolveAMesmaCategoriaAoRepetirARequisicao() throws Exception {
		String corpo = """
				{ "nome": "Bebidas" }
				""";

		String primeira = criar("chave-repetida", corpo).getResponse().getContentAsString();
		MvcTestResult segunda = criar("chave-repetida", corpo);

		assertThat(segunda).hasStatus(HttpStatus.CREATED);
		assertThat(segunda).bodyText().isEqualTo(primeira);
	}

	@Test
	void respondeConflitoDeConteudoAoReutilizarAChave() {
		criar("mesma-chave", """
				{ "nome": "Bebidas" }
				""");

		MvcTestResult resultado = criar("mesma-chave", """
				{ "nome": "Papelaria" }
				""");

		assertThat(resultado).hasStatus(HttpStatus.UNPROCESSABLE_CONTENT);
		assertThat(resultado).bodyJson().extractingPath("$.detail")
				.isEqualTo("A chave de idempotência já foi usada com outro conteúdo");
	}

	@Test
	void respondeConflitoAoRepetirONomeComOutraChave() {
		criar("chave-a", """
				{ "nome": "Bebidas" }
				""");

		MvcTestResult resultado = criar("chave-b", """
				{ "nome": "bebidas" }
				""");

		assertThat(resultado).hasStatus(HttpStatus.CONFLICT);
		assertThat(resultado).bodyJson().extractingPath("$.detail")
				.isEqualTo("Já existe uma categoria com o nome \"bebidas\"");
	}

	@Test
	void exigeOCabecalhoDeIdempotencia() {
		MvcTestResult resultado = mvc.post().uri("/api/categorias")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{ "nome": "Bebidas" }
						""")
				.exchange();

		assertThat(resultado).hasStatus(HttpStatus.BAD_REQUEST);
	}

	@Test
	void explicaQuandoOCorpoNaoEUmJsonValido() {
		MvcTestResult resultado = criar("chave-3", "{ \"nome\": \"Bebidas\", }");

		assertThat(resultado).hasStatus(HttpStatus.BAD_REQUEST);
		assertThat(resultado).bodyJson().extractingPath("$.detail")
				.isEqualTo("O corpo da requisição está vazio ou não é um JSON válido");
	}

	@Test
	void rejeitaNomeEmBranco() {
		MvcTestResult resultado = criar("chave-2", """
				{ "nome": "   " }
				""");

		assertThat(resultado).hasStatus(HttpStatus.BAD_REQUEST);
	}

	@Test
	void listaComFiltroOrdenacaoEPaginacao() {
		criar("c1", """
				{ "nome": "Papelaria" }
				""");
		criar("c2", """
				{ "nome": "Papel" }
				""");
		criar("c3", """
				{ "nome": "Bebidas" }
				""");

		MvcTestResult resultado = mvc.get().uri("/api/categorias")
				.param("nome", "papel")
				.param("ordenarPor", "NOME")
				.param("direcao", "DESCENDENTE")
				.param("tamanho", "1")
				.exchange();

		assertThat(resultado).hasStatus(HttpStatus.OK);
		assertThat(resultado).bodyJson().extractingPath("$.conteudo[0].nome").isEqualTo("Papelaria");
		assertThat(resultado).bodyJson().extractingPath("$.totalElementos").isEqualTo(2);
		assertThat(resultado).bodyJson().extractingPath("$.totalPaginas").isEqualTo(2);
	}

	@Test
	void rejeitaTamanhoDePaginaForaDoLimite() {
		MvcTestResult resultado = mvc.get().uri("/api/categorias").param("tamanho", "101").exchange();

		assertThat(resultado).hasStatus(HttpStatus.BAD_REQUEST);
		assertThat(resultado).bodyJson().extractingPath("$.detail")
				.isEqualTo("O tamanho da página deve estar entre 1 e 100");
	}

	private MvcTestResult criar(String chave, String corpo) {
		return mvc.post().uri("/api/categorias")
				.header("Idempotency-Key", chave)
				.contentType(MediaType.APPLICATION_JSON)
				.content(corpo)
				.exchange();
	}

}
