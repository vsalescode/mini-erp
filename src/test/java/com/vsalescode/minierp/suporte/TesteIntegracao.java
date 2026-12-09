package com.vsalescode.minierp.suporte;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

/**
 * Base dos testes de integração. Todas as classes filhas usam a mesma configuração, então o
 * Spring reaproveita o contexto e o mesmo contêiner PostgreSQL durante a suíte.
 */
@SpringBootTest(useMainMethod = SpringBootTest.UseMainMethod.ALWAYS)
@ActiveProfiles("test")
@Import(ConfiguracaoTestcontainers.class)
public abstract class TesteIntegracao {
}
