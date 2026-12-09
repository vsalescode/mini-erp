package com.vsalescode.minierp.vendas.configuracao;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import com.vsalescode.minierp.compartilhado.aplicacao.Relogio;
import com.vsalescode.minierp.vendas.aplicacao.porta.entrada.BuscarVendaCasoDeUso;
import com.vsalescode.minierp.vendas.aplicacao.porta.entrada.ListarVendasCasoDeUso;
import com.vsalescode.minierp.vendas.aplicacao.porta.entrada.RegistrarVendaCasoDeUso;
import com.vsalescode.minierp.vendas.aplicacao.porta.saida.CatalogoDaVenda;
import com.vsalescode.minierp.vendas.aplicacao.porta.saida.EstoqueDaVenda;
import com.vsalescode.minierp.vendas.aplicacao.porta.saida.RepositorioVendas;
import com.vsalescode.minierp.vendas.aplicacao.servico.ServicoBuscarVenda;
import com.vsalescode.minierp.vendas.aplicacao.servico.ServicoListarVendas;
import com.vsalescode.minierp.vendas.aplicacao.servico.ServicoRegistrarVenda;

/**
 * Liga os casos de uso de vendas ao Spring. A baixa de estoque participa da mesma transação da
 * venda: o caso de uso do estoque entra na transação que já está aberta.
 */
@Configuration(proxyBeanMethods = false)
class ConfiguracaoVendas {

	@Bean
	RegistrarVendaCasoDeUso registrarVendaCasoDeUso(
			RepositorioVendas repositorio,
			CatalogoDaVenda catalogo,
			EstoqueDaVenda estoque,
			Relogio relogio,
			PlatformTransactionManager gerenciadorTransacoes) {
		ServicoRegistrarVenda servico = new ServicoRegistrarVenda(repositorio, catalogo, estoque, relogio);
		TransactionTemplate transacao = new TransactionTemplate(gerenciadorTransacoes);
		return comando -> transacao.execute(estado -> servico.executar(comando));
	}

	@Bean
	BuscarVendaCasoDeUso buscarVendaCasoDeUso(
			RepositorioVendas repositorio,
			PlatformTransactionManager gerenciadorTransacoes) {
		ServicoBuscarVenda servico = new ServicoBuscarVenda(repositorio);
		TransactionTemplate transacao = new TransactionTemplate(gerenciadorTransacoes);
		transacao.setReadOnly(true);
		return identificador -> transacao.execute(estado -> servico.executar(identificador));
	}

	@Bean
	ListarVendasCasoDeUso listarVendasCasoDeUso(
			RepositorioVendas repositorio,
			PlatformTransactionManager gerenciadorTransacoes) {
		ServicoListarVendas servico = new ServicoListarVendas(repositorio);
		TransactionTemplate transacao = new TransactionTemplate(gerenciadorTransacoes);
		transacao.setReadOnly(true);
		return (pagina, tamanho) -> transacao.execute(estado -> servico.executar(pagina, tamanho));
	}

}
