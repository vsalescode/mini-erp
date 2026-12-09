package com.vsalescode.minierp.catalogo.produto.aplicacao.servico;

import java.util.Optional;
import java.util.UUID;

import com.vsalescode.minierp.catalogo.produto.aplicacao.porta.entrada.BuscarProdutoCasoDeUso;
import com.vsalescode.minierp.catalogo.produto.aplicacao.porta.entrada.DadosProduto;
import com.vsalescode.minierp.catalogo.produto.aplicacao.porta.saida.RepositorioProdutos;
import com.vsalescode.minierp.catalogo.produto.dominio.IdentificadorProduto;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public final class ServicoBuscarProduto implements BuscarProdutoCasoDeUso {

	private final RepositorioProdutos repositorioProdutos;

	@Override
	public Optional<DadosProduto> executar(UUID identificador) {
		return repositorioProdutos.buscarPorIdentificador(new IdentificadorProduto(identificador))
				.map(DadosProduto::aPartirDe);
	}

}
