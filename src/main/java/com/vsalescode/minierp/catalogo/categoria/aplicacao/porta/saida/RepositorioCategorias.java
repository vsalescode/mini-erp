package com.vsalescode.minierp.catalogo.categoria.aplicacao.porta.saida;

import java.util.Optional;

import com.vsalescode.minierp.catalogo.categoria.dominio.Categoria;
import com.vsalescode.minierp.catalogo.categoria.dominio.IdentificadorCategoria;

public interface RepositorioCategorias {

	/**
	 * Salva a categoria.
	 *
	 * @throws com.vsalescode.minierp.catalogo.categoria.aplicacao.ExcecaoNomeCategoriaDuplicado
	 *         se já existir outra categoria com o mesmo nome, sem diferenciar maiúsculas
	 */
	void salvar(Categoria categoria);

	Optional<Categoria> buscarPorIdentificador(IdentificadorCategoria identificador);

	ResultadoPesquisaCategorias pesquisar(CriteriosPesquisaCategorias criterios);

}
