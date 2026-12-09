package com.vsalescode.minierp.compartilhado.configuracao;

import java.time.Clock;
import java.time.temporal.ChronoUnit;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.vsalescode.minierp.compartilhado.aplicacao.Relogio;

/**
 * Beans usados por mais de um módulo.
 */
@Configuration(proxyBeanMethods = false)
class ConfiguracaoCompartilhada {

	@Bean
	Relogio relogio() {
		Clock relogio = Clock.systemUTC();
		// O PostgreSQL guarda microssegundos; truncar evita diferença entre o valor salvo e o devolvido.
		return () -> relogio.instant().truncatedTo(ChronoUnit.MICROS);
	}

}
