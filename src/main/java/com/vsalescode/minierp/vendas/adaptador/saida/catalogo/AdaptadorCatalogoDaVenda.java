package com.vsalescode.minierp.vendas.adaptador.saida.catalogo;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Component;

import com.vsalescode.minierp.catalogo.produto.aplicacao.porta.entrada.BuscarProdutoCasoDeUso;
import com.vsalescode.minierp.catalogo.produto.aplicacao.porta.entrada.DadosProduto;
import com.vsalescode.minierp.vendas.aplicacao.porta.saida.CatalogoDaVenda;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
class AdaptadorCatalogoDaVenda implements CatalogoDaVenda {

	private final BuscarProdutoCasoDeUso buscarProduto;

	@Override
	public Optional<BigDecimal> precoDeProdutoAtivo(UUID identificadorProduto) {
		return buscarProduto.executar(identificadorProduto)
				.filter(DadosProduto::ativo)
				.map(DadosProduto::precoVenda);
	}

}
