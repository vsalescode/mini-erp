package com.vsalescode.minierp.catalogo.produto.dominio;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.Instant;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import com.vsalescode.minierp.catalogo.categoria.dominio.IdentificadorCategoria;

class ProdutoTestes {

	private static final Instant AGORA = Instant.parse("2026-12-09T10:00:00Z");
	private static final IdentificadorCategoria CATEGORIA = IdentificadorCategoria.novo();

	@Test
	void normalizaSkuNomeEPreco() {
		Produto produto = criar("  cad-10.a ", "  Caderno   10 matérias ", new BigDecimal("19.9"));

		assertThat(produto.sku()).isEqualTo("CAD-10.A");
		assertThat(produto.nome()).isEqualTo("Caderno 10 matérias");
		assertThat(produto.precoVenda()).isEqualByComparingTo("19.90");
		assertThat(produto.precoVenda().scale()).isEqualTo(2);
		assertThat(produto.estaAtivo()).isTrue();
		assertThat(produto.atualizadoEm()).isEqualTo(AGORA);
	}

	@ParameterizedTest
	@ValueSource(strings = { " ", "com espaço", "acentuação", "-COMECA-COM-HIFEN",
			"SKU-COM-MAIS-DE-QUARENTA-CARACTERES-XXXXXXXX" })
	void rejeitaSkuForaDoFormato(String sku) {
		assertThatThrownBy(() -> criar(sku, "Caderno", BigDecimal.TEN))
				.isInstanceOf(ExcecaoProdutoInvalido.class);
	}

	@Test
	void rejeitaPrecoNegativo() {
		assertThatThrownBy(() -> criar("CAD", "Caderno", new BigDecimal("-0.01")))
				.isInstanceOf(ExcecaoProdutoInvalido.class)
				.hasMessage("O preço de venda não pode ser negativo");
	}

	@Test
	void rejeitaPrecoComMaisDeDuasCasasEmVezDeArredondar() {
		assertThatThrownBy(() -> criar("CAD", "Caderno", new BigDecimal("10.005")))
				.isInstanceOf(ExcecaoProdutoInvalido.class)
				.hasMessage("O preço de venda deve ter no máximo duas casas decimais");
	}

	@Test
	void aceitaPrecoZero() {
		assertThat(criar("BRINDE", "Brinde", BigDecimal.ZERO).precoVenda()).isEqualByComparingTo("0.00");
	}

	@Test
	void exigeCategoria() {
		assertThatThrownBy(() -> Produto.criar(IdentificadorProduto.novo(), "CAD", "Caderno", BigDecimal.TEN, null, AGORA))
				.isInstanceOf(ExcecaoProdutoInvalido.class);
	}

	private static Produto criar(String sku, String nome, BigDecimal preco) {
		return Produto.criar(IdentificadorProduto.novo(), sku, nome, preco, CATEGORIA, AGORA);
	}

}
