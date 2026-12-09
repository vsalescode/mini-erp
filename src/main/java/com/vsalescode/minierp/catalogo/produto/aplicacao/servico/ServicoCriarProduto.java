package com.vsalescode.minierp.catalogo.produto.aplicacao.servico;

import com.vsalescode.minierp.catalogo.categoria.dominio.IdentificadorCategoria;
import com.vsalescode.minierp.catalogo.produto.aplicacao.ExcecaoCategoriaIndisponivel;
import com.vsalescode.minierp.catalogo.produto.aplicacao.porta.entrada.ComandoCriarProduto;
import com.vsalescode.minierp.catalogo.produto.aplicacao.porta.entrada.CriarProdutoCasoDeUso;
import com.vsalescode.minierp.catalogo.produto.aplicacao.porta.entrada.DadosProduto;
import com.vsalescode.minierp.catalogo.produto.aplicacao.porta.saida.CategoriasDoProduto;
import com.vsalescode.minierp.catalogo.produto.aplicacao.porta.saida.RepositorioProdutos;
import com.vsalescode.minierp.catalogo.produto.dominio.ExcecaoProdutoInvalido;
import com.vsalescode.minierp.catalogo.produto.dominio.IdentificadorProduto;
import com.vsalescode.minierp.catalogo.produto.dominio.Produto;
import com.vsalescode.minierp.compartilhado.aplicacao.Relogio;

import lombok.RequiredArgsConstructor;

/**
 * Cria um produto numa categoria ativa. Não usa chave de idempotência: o SKU já identifica o
 * produto, então repetir a mesma criação responde que o SKU existe em vez de duplicar o cadastro.
 */
@RequiredArgsConstructor
public final class ServicoCriarProduto implements CriarProdutoCasoDeUso {

	private final RepositorioProdutos repositorioProdutos;
	private final CategoriasDoProduto categorias;
	private final Relogio relogio;

	@Override
	public DadosProduto executar(ComandoCriarProduto comando) {
		if (comando.identificadorCategoria() == null) {
			throw new ExcecaoProdutoInvalido("A categoria do produto não pode ser nula");
		}

		IdentificadorCategoria categoria = new IdentificadorCategoria(comando.identificadorCategoria());
		switch (categorias.situacao(categoria)) {
			case INEXISTENTE -> throw new ExcecaoCategoriaIndisponivel("A categoria informada não existe");
			case INATIVA -> throw new ExcecaoCategoriaIndisponivel("A categoria informada está inativa");
			case ATIVA -> {
			}
		}

		Produto produto = Produto.criar(
				IdentificadorProduto.novo(),
				comando.sku(),
				comando.nome(),
				comando.precoVenda(),
				categoria,
				relogio.agora());
		repositorioProdutos.salvar(produto);
		return DadosProduto.aPartirDe(produto);
	}

}
