package com.vsalescode.minierp.relatorios.adaptador.saida.persistencia;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

import com.vsalescode.minierp.relatorios.aplicacao.porta.entrada.CriterioRanking;
import com.vsalescode.minierp.relatorios.aplicacao.porta.entrada.RelatorioProdutosMaisVendidos.Linha;
import com.vsalescode.minierp.relatorios.aplicacao.porta.saida.ConsultasDeVendas;

import lombok.RequiredArgsConstructor;

/**
 * Relatórios são só leitura e agregação, então leem as tabelas de vendas, produtos e estoque
 * direto, numa única consulta, em vez de montar o resultado em memória a partir dos casos de uso.
 */
@Component
@RequiredArgsConstructor
class AdaptadorConsultasDeVendas implements ConsultasDeVendas {

	private static final String RANKING = """
			with vendidos as (
			    select i.identificador_produto,
			           sum(i.quantidade) as quantidade_vendida,
			           sum(i.subtotal) as faturamento
			    from item_venda i
			    join venda v on v.identificador = i.identificador_venda
			    where v.registrada_em >= :inicio
			      and v.registrada_em < :fim
			    group by i.identificador_produto
			),
			ranqueados as (
			    select vendidos.*,
			           rank() over (order by %s desc) as posicao,
			           coalesce(round(100 * faturamento / nullif(sum(faturamento) over (), 0), 2), 0) as participacao
			    from vendidos
			)
			select r.posicao,
			       p.identificador,
			       p.sku,
			       p.nome,
			       r.quantidade_vendida,
			       r.faturamento,
			       r.participacao,
			       coalesce(s.quantidade, 0) as saldo_atual
			from ranqueados r
			join produto p on p.identificador = r.identificador_produto
			left join saldo_estoque s on s.identificador_produto = r.identificador_produto
			order by r.posicao, p.nome, p.identificador
			limit :limite
			""";

	private final JdbcClient jdbc;

	@Override
	public List<Linha> produtosMaisVendidos(Instant inicio, Instant fimExclusivo, CriterioRanking criterio,
			int limite) {
		// A coluna vem de um enum, nunca do texto da requisição, então não há risco de SQL injection.
		String colunaDeOrdenacao = switch (criterio) {
			case FATURAMENTO -> "faturamento";
			case QUANTIDADE -> "quantidade_vendida";
		};

		return jdbc.sql(RANKING.formatted(colunaDeOrdenacao))
				.param("inicio", Timestamp.from(inicio))
				.param("fim", Timestamp.from(fimExclusivo))
				.param("limite", limite)
				.query((linha, numero) -> new Linha(
						linha.getInt("posicao"),
						linha.getObject("identificador", UUID.class),
						linha.getString("sku"),
						linha.getString("nome"),
						linha.getLong("quantidade_vendida"),
						linha.getBigDecimal("faturamento"),
						linha.getBigDecimal("participacao"),
						linha.getInt("saldo_atual")))
				.list();
	}

	@Override
	public Totais totais(Instant inicio, Instant fimExclusivo) {
		return jdbc.sql("""
				select count(*) as vendas, coalesce(sum(total), 0) as faturamento
				from venda
				where registrada_em >= :inicio
				  and registrada_em < :fim
				""")
				.param("inicio", Timestamp.from(inicio))
				.param("fim", Timestamp.from(fimExclusivo))
				.query((linha, numero) -> new Totais(linha.getLong("vendas"), linha.getBigDecimal("faturamento")))
				.single();
	}

}
