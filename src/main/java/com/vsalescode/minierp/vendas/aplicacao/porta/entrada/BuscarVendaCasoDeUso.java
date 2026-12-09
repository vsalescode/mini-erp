package com.vsalescode.minierp.vendas.aplicacao.porta.entrada;

import java.util.Optional;
import java.util.UUID;

public interface BuscarVendaCasoDeUso {

	Optional<DadosVenda> executar(UUID identificador);

}
