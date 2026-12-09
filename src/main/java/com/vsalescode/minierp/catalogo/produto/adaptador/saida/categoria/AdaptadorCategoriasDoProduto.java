package com.vsalescode.minierp.catalogo.produto.adaptador.saida.categoria;

import org.springframework.stereotype.Component;

import com.vsalescode.minierp.catalogo.categoria.aplicacao.porta.entrada.BuscarCategoriaCasoDeUso;
import com.vsalescode.minierp.catalogo.categoria.dominio.IdentificadorCategoria;
import com.vsalescode.minierp.catalogo.produto.aplicacao.porta.saida.CategoriasDoProduto;

import lombok.RequiredArgsConstructor;

/**
 * Consulta categorias pelo caso de uso público do módulo de categoria, em vez de ler as tabelas
 * dele direto. Assim cada módulo continua dono dos seus dados.
 */
@Component
@RequiredArgsConstructor
class AdaptadorCategoriasDoProduto implements CategoriasDoProduto {

	private final BuscarCategoriaCasoDeUso buscarCategoria;

	@Override
	public SituacaoCategoria situacao(IdentificadorCategoria categoria) {
		return buscarCategoria.executar(categoria.valor())
				.map(dados -> dados.ativa() ? SituacaoCategoria.ATIVA : SituacaoCategoria.INATIVA)
				.orElse(SituacaoCategoria.INEXISTENTE);
	}

}
