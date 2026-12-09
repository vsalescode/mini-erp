package com.vsalescode.minierp.catalogo.produto.dominio;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.Locale;
import java.util.Objects;
import java.util.regex.Pattern;

import com.vsalescode.minierp.catalogo.categoria.dominio.IdentificadorCategoria;

/**
 * Item vendável do catálogo. O SKU é o código que identifica o produto para as pessoas e é único;
 * o preço de venda tem sempre duas casas decimais.
 */
public final class Produto {

	private static final Pattern ESPACOS = Pattern.compile("\s+");
	private static final Pattern FORMATO_SKU = Pattern.compile("[A-Z0-9][A-Z0-9._-]{0,39}");
	private static final int CASAS_DECIMAIS_PRECO = 2;

	private final IdentificadorProduto identificador;
	private final String sku;
	private final Instant criadoEm;
	private final String nome;
	private final BigDecimal precoVenda;
	private final IdentificadorCategoria categoria;
	private boolean ativo;
	private Instant atualizadoEm;

	private Produto(IdentificadorProduto identificador, String sku, String nome, BigDecimal precoVenda,
			IdentificadorCategoria categoria, Instant criadoEm) {
		this.identificador = Objects.requireNonNull(identificador, "O identificador do produto não pode ser nulo");
		this.sku = normalizarSku(sku);
		this.nome = normalizarNome(nome);
		this.precoVenda = normalizarPreco(precoVenda);
		this.categoria = exigirCategoria(categoria);
		this.ativo = true;
		this.criadoEm = exigirData(criadoEm);
		this.atualizadoEm = criadoEm;
	}

	public static Produto criar(IdentificadorProduto identificador, String sku, String nome, BigDecimal precoVenda,
			IdentificadorCategoria categoria, Instant criadoEm) {
		return new Produto(identificador, sku, nome, precoVenda, categoria, criadoEm);
	}

	public static Produto reconstituir(IdentificadorProduto identificador, String sku, String nome,
			BigDecimal precoVenda, IdentificadorCategoria categoria, boolean ativo, Instant criadoEm,
			Instant atualizadoEm) {
		Produto produto = new Produto(identificador, sku, nome, precoVenda, categoria, criadoEm);
		produto.ativo = ativo;
		if (exigirData(atualizadoEm).isBefore(criadoEm)) {
			throw new ExcecaoProdutoInvalido("A data de atualização do produto não pode ser anterior à criação");
		}
		produto.atualizadoEm = atualizadoEm;
		return produto;
	}

	public IdentificadorProduto identificador() {
		return identificador;
	}

	public String sku() {
		return sku;
	}

	public String nome() {
		return nome;
	}

	public BigDecimal precoVenda() {
		return precoVenda;
	}

	public IdentificadorCategoria categoria() {
		return categoria;
	}

	public boolean estaAtivo() {
		return ativo;
	}

	public Instant criadoEm() {
		return criadoEm;
	}

	public Instant atualizadoEm() {
		return atualizadoEm;
	}

	private static String normalizarSku(String valor) {
		if (valor == null || valor.isBlank()) {
			throw new ExcecaoProdutoInvalido("O SKU do produto não pode estar vazio");
		}

		String sku = valor.strip().toUpperCase(Locale.ROOT);
		if (!FORMATO_SKU.matcher(sku).matches()) {
			throw new ExcecaoProdutoInvalido(
					"O SKU deve ter até 40 caracteres entre letras, números, ponto, hífen e sublinhado");
		}

		return sku;
	}

	private static String normalizarNome(String valor) {
		if (valor == null || valor.isBlank()) {
			throw new ExcecaoProdutoInvalido("O nome do produto não pode estar vazio");
		}

		return ESPACOS.matcher(valor.strip()).replaceAll(" ");
	}

	private static BigDecimal normalizarPreco(BigDecimal valor) {
		if (valor == null) {
			throw new ExcecaoProdutoInvalido("O preço de venda não pode ser nulo");
		}
		if (valor.signum() < 0) {
			throw new ExcecaoProdutoInvalido("O preço de venda não pode ser negativo");
		}

		try {
			// UNNECESSARY rejeita valores com mais de duas casas em vez de arredondar sem avisar.
			return valor.setScale(CASAS_DECIMAIS_PRECO, RoundingMode.UNNECESSARY);
		} catch (ArithmeticException excecao) {
			throw new ExcecaoProdutoInvalido("O preço de venda deve ter no máximo duas casas decimais");
		}
	}

	private static IdentificadorCategoria exigirCategoria(IdentificadorCategoria valor) {
		if (valor == null) {
			throw new ExcecaoProdutoInvalido("A categoria do produto não pode ser nula");
		}

		return valor;
	}

	private static Instant exigirData(Instant valor) {
		if (valor == null) {
			throw new ExcecaoProdutoInvalido("A data do produto não pode ser nula");
		}

		return valor;
	}

}
