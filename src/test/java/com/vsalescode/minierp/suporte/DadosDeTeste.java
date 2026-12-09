package com.vsalescode.minierp.suporte;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.UUID;

import org.springframework.jdbc.core.simple.JdbcClient;

/**
 * Insere e apaga dados direto no banco, para cada teste preparar só o que precisa.
 */
public final class DadosDeTeste {

	private final JdbcClient jdbc;

	public DadosDeTeste(JdbcClient jdbc) {
		this.jdbc = jdbc;
	}

	public void limparBanco() {
		jdbc.sql("""
				truncate table item_venda, venda, movimentacao_estoque, saldo_estoque, produto,
				    idempotencia_criacao_categoria, categoria
				""").update();
	}

	public UUID categoria(String nome, boolean ativa) {
		UUID identificador = UUID.randomUUID();
		Timestamp agora = Timestamp.from(Instant.now());
		jdbc.sql("""
				insert into categoria (identificador, nome, ativa, criada_em, atualizada_em, versao)
				values (:identificador, :nome, :ativa, :agora, :agora, 0)
				""")
				.param("identificador", identificador)
				.param("nome", nome)
				.param("ativa", ativa)
				.param("agora", agora)
				.update();
		return identificador;
	}

	public UUID produto(String sku, String nome, UUID categoria) {
		return produto(sku, nome, categoria, new BigDecimal("10.00"));
	}

	public UUID produto(String sku, String nome, UUID categoria, BigDecimal preco) {
		UUID identificador = UUID.randomUUID();
		Timestamp agora = Timestamp.from(Instant.now());
		jdbc.sql("""
				insert into produto (identificador, sku, nome, preco_venda, identificador_categoria, ativo,
				    criado_em, atualizado_em, versao)
				values (:identificador, :sku, :nome, :preco, :categoria, true, :agora, :agora, 0)
				""")
				.param("identificador", identificador)
				.param("sku", sku)
				.param("nome", nome)
				.param("preco", preco)
				.param("categoria", categoria)
				.param("agora", agora)
				.update();
		return identificador;
	}

	public void saldo(UUID produto, int quantidade) {
		jdbc.sql("""
				insert into saldo_estoque (identificador_produto, quantidade, atualizado_em)
				values (:produto, :quantidade, now())
				on conflict (identificador_produto) do update set quantidade = excluded.quantidade
				""")
				.param("produto", produto)
				.param("quantidade", quantidade)
				.update();
	}

	public int saldoDe(UUID produto) {
		return jdbc.sql("select coalesce(max(quantidade), 0) from saldo_estoque where identificador_produto = :produto")
				.param("produto", produto)
				.query(Integer.class)
				.single();
	}

	/** Grava uma venda direto no banco, sem baixar estoque. Cada item é {produto, quantidade, preço}. */
	public UUID venda(Instant registradaEm, Object[]... itens) {
		UUID identificador = UUID.randomUUID();
		BigDecimal total = BigDecimal.ZERO;
		for (Object[] item : itens) {
			total = total.add(((BigDecimal) item[2]).multiply(BigDecimal.valueOf((Integer) item[1])));
		}
		jdbc.sql("""
				insert into venda (identificador, chave_idempotencia, assinatura_solicitacao, total, registrada_em)
				values (:identificador, :chave, repeat('0', 64), :total, :registradaEm)
				""")
				.param("identificador", identificador)
				.param("chave", identificador.toString())
				.param("total", total)
				.param("registradaEm", Timestamp.from(registradaEm))
				.update();
		for (Object[] item : itens) {
			BigDecimal preco = (BigDecimal) item[2];
			int quantidade = (Integer) item[1];
			jdbc.sql("""
					insert into item_venda (identificador_venda, identificador_produto, quantidade, preco_unitario, subtotal)
					values (:venda, :produto, :quantidade, :preco, :subtotal)
					""")
					.param("venda", identificador)
					.param("produto", item[0])
					.param("quantidade", quantidade)
					.param("preco", preco)
					.param("subtotal", preco.multiply(BigDecimal.valueOf(quantidade)))
					.update();
		}
		return identificador;
	}

	public long contar(String tabela) {
		return jdbc.sql("select count(*) from " + tabela).query(Long.class).single();
	}

}
