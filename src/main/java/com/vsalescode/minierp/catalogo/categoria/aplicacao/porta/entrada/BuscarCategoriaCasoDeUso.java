package com.vsalescode.minierp.catalogo.categoria.aplicacao.porta.entrada;

import java.util.Optional;
import java.util.UUID;

public interface BuscarCategoriaCasoDeUso {

	Optional<DadosCategoria> executar(UUID identificador);

}
