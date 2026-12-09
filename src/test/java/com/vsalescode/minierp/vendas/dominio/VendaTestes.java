package com.vsalescode.minierp.vendas.dominio;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

class VendaTestes {

	private static final Instant AGORA = Instant.parse("2026-12-09T10:00:00Z");

	@Test
	void somaOsSubtotaisNoTotal() {
		Venda venda = Venda.registrar(IdentificadorVenda.novo(), List.of(
				new ItemVenda(UUID.randomUUID(), 3, new BigDecimal("2.50")),
				new ItemVenda(UUID.randomUUID(), 1, new BigDecimal("10.00"))), AGORA);

		assertThat(venda.total()).isEqualByComparingTo("17.50");
	}

	@Test
	void ordenaOsItensPeloProdutoParaBaixarOEstoqueSempreNaMesmaOrdem() {
		UUID menor = new UUID(0, 1);
		UUID maior = new UUID(0, 2);

		Venda venda = Venda.registrar(IdentificadorVenda.novo(), List.of(
				new ItemVenda(maior, 1, BigDecimal.ONE),
				new ItemVenda(menor, 1, BigDecimal.ONE)), AGORA);

		assertThat(venda.itens()).extracting(ItemVenda::identificadorProduto).containsExactly(menor, maior);
	}

	@Test
	void exigePeloMenosUmItem() {
		assertThatThrownBy(() -> Venda.registrar(IdentificadorVenda.novo(), List.of(), AGORA))
				.isInstanceOf(ExcecaoVendaInvalida.class)
				.hasMessage("A venda precisa ter pelo menos um item");
	}

	@Test
	void recusaOMesmoProdutoEmDoisItens() {
		UUID produto = UUID.randomUUID();

		assertThatThrownBy(() -> Venda.registrar(IdentificadorVenda.novo(), List.of(
				new ItemVenda(produto, 1, BigDecimal.ONE),
				new ItemVenda(produto, 2, BigDecimal.ONE)), AGORA))
				.isInstanceOf(ExcecaoVendaInvalida.class)
				.hasMessage("Cada produto deve aparecer uma única vez na venda");
	}

	@Test
	void recusaQuantidadeZero() {
		assertThatThrownBy(() -> new ItemVenda(UUID.randomUUID(), 0, BigDecimal.ONE))
				.isInstanceOf(ExcecaoVendaInvalida.class);
	}

}
