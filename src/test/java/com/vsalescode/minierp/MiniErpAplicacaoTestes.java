package com.vsalescode.minierp;

import static org.assertj.core.api.Assertions.assertThat;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.time.ZoneId;
import java.time.ZoneOffset;

import javax.sql.DataSource;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.vsalescode.minierp.suporte.TesteIntegracao;

class MiniErpAplicacaoTestes extends TesteIntegracao {

	@Autowired
	private DataSource fonteDeDados;

	@Test
	void iniciaComPostgresqlGerenciadoPeloFlywayEmUtc() throws Exception {
		assertThat(ZoneId.systemDefault().normalized()).isEqualTo(ZoneOffset.UTC);

		try (Connection conexao = fonteDeDados.getConnection();
				Statement comando = conexao.createStatement()) {
			ResultSet historicoFlyway = comando.executeQuery("""
					select count(*)
					from information_schema.tables
					where table_schema = 'mini_erp'
					  and table_name = 'flyway_schema_history'
					""");
			assertThat(historicoFlyway.next()).isTrue();
			assertThat(historicoFlyway.getInt(1)).isEqualTo(1);

			ResultSet fusoHorario = comando.executeQuery("show timezone");
			assertThat(fusoHorario.next()).isTrue();
			assertThat(fusoHorario.getString(1)).isEqualTo("UTC");
		}
	}

}
