package com.vsalescode.minierp.compartilhado.configuracao;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;

@Configuration(proxyBeanMethods = false)
class ConfiguracaoDocumentacaoApi {

	@Bean
	OpenAPI documentacaoApi() {
		return new OpenAPI().info(new Info()
				.title("Mini ERP")
				.version("1.0")
				.description("""
						API de catálogo, estoque, vendas e relatórios.

						Os POSTs de categoria, movimentação de estoque e venda exigem o cabeçalho \
						`Idempotency-Key`: repetir a mesma chave devolve o resultado original sem gravar de novo. \
						Erros seguem o formato Problem Details (RFC 9457).""")
				.license(new License().name("MIT")));
	}

}
