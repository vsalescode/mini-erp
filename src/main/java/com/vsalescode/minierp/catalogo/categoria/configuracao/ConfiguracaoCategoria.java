package com.vsalescode.minierp.catalogo.categoria.configuracao;

import java.time.Clock;
import java.time.temporal.ChronoUnit;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import com.vsalescode.minierp.catalogo.categoria.aplicacao.porta.entrada.CriarCategoriaCasoDeUso;
import com.vsalescode.minierp.catalogo.categoria.aplicacao.porta.entrada.ListarCategoriasCasoDeUso;
import com.vsalescode.minierp.catalogo.categoria.aplicacao.porta.saida.ControleIdempotenciaCriacaoCategoria;
import com.vsalescode.minierp.catalogo.categoria.aplicacao.porta.saida.Relogio;
import com.vsalescode.minierp.catalogo.categoria.aplicacao.porta.saida.RepositorioCategorias;
import com.vsalescode.minierp.catalogo.categoria.aplicacao.servico.ServicoCriarCategoria;
import com.vsalescode.minierp.catalogo.categoria.aplicacao.servico.ServicoListarCategorias;

/**
 * Liga os casos de uso de categoria ao Spring. Os serviços continuam sem anotações do framework;
 * a transação é aplicada aqui, na fronteira do caso de uso, como define o ADR 001.
 */
@Configuration(proxyBeanMethods = false)
class ConfiguracaoCategoria {

	@Bean
	Relogio relogioCategorias() {
		Clock relogio = Clock.systemUTC();
		// O PostgreSQL guarda microssegundos; truncar evita diferença entre o valor salvo e o devolvido.
		return () -> relogio.instant().truncatedTo(ChronoUnit.MICROS);
	}

	@Bean
	CriarCategoriaCasoDeUso criarCategoriaCasoDeUso(
			RepositorioCategorias repositorio,
			Relogio relogioCategorias,
			ControleIdempotenciaCriacaoCategoria controleIdempotencia,
			PlatformTransactionManager gerenciadorTransacoes) {
		ServicoCriarCategoria servico = new ServicoCriarCategoria(repositorio, relogioCategorias, controleIdempotencia);
		TransactionTemplate transacao = new TransactionTemplate(gerenciadorTransacoes);
		return comando -> transacao.execute(estado -> servico.executar(comando));
	}

	@Bean
	ListarCategoriasCasoDeUso listarCategoriasCasoDeUso(
			RepositorioCategorias repositorio,
			PlatformTransactionManager gerenciadorTransacoes) {
		ServicoListarCategorias servico = new ServicoListarCategorias(repositorio);
		TransactionTemplate transacao = new TransactionTemplate(gerenciadorTransacoes);
		transacao.setReadOnly(true);
		return consulta -> transacao.execute(estado -> servico.executar(consulta));
	}

}
