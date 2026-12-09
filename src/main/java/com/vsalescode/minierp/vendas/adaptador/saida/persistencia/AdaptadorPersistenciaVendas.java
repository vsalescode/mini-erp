package com.vsalescode.minierp.vendas.adaptador.saida.persistencia;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

import com.vsalescode.minierp.vendas.aplicacao.porta.saida.RepositorioVendas;
import com.vsalescode.minierp.vendas.dominio.IdentificadorVenda;
import com.vsalescode.minierp.vendas.dominio.ItemVenda;
import com.vsalescode.minierp.vendas.dominio.Venda;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
class AdaptadorPersistenciaVendas implements RepositorioVendas {

	private final JdbcClient jdbc;

	@Override
	public boolean salvarSeChaveNova(Venda venda, String chaveIdempotencia, String assinaturaSolicitacao) {
		UUID identificador = venda.identificador().valor();
		int linhas = jdbc.sql("""
				insert into venda (identificador, chave_idempotencia, assinatura_solicitacao, total, registrada_em)
				values (:identificador, :chave, :assinatura, :total, :registradaEm)
				on conflict (chave_idempotencia) do nothing
				""")
				.param("identificador", identificador)
				.param("chave", chaveIdempotencia)
				.param("assinatura", assinaturaSolicitacao)
				.param("total", venda.total())
				.param("registradaEm", Timestamp.from(venda.registradaEm()))
				.update();
		if (linhas == 0) {
			return false;
		}

		for (ItemVenda item : venda.itens()) {
			jdbc.sql("""
					insert into item_venda (identificador_venda, identificador_produto, quantidade, preco_unitario, subtotal)
					values (:venda, :produto, :quantidade, :preco, :subtotal)
					""")
					.param("venda", identificador)
					.param("produto", item.identificadorProduto())
					.param("quantidade", item.quantidade())
					.param("preco", item.precoUnitario())
					.param("subtotal", item.subtotal())
					.update();
		}
		return true;
	}

	@Override
	public Optional<VendaRegistrada> buscarPorChave(String chaveIdempotencia) {
		return jdbc.sql("""
				select identificador, assinatura_solicitacao, registrada_em
				from venda
				where chave_idempotencia = :chave
				""")
				.param("chave", chaveIdempotencia)
				.query((linha, numero) -> new Cabecalho(
						linha.getObject("identificador", UUID.class),
						linha.getTimestamp("registrada_em").toInstant(),
						linha.getString("assinatura_solicitacao")))
				.optional()
				.map(cabecalho -> new VendaRegistrada(montar(List.of(cabecalho)).getFirst(), cabecalho.assinatura()));
	}

	@Override
	public Optional<Venda> buscarPorIdentificador(IdentificadorVenda identificador) {
		return jdbc.sql("select identificador, registrada_em from venda where identificador = :identificador")
				.param("identificador", identificador.valor())
				.query((linha, numero) -> new Cabecalho(
						linha.getObject("identificador", UUID.class),
						linha.getTimestamp("registrada_em").toInstant(),
						null))
				.optional()
				.map(cabecalho -> montar(List.of(cabecalho)).getFirst());
	}

	@Override
	public List<Venda> listarMaisRecentes(int pagina, int tamanho) {
		List<Cabecalho> cabecalhos = jdbc.sql("""
				select identificador, registrada_em
				from venda
				order by registrada_em desc, identificador desc
				limit :tamanho offset :inicio
				""")
				.param("tamanho", tamanho)
				.param("inicio", (long) pagina * tamanho)
				.query((linha, numero) -> new Cabecalho(
						linha.getObject("identificador", UUID.class),
						linha.getTimestamp("registrada_em").toInstant(),
						null))
				.list();
		return montar(cabecalhos);
	}

	@Override
	public long contar() {
		return jdbc.sql("select count(*) from venda").query(Long.class).single();
	}

	/** Busca os itens de todas as vendas de uma vez e monta as vendas na ordem recebida. */
	private List<Venda> montar(List<Cabecalho> cabecalhos) {
		if (cabecalhos.isEmpty()) {
			return List.of();
		}

		Map<UUID, List<ItemVenda>> itensPorVenda = new LinkedHashMap<>();
		cabecalhos.forEach(cabecalho -> itensPorVenda.put(cabecalho.identificador(), new ArrayList<>()));
		jdbc.sql("""
				select identificador_venda, identificador_produto, quantidade, preco_unitario
				from item_venda
				where identificador_venda in (:vendas)
				""")
				.param("vendas", List.copyOf(itensPorVenda.keySet()))
				.query((linha, numero) -> {
					itensPorVenda.get(linha.getObject("identificador_venda", UUID.class)).add(new ItemVenda(
							linha.getObject("identificador_produto", UUID.class),
							linha.getInt("quantidade"),
							linha.getObject("preco_unitario", BigDecimal.class)));
					return null;
				})
				.list();

		return cabecalhos.stream()
				.map(cabecalho -> Venda.reconstituir(
						new IdentificadorVenda(cabecalho.identificador()),
						itensPorVenda.get(cabecalho.identificador()),
						cabecalho.registradaEm()))
				.toList();
	}

	private record Cabecalho(UUID identificador, Instant registradaEm, String assinatura) {
	}

}
