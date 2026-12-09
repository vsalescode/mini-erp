package com.vsalescode.minierp.catalogo.categoria.adaptador.saida.persistencia;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;

import com.vsalescode.minierp.catalogo.categoria.aplicacao.CampoOrdenacaoCategoria;
import com.vsalescode.minierp.catalogo.categoria.aplicacao.DirecaoOrdenacao;
import com.vsalescode.minierp.catalogo.categoria.aplicacao.ExcecaoChaveIdempotenciaReutilizada;
import com.vsalescode.minierp.catalogo.categoria.aplicacao.ExcecaoNomeCategoriaDuplicado;
import com.vsalescode.minierp.catalogo.categoria.aplicacao.porta.entrada.ComandoCriarCategoria;
import com.vsalescode.minierp.catalogo.categoria.aplicacao.porta.entrada.ConsultaCategorias;
import com.vsalescode.minierp.catalogo.categoria.aplicacao.porta.entrada.CriarCategoriaCasoDeUso;
import com.vsalescode.minierp.catalogo.categoria.aplicacao.porta.entrada.DadosCategoria;
import com.vsalescode.minierp.catalogo.categoria.aplicacao.porta.entrada.ListarCategoriasCasoDeUso;
import com.vsalescode.minierp.catalogo.categoria.aplicacao.porta.entrada.PaginaCategorias;
import com.vsalescode.minierp.suporte.TesteIntegracao;

class PersistenciaCategoriasTestes extends TesteIntegracao {

	@Autowired
	private CriarCategoriaCasoDeUso criarCategoria;

	@Autowired
	private ListarCategoriasCasoDeUso listarCategorias;

	@Autowired
	private JdbcClient jdbc;

	@BeforeEach
	void limparBanco() {
		jdbc.sql("truncate table idempotencia_criacao_categoria, categoria cascade").update();
	}

	@Test
	void salvaECarregaACategoriaNoPostgresql() {
		DadosCategoria criada = criarCategoria.executar(
				new ComandoCriarCategoria("chave-1", "Material escolar", "Cadernos"));

		PaginaCategorias pagina = listarCategorias.executar(consulta(null, null, CampoOrdenacaoCategoria.NOME));

		assertThat(pagina.conteudo()).containsExactly(criada);
		assertThat(pagina.totalElementos()).isEqualTo(1);
	}

	@Test
	void repeteARespostaSemCriarOutraCategoria() {
		ComandoCriarCategoria comando = new ComandoCriarCategoria("chave-repetida", "Eletrônicos", null);

		DadosCategoria primeira = criarCategoria.executar(comando);
		DadosCategoria segunda = criarCategoria.executar(comando);

		assertThat(segunda).isEqualTo(primeira);
		assertThat(quantidadeCategorias()).isEqualTo(1);
	}

	@Test
	void rejeitaChaveReutilizadaComOutroConteudo() {
		criarCategoria.executar(new ComandoCriarCategoria("mesma-chave", "Eletrônicos", null));

		assertThatThrownBy(() -> criarCategoria.executar(
				new ComandoCriarCategoria("mesma-chave", "Papelaria", null)))
				.isInstanceOf(ExcecaoChaveIdempotenciaReutilizada.class);
		assertThat(quantidadeCategorias()).isEqualTo(1);
	}

	@Test
	void rejeitaNomeRepetidoSemDiferenciarMaiusculasELiberaAChave() {
		criarCategoria.executar(new ComandoCriarCategoria("primeira", "Material escolar", null));

		assertThatThrownBy(() -> criarCategoria.executar(
				new ComandoCriarCategoria("segunda", "MATERIAL ESCOLAR", null)))
				.isInstanceOf(ExcecaoNomeCategoriaDuplicado.class)
				.hasMessage("Já existe uma categoria com o nome \"MATERIAL ESCOLAR\"");

		// A transação recusada não deixa a chave "segunda" reservada: ela pode ser usada de novo.
		DadosCategoria criada = criarCategoria.executar(new ComandoCriarCategoria("segunda", "Papelaria", null));
		assertThat(criada.nome()).isEqualTo("Papelaria");
		assertThat(quantidadeCategorias()).isEqualTo(2);
	}

	@Test
	void criaUmaUnicaCategoriaComRequisicoesSimultaneasDaMesmaChave() throws Exception {
		int requisicoes = 8;
		ComandoCriarCategoria comando = new ComandoCriarCategoria("chave-concorrente", "Bebidas", null);
		CountDownLatch largada = new CountDownLatch(1);
		List<Future<DadosCategoria>> respostas = new ArrayList<>();

		try (ExecutorService executor = Executors.newFixedThreadPool(requisicoes)) {
			Callable<DadosCategoria> tarefa = () -> {
				largada.await();
				return criarCategoria.executar(comando);
			};
			for (int i = 0; i < requisicoes; i++) {
				respostas.add(executor.submit(tarefa));
			}
			largada.countDown();

			DadosCategoria primeira = respostas.getFirst().get();
			for (Future<DadosCategoria> resposta : respostas) {
				assertThat(resposta.get()).isEqualTo(primeira);
			}
		}

		assertThat(quantidadeCategorias()).isEqualTo(1);
	}

	@Test
	void filtraPorNomeSemDiferenciarMaiusculasEPagina() {
		criarCategoria.executar(new ComandoCriarCategoria("c1", "Papelaria", null));
		criarCategoria.executar(new ComandoCriarCategoria("c2", "papel", null));
		criarCategoria.executar(new ComandoCriarCategoria("c3", "Bebidas", null));

		PaginaCategorias primeiraPagina = listarCategorias.executar(
				new ConsultaCategorias("PAPEL", null, 0, 1, CampoOrdenacaoCategoria.NOME, DirecaoOrdenacao.ASCENDENTE));
		PaginaCategorias segundaPagina = listarCategorias.executar(
				new ConsultaCategorias("PAPEL", null, 1, 1, CampoOrdenacaoCategoria.NOME, DirecaoOrdenacao.ASCENDENTE));

		assertThat(primeiraPagina.totalElementos()).isEqualTo(2);
		assertThat(primeiraPagina.totalPaginas()).isEqualTo(2);
		assertThat(primeiraPagina.conteudo()).extracting(DadosCategoria::nome).containsExactly("papel");
		assertThat(segundaPagina.conteudo()).extracting(DadosCategoria::nome).containsExactly("Papelaria");
	}

	@Test
	void trataCuringasDoFiltroComoTextoComum() {
		criarCategoria.executar(new ComandoCriarCategoria("c1", "Desconto 100%", null));
		criarCategoria.executar(new ComandoCriarCategoria("c2", "Desconto 1000", null));

		PaginaCategorias pagina = listarCategorias.executar(consulta("100%", null, CampoOrdenacaoCategoria.NOME));

		assertThat(pagina.conteudo()).extracting(DadosCategoria::nome).containsExactly("Desconto 100%");
	}

	private static ConsultaCategorias consulta(String nome, Boolean ativa, CampoOrdenacaoCategoria ordenarPor) {
		return new ConsultaCategorias(nome, ativa, 0, 20, ordenarPor, DirecaoOrdenacao.ASCENDENTE);
	}

	private long quantidadeCategorias() {
		return jdbc.sql("select count(*) from categoria").query(Long.class).single();
	}

}
