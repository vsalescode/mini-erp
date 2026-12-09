package com.vsalescode.minierp.estoque.aplicacao.servico;

import java.util.UUID;

import com.vsalescode.minierp.estoque.aplicacao.ExcecaoProdutoSemCadastro;
import com.vsalescode.minierp.estoque.aplicacao.porta.entrada.ConsultarSaldoCasoDeUso;
import com.vsalescode.minierp.estoque.aplicacao.porta.entrada.DadosSaldo;
import com.vsalescode.minierp.estoque.aplicacao.porta.saida.ProdutosDoEstoque;
import com.vsalescode.minierp.estoque.aplicacao.porta.saida.RepositorioEstoque;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public final class ServicoConsultarSaldo implements ConsultarSaldoCasoDeUso {

	private final RepositorioEstoque repositorio;
	private final ProdutosDoEstoque produtos;

	@Override
	public DadosSaldo executar(UUID identificadorProduto) {
		if (!produtos.existe(identificadorProduto)) {
			throw new ExcecaoProdutoSemCadastro("Produto não encontrado");
		}

		return repositorio.buscarSaldo(identificadorProduto)
				.orElseGet(() -> new DadosSaldo(identificadorProduto, 0, null));
	}

}
