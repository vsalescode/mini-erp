package com.vsalescode.minierp.vendas.adaptador.saida.estoque;

import java.util.UUID;

import org.springframework.stereotype.Component;

import com.vsalescode.minierp.estoque.aplicacao.ExcecaoEstoqueInsuficiente;
import com.vsalescode.minierp.estoque.aplicacao.porta.entrada.ComandoRegistrarMovimentacao;
import com.vsalescode.minierp.estoque.aplicacao.porta.entrada.RegistrarMovimentacaoCasoDeUso;
import com.vsalescode.minierp.estoque.dominio.TipoMovimentacao;
import com.vsalescode.minierp.vendas.aplicacao.ExcecaoEstoqueInsuficienteParaVenda;
import com.vsalescode.minierp.vendas.aplicacao.porta.saida.EstoqueDaVenda;

import lombok.RequiredArgsConstructor;

/**
 * Baixa o estoque pelo caso de uso público do módulo de estoque, que entra na transação da venda.
 */
@Component
@RequiredArgsConstructor
class AdaptadorEstoqueDaVenda implements EstoqueDaVenda {

	private final RegistrarMovimentacaoCasoDeUso registrarMovimentacao;

	@Override
	public void baixar(UUID identificadorProduto, int quantidade, String chave, String observacao) {
		try {
			registrarMovimentacao.executar(new ComandoRegistrarMovimentacao(
					chave, identificadorProduto, TipoMovimentacao.SAIDA, quantidade, observacao));
		} catch (ExcecaoEstoqueInsuficiente excecao) {
			throw new ExcecaoEstoqueInsuficienteParaVenda(
					"Estoque insuficiente do produto " + identificadorProduto + " para vender " + quantidade
							+ " unidade(s)");
		}
	}

}
