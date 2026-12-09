package com.vsalescode.minierp.catalogo.categoria.configuracao;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import com.vsalescode.minierp.catalogo.categoria.aplicacao.porta.entrada.BuscarCategoriaCasoDeUso;
import com.vsalescode.minierp.catalogo.categoria.aplicacao.porta.entrada.CriarCategoriaCasoDeUso;
import com.vsalescode.minierp.catalogo.categoria.aplicacao.porta.entrada.ListarCategoriasCasoDeUso;
import com.vsalescode.minierp.catalogo.categoria.aplicacao.porta.saida.ControleIdempotenciaCriacaoCategoria;
import com.vsalescode.minierp.catalogo.categoria.aplicacao.porta.saida.RepositorioCategorias;
import com.vsalescode.minierp.catalogo.categoria.aplicacao.servico.ServicoBuscarCategoria;
import com.vsalescode.minierp.catalogo.categoria.aplicacao.servico.ServicoCriarCategoria;
import com.vsalescode.minierp.catalogo.categoria.aplicacao.servico.ServicoListarCategorias;
import com.vsalescode.minierp.compartilhado.aplicacao.Relogio;

/**
 * Liga os casos de uso de categoria ao Spring. Os serviços continuam sem anotações do framework;
 * a transação é aplicada aqui, na fronteira do caso de uso, como define o ADR 001.
 */
@Configuration(proxyBeanMethods = false)
class ConfiguracaoCategoria {

	@Bean
	CriarCategoriaCasoDeUso criarCategoriaCasoDeUso(
			RepositorioCategorias repositorio,
			Relogio relogio,
			ControleIdempotenciaCriacaoCategoria controleIdempotencia,
			PlatformTransactionManager gerenciadorTransacoes) {
		ServicoCriarCategoria servico = new ServicoCriarCategoria(repositorio, relogio, controleIdempotencia);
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

	@Bean
	BuscarCategoriaCasoDeUso buscarCategoriaCasoDeUso(
			RepositorioCategorias repositorio,
			PlatformTransactionManager gerenciadorTransacoes) {
		ServicoBuscarCategoria servico = new ServicoBuscarCategoria(repositorio);
		TransactionTemplate transacao = new TransactionTemplate(gerenciadorTransacoes);
		transacao.setReadOnly(true);
		return identificador -> transacao.execute(estado -> servico.executar(identificador));
	}

}
