package com.vsalescode.minierp.vendas.aplicacao.servico;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Comparator;
import java.util.HexFormat;
import java.util.List;
import java.util.UUID;

import com.vsalescode.minierp.compartilhado.aplicacao.Relogio;
import com.vsalescode.minierp.vendas.aplicacao.ExcecaoChaveVendaReutilizada;
import com.vsalescode.minierp.vendas.aplicacao.ExcecaoProdutoIndisponivelParaVenda;
import com.vsalescode.minierp.vendas.aplicacao.porta.entrada.ComandoRegistrarVenda;
import com.vsalescode.minierp.vendas.aplicacao.porta.entrada.DadosVenda;
import com.vsalescode.minierp.vendas.aplicacao.porta.entrada.RegistrarVendaCasoDeUso;
import com.vsalescode.minierp.vendas.aplicacao.porta.saida.CatalogoDaVenda;
import com.vsalescode.minierp.vendas.aplicacao.porta.saida.EstoqueDaVenda;
import com.vsalescode.minierp.vendas.aplicacao.porta.saida.RepositorioVendas;
import com.vsalescode.minierp.vendas.aplicacao.porta.saida.RepositorioVendas.VendaRegistrada;
import com.vsalescode.minierp.vendas.dominio.IdentificadorVenda;
import com.vsalescode.minierp.vendas.dominio.ItemVenda;
import com.vsalescode.minierp.vendas.dominio.Venda;

import lombok.RequiredArgsConstructor;

/**
 * Registra uma venda e baixa o estoque de cada item, tudo na mesma transação.
 *
 * <p>A venda é gravada antes da baixa, reservando a chave de idempotência; só quem gravou a venda
 * baixa o estoque. Repetir a requisição devolve a venda original. Se faltar estoque de qualquer
 * item, a exceção desfaz a transação inteira: nem a venda nem as baixas anteriores ficam gravadas.
 */
@RequiredArgsConstructor
public final class ServicoRegistrarVenda implements RegistrarVendaCasoDeUso {

	private final RepositorioVendas repositorio;
	private final CatalogoDaVenda catalogo;
	private final EstoqueDaVenda estoque;
	private final Relogio relogio;

	@Override
	public DadosVenda executar(ComandoRegistrarVenda comando) {
		String assinatura = assinar(comando.itens());

		var jaRegistrada = repositorio.buscarPorChave(comando.chaveIdempotencia());
		if (jaRegistrada.isPresent()) {
			return conferir(jaRegistrada.get(), assinatura);
		}

		List<ItemVenda> itens = comando.itens().stream()
				.map(item -> new ItemVenda(item.identificadorProduto(), item.quantidade(),
						preco(item.identificadorProduto())))
				.toList();
		Venda venda = Venda.registrar(IdentificadorVenda.novo(), itens, relogio.agora());

		if (!repositorio.salvarSeChaveNova(venda, comando.chaveIdempotencia(), assinatura)) {
			// Outra requisição com a mesma chave terminou enquanto esta esperava.
			return conferir(repositorio.buscarPorChave(comando.chaveIdempotencia()).orElseThrow(), assinatura);
		}

		UUID identificador = venda.identificador().valor();
		// Os itens já vêm ordenados por produto, então vendas simultâneas travam os saldos na mesma ordem.
		for (ItemVenda item : venda.itens()) {
			estoque.baixar(
					item.identificadorProduto(),
					item.quantidade(),
					"venda-" + identificador + "-" + item.identificadorProduto(),
					"Venda " + identificador);
		}

		return DadosVenda.aPartirDe(venda);
	}

	private BigDecimal preco(UUID produto) {
		return catalogo.precoDeProdutoAtivo(produto)
				.orElseThrow(() -> new ExcecaoProdutoIndisponivelParaVenda(
						"O produto " + produto + " não existe ou está inativo"));
	}

	private static DadosVenda conferir(VendaRegistrada registrada, String assinatura) {
		if (!registrada.assinaturaSolicitacao().equals(assinatura)) {
			throw new ExcecaoChaveVendaReutilizada("A chave de idempotência já foi usada com outro conteúdo");
		}
		return DadosVenda.aPartirDe(registrada.venda());
	}

	/** Resumo dos itens pedidos, na ordem dos produtos, para comparar requisições repetidas. */
	private static String assinar(List<ComandoRegistrarVenda.Item> itens) {
		StringBuilder texto = new StringBuilder();
		itens.stream()
				.sorted(Comparator.comparing(ComandoRegistrarVenda.Item::identificadorProduto))
				.forEach(item -> texto.append(item.identificadorProduto()).append(':').append(item.quantidade()).append(';'));
		try {
			byte[] resumo = MessageDigest.getInstance("SHA-256").digest(texto.toString().getBytes(StandardCharsets.UTF_8));
			return HexFormat.of().formatHex(resumo);
		} catch (NoSuchAlgorithmException excecao) {
			throw new IllegalStateException("O algoritmo SHA-256 não está disponível", excecao);
		}
	}

}
