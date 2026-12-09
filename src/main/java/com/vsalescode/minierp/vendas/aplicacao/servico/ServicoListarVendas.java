package com.vsalescode.minierp.vendas.aplicacao.servico;

import com.vsalescode.minierp.compartilhado.aplicacao.ExcecaoPaginacaoInvalida;
import com.vsalescode.minierp.vendas.aplicacao.porta.entrada.DadosVenda;
import com.vsalescode.minierp.vendas.aplicacao.porta.entrada.ListarVendasCasoDeUso;
import com.vsalescode.minierp.vendas.aplicacao.porta.entrada.PaginaVendas;
import com.vsalescode.minierp.vendas.aplicacao.porta.saida.RepositorioVendas;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public final class ServicoListarVendas implements ListarVendasCasoDeUso {

	private static final int TAMANHO_MAXIMO = 100;

	private final RepositorioVendas repositorio;

	@Override
	public PaginaVendas executar(int pagina, int tamanho) {
		if (pagina < 0) {
			throw new ExcecaoPaginacaoInvalida("O número da página não pode ser negativo");
		}
		if (tamanho < 1 || tamanho > TAMANHO_MAXIMO) {
			throw new ExcecaoPaginacaoInvalida("O tamanho da página deve estar entre 1 e 100");
		}

		var vendas = repositorio.listarMaisRecentes(pagina, tamanho).stream().map(DadosVenda::aPartirDe).toList();
		return PaginaVendas.criar(vendas, pagina, tamanho, repositorio.contar());
	}

}
