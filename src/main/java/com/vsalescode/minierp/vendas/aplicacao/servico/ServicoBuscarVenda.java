package com.vsalescode.minierp.vendas.aplicacao.servico;

import java.util.Optional;
import java.util.UUID;

import com.vsalescode.minierp.vendas.aplicacao.porta.entrada.BuscarVendaCasoDeUso;
import com.vsalescode.minierp.vendas.aplicacao.porta.entrada.DadosVenda;
import com.vsalescode.minierp.vendas.aplicacao.porta.saida.RepositorioVendas;
import com.vsalescode.minierp.vendas.dominio.IdentificadorVenda;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public final class ServicoBuscarVenda implements BuscarVendaCasoDeUso {

	private final RepositorioVendas repositorio;

	@Override
	public Optional<DadosVenda> executar(UUID identificador) {
		return repositorio.buscarPorIdentificador(new IdentificadorVenda(identificador)).map(DadosVenda::aPartirDe);
	}

}
