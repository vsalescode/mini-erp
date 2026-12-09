package com.vsalescode.minierp.estoque.adaptador.saida.produto;

import java.util.UUID;

import org.springframework.stereotype.Component;

import com.vsalescode.minierp.catalogo.produto.aplicacao.porta.entrada.BuscarProdutoCasoDeUso;
import com.vsalescode.minierp.estoque.aplicacao.porta.saida.ProdutosDoEstoque;

import lombok.RequiredArgsConstructor;

/**
 * Consulta produtos pelo caso de uso público do catálogo, sem ler as tabelas dele direto.
 */
@Component
@RequiredArgsConstructor
class AdaptadorProdutosDoEstoque implements ProdutosDoEstoque {

	private final BuscarProdutoCasoDeUso buscarProduto;

	@Override
	public boolean existe(UUID identificadorProduto) {
		return buscarProduto.executar(identificadorProduto).isPresent();
	}

}
