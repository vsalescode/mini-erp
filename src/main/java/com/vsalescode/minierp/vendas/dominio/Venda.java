package com.vsalescode.minierp.vendas.dominio;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

/**
 * Venda registrada. Os itens ficam ordenados pelo identificador do produto: é a ordem em que o
 * estoque é baixado, para que duas vendas simultâneas travem os saldos sempre na mesma sequência.
 */
public final class Venda {

	public static final int MAXIMO_ITENS = 100;

	private final IdentificadorVenda identificador;
	private final List<ItemVenda> itens;
	private final Instant registradaEm;

	private Venda(IdentificadorVenda identificador, List<ItemVenda> itens, Instant registradaEm) {
		this.identificador = Objects.requireNonNull(identificador, "O identificador da venda não pode ser nulo");
		this.itens = validarItens(itens);
		if (registradaEm == null) {
			throw new ExcecaoVendaInvalida("A data da venda não pode ser nula");
		}
		this.registradaEm = registradaEm;
	}

	public static Venda registrar(IdentificadorVenda identificador, List<ItemVenda> itens, Instant registradaEm) {
		return new Venda(identificador, itens, registradaEm);
	}

	public static Venda reconstituir(IdentificadorVenda identificador, List<ItemVenda> itens, Instant registradaEm) {
		return new Venda(identificador, itens, registradaEm);
	}

	public IdentificadorVenda identificador() {
		return identificador;
	}

	public List<ItemVenda> itens() {
		return itens;
	}

	public Instant registradaEm() {
		return registradaEm;
	}

	public BigDecimal total() {
		return itens.stream().map(ItemVenda::subtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
	}

	private static List<ItemVenda> validarItens(List<ItemVenda> itens) {
		if (itens == null || itens.isEmpty()) {
			throw new ExcecaoVendaInvalida("A venda precisa ter pelo menos um item");
		}
		if (itens.size() > MAXIMO_ITENS) {
			throw new ExcecaoVendaInvalida("A venda pode ter no máximo " + MAXIMO_ITENS + " itens");
		}

		Set<UUID> produtos = new HashSet<>();
		for (ItemVenda item : itens) {
			if (!produtos.add(item.identificadorProduto())) {
				throw new ExcecaoVendaInvalida("Cada produto deve aparecer uma única vez na venda");
			}
		}

		return itens.stream().sorted(Comparator.comparing(ItemVenda::identificadorProduto)).toList();
	}

}
