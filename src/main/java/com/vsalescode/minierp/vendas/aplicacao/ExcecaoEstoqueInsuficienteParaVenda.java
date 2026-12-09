package com.vsalescode.minierp.vendas.aplicacao;

public final class ExcecaoEstoqueInsuficienteParaVenda extends RuntimeException {

	public ExcecaoEstoqueInsuficienteParaVenda(String mensagem) {
		super(mensagem);
	}

}
