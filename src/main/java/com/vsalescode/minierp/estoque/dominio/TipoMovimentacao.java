package com.vsalescode.minierp.estoque.dominio;

public enum TipoMovimentacao {

	/** Mercadoria que chegou: soma ao saldo. */
	ENTRADA,

	/** Mercadoria que saiu: subtrai do saldo, que nunca fica negativo. */
	SAIDA

}
