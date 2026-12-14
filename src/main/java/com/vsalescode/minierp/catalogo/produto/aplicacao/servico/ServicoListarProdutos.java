package com.vsalescode.minierp.catalogo.produto.aplicacao.servico;

import java.util.List;

import com.vsalescode.minierp.catalogo.produto.aplicacao.porta.entrada.ConsultaProdutos;
import com.vsalescode.minierp.catalogo.produto.aplicacao.porta.entrada.DadosProduto;
import com.vsalescode.minierp.catalogo.produto.aplicacao.porta.entrada.ListarProdutosCasoDeUso;
import com.vsalescode.minierp.catalogo.produto.aplicacao.porta.entrada.PaginaProdutos;
import com.vsalescode.minierp.catalogo.produto.aplicacao.porta.saida.CriteriosPesquisaProdutos;
import com.vsalescode.minierp.catalogo.produto.aplicacao.porta.saida.RepositorioProdutos;
import com.vsalescode.minierp.catalogo.produto.aplicacao.porta.saida.ResultadoPesquisaProdutos;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public final class ServicoListarProdutos implements ListarProdutosCasoDeUso {

	private final RepositorioProdutos repositorioProdutos;

	@Override
	public PaginaProdutos executar(ConsultaProdutos consulta) {
		ResultadoPesquisaProdutos resultado = repositorioProdutos.pesquisar(new CriteriosPesquisaProdutos(
				consulta.nome(),
				consulta.sku(),
				consulta.identificadorCategoria(),
				consulta.pagina(),
				consulta.tamanho()));
		List<DadosProduto> produtos = resultado.produtos().stream().map(DadosProduto::aPartirDe).toList();
		return PaginaProdutos.criar(produtos, consulta.pagina(), consulta.tamanho(), resultado.totalElementos());
	}

}
