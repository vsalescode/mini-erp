package com.vsalescode.minierp.vendas.aplicacao.porta.saida;

import java.util.List;
import java.util.Optional;

import com.vsalescode.minierp.vendas.dominio.IdentificadorVenda;
import com.vsalescode.minierp.vendas.dominio.Venda;

/**
 * Guarda as vendas. As operações devem rodar na transação do caso de uso.
 */
public interface RepositorioVendas {

	/**
	 * Grava a venda e os itens se a chave de idempotência ainda não foi usada. Se outra transação
	 * estiver gravando a mesma chave, espera ela terminar.
	 *
	 * @return {@code true} se gravou; {@code false} se a chave já existia
	 */
	boolean salvarSeChaveNova(Venda venda, String chaveIdempotencia, String assinaturaSolicitacao);

	Optional<VendaRegistrada> buscarPorChave(String chaveIdempotencia);

	Optional<Venda> buscarPorIdentificador(IdentificadorVenda identificador);

	List<Venda> listarMaisRecentes(int pagina, int tamanho);

	long contar();

	record VendaRegistrada(Venda venda, String assinaturaSolicitacao) {
	}

}
