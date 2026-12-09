package com.vsalescode.minierp.estoque.configuracao;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import com.vsalescode.minierp.compartilhado.aplicacao.Relogio;
import com.vsalescode.minierp.estoque.aplicacao.porta.entrada.ConsultarSaldoCasoDeUso;
import com.vsalescode.minierp.estoque.aplicacao.porta.entrada.RegistrarMovimentacaoCasoDeUso;
import com.vsalescode.minierp.estoque.aplicacao.porta.saida.ProdutosDoEstoque;
import com.vsalescode.minierp.estoque.aplicacao.porta.saida.RepositorioEstoque;
import com.vsalescode.minierp.estoque.aplicacao.servico.ServicoConsultarSaldo;
import com.vsalescode.minierp.estoque.aplicacao.servico.ServicoRegistrarMovimentacao;

/**
 * Liga os casos de uso de estoque ao Spring, com a transação na fronteira do caso de uso.
 */
@Configuration(proxyBeanMethods = false)
class ConfiguracaoEstoque {

	@Bean
	RegistrarMovimentacaoCasoDeUso registrarMovimentacaoCasoDeUso(
			RepositorioEstoque repositorio,
			ProdutosDoEstoque produtos,
			Relogio relogio,
			PlatformTransactionManager gerenciadorTransacoes) {
		ServicoRegistrarMovimentacao servico = new ServicoRegistrarMovimentacao(repositorio, produtos, relogio);
		TransactionTemplate transacao = new TransactionTemplate(gerenciadorTransacoes);
		return comando -> transacao.execute(estado -> servico.executar(comando));
	}

	@Bean
	ConsultarSaldoCasoDeUso consultarSaldoCasoDeUso(
			RepositorioEstoque repositorio,
			ProdutosDoEstoque produtos,
			PlatformTransactionManager gerenciadorTransacoes) {
		ServicoConsultarSaldo servico = new ServicoConsultarSaldo(repositorio, produtos);
		TransactionTemplate transacao = new TransactionTemplate(gerenciadorTransacoes);
		transacao.setReadOnly(true);
		return identificador -> transacao.execute(estado -> servico.executar(identificador));
	}

}
