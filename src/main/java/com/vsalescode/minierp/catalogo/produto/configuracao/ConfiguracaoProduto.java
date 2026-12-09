package com.vsalescode.minierp.catalogo.produto.configuracao;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import com.vsalescode.minierp.catalogo.produto.aplicacao.porta.entrada.BuscarProdutoCasoDeUso;
import com.vsalescode.minierp.catalogo.produto.aplicacao.porta.entrada.CriarProdutoCasoDeUso;
import com.vsalescode.minierp.catalogo.produto.aplicacao.porta.entrada.ListarProdutosCasoDeUso;
import com.vsalescode.minierp.catalogo.produto.aplicacao.porta.saida.CategoriasDoProduto;
import com.vsalescode.minierp.catalogo.produto.aplicacao.porta.saida.RepositorioProdutos;
import com.vsalescode.minierp.catalogo.produto.aplicacao.servico.ServicoBuscarProduto;
import com.vsalescode.minierp.catalogo.produto.aplicacao.servico.ServicoCriarProduto;
import com.vsalescode.minierp.catalogo.produto.aplicacao.servico.ServicoListarProdutos;
import com.vsalescode.minierp.compartilhado.aplicacao.Relogio;

/**
 * Liga os casos de uso de produto ao Spring, com a transação na fronteira do caso de uso.
 */
@Configuration(proxyBeanMethods = false)
class ConfiguracaoProduto {

	@Bean
	CriarProdutoCasoDeUso criarProdutoCasoDeUso(
			RepositorioProdutos repositorio,
			CategoriasDoProduto categorias,
			Relogio relogio,
			PlatformTransactionManager gerenciadorTransacoes) {
		ServicoCriarProduto servico = new ServicoCriarProduto(repositorio, categorias, relogio);
		TransactionTemplate transacao = new TransactionTemplate(gerenciadorTransacoes);
		return comando -> transacao.execute(estado -> servico.executar(comando));
	}

	@Bean
	BuscarProdutoCasoDeUso buscarProdutoCasoDeUso(
			RepositorioProdutos repositorio,
			PlatformTransactionManager gerenciadorTransacoes) {
		ServicoBuscarProduto servico = new ServicoBuscarProduto(repositorio);
		TransactionTemplate transacao = new TransactionTemplate(gerenciadorTransacoes);
		transacao.setReadOnly(true);
		return identificador -> transacao.execute(estado -> servico.executar(identificador));
	}

	@Bean
	ListarProdutosCasoDeUso listarProdutosCasoDeUso(
			RepositorioProdutos repositorio,
			PlatformTransactionManager gerenciadorTransacoes) {
		ServicoListarProdutos servico = new ServicoListarProdutos(repositorio);
		TransactionTemplate transacao = new TransactionTemplate(gerenciadorTransacoes);
		transacao.setReadOnly(true);
		return consulta -> transacao.execute(estado -> servico.executar(consulta));
	}

}
