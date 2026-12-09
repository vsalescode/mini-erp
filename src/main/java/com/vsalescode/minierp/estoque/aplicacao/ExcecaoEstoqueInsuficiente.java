package com.vsalescode.minierp.estoque.aplicacao;

public final class ExcecaoEstoqueInsuficiente extends RuntimeException {

	public ExcecaoEstoqueInsuficiente(String mensagem) {
		super(mensagem);
	}

}
