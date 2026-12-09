package com.vsalescode.minierp.catalogo.categoria.aplicacao.servico;

import java.util.Optional;
import java.util.UUID;

import com.vsalescode.minierp.catalogo.categoria.aplicacao.porta.entrada.BuscarCategoriaCasoDeUso;
import com.vsalescode.minierp.catalogo.categoria.aplicacao.porta.entrada.DadosCategoria;
import com.vsalescode.minierp.catalogo.categoria.aplicacao.porta.saida.RepositorioCategorias;
import com.vsalescode.minierp.catalogo.categoria.dominio.IdentificadorCategoria;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public final class ServicoBuscarCategoria implements BuscarCategoriaCasoDeUso {

	private final RepositorioCategorias repositorioCategorias;

	@Override
	public Optional<DadosCategoria> executar(UUID identificador) {
		return repositorioCategorias.buscarPorIdentificador(new IdentificadorCategoria(identificador))
				.map(DadosCategoria::aPartirDe);
	}

}
