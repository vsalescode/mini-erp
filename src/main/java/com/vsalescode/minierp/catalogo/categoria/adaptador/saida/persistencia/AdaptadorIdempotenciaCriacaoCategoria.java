package com.vsalescode.minierp.catalogo.categoria.adaptador.saida.persistencia;

import java.util.UUID;
import java.util.function.Supplier;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

import com.vsalescode.minierp.catalogo.categoria.aplicacao.ExcecaoChaveIdempotenciaReutilizada;
import com.vsalescode.minierp.catalogo.categoria.aplicacao.porta.saida.ControleIdempotenciaCriacaoCategoria;
import com.vsalescode.minierp.catalogo.categoria.dominio.IdentificadorCategoria;

import lombok.RequiredArgsConstructor;

/**
 * Garante que a mesma chave de idempotência crie no máximo uma categoria.
 *
 * <p>Deve rodar dentro de uma transação. O {@code insert ... on conflict do nothing} reserva a
 * chave: se outra transação já inseriu a mesma chave, o PostgreSQL espera ela terminar e então
 * não insere nada. Assim, só quem conseguiu reservar a chave executa a operação, mesmo com
 * requisições simultâneas.
 */
@Component
@RequiredArgsConstructor
class AdaptadorIdempotenciaCriacaoCategoria implements ControleIdempotenciaCriacaoCategoria {

	private final JdbcClient jdbc;

	@Override
	public IdentificadorCategoria executar(
			String chave,
			String assinaturaSolicitacao,
			Supplier<IdentificadorCategoria> operacao) {
		int chavesReservadas = jdbc.sql("""
				insert into idempotencia_criacao_categoria (chave, assinatura_solicitacao)
				values (:chave, :assinatura)
				on conflict (chave) do nothing
				""")
				.param("chave", chave)
				.param("assinatura", assinaturaSolicitacao)
				.update();

		if (chavesReservadas == 1) {
			IdentificadorCategoria identificador = operacao.get();
			jdbc.sql("""
					update idempotencia_criacao_categoria
					set identificador_categoria = :identificador
					where chave = :chave
					""")
					.param("identificador", identificador.valor())
					.param("chave", chave)
					.update();
			return identificador;
		}

		RegistroIdempotencia existente = jdbc.sql("""
				select assinatura_solicitacao, identificador_categoria
				from idempotencia_criacao_categoria
				where chave = :chave
				""")
				.param("chave", chave)
				.query((linha, numero) -> new RegistroIdempotencia(
						linha.getString("assinatura_solicitacao"),
						linha.getObject("identificador_categoria", UUID.class)))
				.single();

		if (!existente.assinaturaSolicitacao().equals(assinaturaSolicitacao)) {
			throw new ExcecaoChaveIdempotenciaReutilizada("A chave de idempotência já foi usada com outro conteúdo");
		}

		return new IdentificadorCategoria(existente.identificadorCategoria());
	}

	private record RegistroIdempotencia(String assinaturaSolicitacao, UUID identificadorCategoria) {
	}

}
