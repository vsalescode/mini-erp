package com.vsalescode.minierp.estoque.adaptador.saida.persistencia;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.UUID;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

import com.vsalescode.minierp.estoque.aplicacao.porta.entrada.DadosMovimentacao;
import com.vsalescode.minierp.estoque.aplicacao.porta.entrada.DadosSaldo;
import com.vsalescode.minierp.estoque.aplicacao.porta.saida.RepositorioEstoque;
import com.vsalescode.minierp.estoque.dominio.TipoMovimentacao;

import lombok.RequiredArgsConstructor;

/**
 * Estoque em SQL direto: as regras de concorrência ficam em instruções atômicas do PostgreSQL, sem
 * ler o saldo para a memória e gravar depois.
 */
@Component
@RequiredArgsConstructor
class AdaptadorPersistenciaEstoque implements RepositorioEstoque {

	private final JdbcClient jdbc;

	@Override
	public boolean reservarMovimentacao(UUID identificador, String chaveIdempotencia, UUID identificadorProduto,
			TipoMovimentacao tipo, int quantidade, String observacao, Instant registradaEm) {
		int linhas = jdbc.sql("""
				insert into movimentacao_estoque
				    (identificador, chave_idempotencia, identificador_produto, tipo, quantidade, observacao, registrada_em)
				values (:identificador, :chave, :produto, :tipo, :quantidade, :observacao, :registradaEm)
				on conflict (chave_idempotencia) do nothing
				""")
				.param("identificador", identificador)
				.param("chave", chaveIdempotencia)
				.param("produto", identificadorProduto)
				.param("tipo", tipo.name())
				.param("quantidade", quantidade)
				.param("observacao", observacao)
				.param("registradaEm", Timestamp.from(registradaEm))
				.update();
		return linhas == 1;
	}

	@Override
	public Optional<DadosMovimentacao> buscarMovimentacaoPorChave(String chaveIdempotencia) {
		return jdbc.sql("""
				select identificador, identificador_produto, tipo, quantidade, observacao, saldo_apos, registrada_em
				from movimentacao_estoque
				where chave_idempotencia = :chave
				""")
				.param("chave", chaveIdempotencia)
				.query(AdaptadorPersistenciaEstoque::paraMovimentacao)
				.optional();
	}

	@Override
	public int adicionar(UUID identificadorProduto, int quantidade, Instant atualizadoEm) {
		return jdbc.sql("""
				insert into saldo_estoque (identificador_produto, quantidade, atualizado_em)
				values (:produto, :quantidade, :atualizadoEm)
				on conflict (identificador_produto) do update
				set quantidade = saldo_estoque.quantidade + excluded.quantidade,
				    atualizado_em = excluded.atualizado_em
				returning quantidade
				""")
				.param("produto", identificadorProduto)
				.param("quantidade", quantidade)
				.param("atualizadoEm", Timestamp.from(atualizadoEm))
				.query(Integer.class)
				.single();
	}

	@Override
	public OptionalInt retirar(UUID identificadorProduto, int quantidade, Instant atualizadoEm) {
		// O PostgreSQL trava a linha e reavalia "quantidade >= :quantidade" depois de esperar outra
		// transação que mexia no mesmo saldo. Por isso duas saídas simultâneas nunca deixam o saldo negativo.
		return jdbc.sql("""
				update saldo_estoque
				set quantidade = quantidade - :quantidade,
				    atualizado_em = :atualizadoEm
				where identificador_produto = :produto
				  and quantidade >= :quantidade
				returning quantidade
				""")
				.param("produto", identificadorProduto)
				.param("quantidade", quantidade)
				.param("atualizadoEm", Timestamp.from(atualizadoEm))
				.query(Integer.class)
				.optional()
				.map(OptionalInt::of)
				.orElseGet(OptionalInt::empty);
	}

	@Override
	public void registrarSaldoApos(UUID identificadorMovimentacao, int saldoApos) {
		jdbc.sql("update movimentacao_estoque set saldo_apos = :saldo where identificador = :identificador")
				.param("saldo", saldoApos)
				.param("identificador", identificadorMovimentacao)
				.update();
	}

	@Override
	public Optional<DadosSaldo> buscarSaldo(UUID identificadorProduto) {
		return jdbc.sql("""
				select identificador_produto, quantidade, atualizado_em
				from saldo_estoque
				where identificador_produto = :produto
				""")
				.param("produto", identificadorProduto)
				.query((linha, numero) -> new DadosSaldo(
						linha.getObject("identificador_produto", UUID.class),
						linha.getInt("quantidade"),
						linha.getTimestamp("atualizado_em").toInstant()))
				.optional();
	}

	private static DadosMovimentacao paraMovimentacao(ResultSet linha, int numero) throws SQLException {
		return new DadosMovimentacao(
				linha.getObject("identificador", UUID.class),
				linha.getObject("identificador_produto", UUID.class),
				TipoMovimentacao.valueOf(linha.getString("tipo")),
				linha.getInt("quantidade"),
				linha.getString("observacao"),
				linha.getInt("saldo_apos"),
				linha.getTimestamp("registrada_em").toInstant());
	}

}
