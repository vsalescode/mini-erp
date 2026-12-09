package com.vsalescode.minierp.estoque.aplicacao;

public final class ExcecaoProdutoSemCadastro extends RuntimeException {

	public ExcecaoProdutoSemCadastro(String mensagem) {
		super(mensagem);
	}

}
