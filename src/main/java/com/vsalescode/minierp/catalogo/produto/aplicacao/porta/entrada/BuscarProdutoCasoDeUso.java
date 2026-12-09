package com.vsalescode.minierp.catalogo.produto.aplicacao.porta.entrada;

import java.util.Optional;
import java.util.UUID;

public interface BuscarProdutoCasoDeUso {

	Optional<DadosProduto> executar(UUID identificador);

}
