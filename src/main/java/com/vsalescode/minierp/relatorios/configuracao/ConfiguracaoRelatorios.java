package com.vsalescode.minierp.relatorios.configuracao;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;

import com.vsalescode.minierp.relatorios.aplicacao.porta.entrada.GerarRelatorioProdutosMaisVendidosCasoDeUso;
import com.vsalescode.minierp.relatorios.aplicacao.porta.saida.ConsultasDeVendas;
import com.vsalescode.minierp.relatorios.aplicacao.servico.ServicoRelatorioProdutosMaisVendidos;

@Configuration(proxyBeanMethods = false)
class ConfiguracaoRelatorios {

	@Bean
	GerarRelatorioProdutosMaisVendidosCasoDeUso gerarRelatorioProdutosMaisVendidosCasoDeUso(
			ConsultasDeVendas consultas,
			PlatformTransactionManager gerenciadorTransacoes) {
		ServicoRelatorioProdutosMaisVendidos servico = new ServicoRelatorioProdutosMaisVendidos(consultas);
		TransactionTemplate transacao = new TransactionTemplate(gerenciadorTransacoes);
		transacao.setReadOnly(true);
		// As duas consultas (totais e ranking) enxergam o mesmo retrato do banco, mesmo com vendas chegando.
		transacao.setIsolationLevel(TransactionDefinition.ISOLATION_REPEATABLE_READ);
		return consulta -> transacao.execute(estado -> servico.executar(consulta));
	}

}
