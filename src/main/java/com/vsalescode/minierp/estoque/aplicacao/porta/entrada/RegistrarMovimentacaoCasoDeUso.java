package com.vsalescode.minierp.estoque.aplicacao.porta.entrada;

public interface RegistrarMovimentacaoCasoDeUso {

	DadosMovimentacao executar(ComandoRegistrarMovimentacao comando);

}
