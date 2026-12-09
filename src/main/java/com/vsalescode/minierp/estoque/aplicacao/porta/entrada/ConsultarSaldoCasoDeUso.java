package com.vsalescode.minierp.estoque.aplicacao.porta.entrada;

import java.util.UUID;

public interface ConsultarSaldoCasoDeUso {

	DadosSaldo executar(UUID identificadorProduto);

}
