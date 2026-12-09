package com.vsalescode.minierp.vendas.adaptador.entrada.web;

import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.vsalescode.minierp.vendas.aplicacao.ExcecaoChaveVendaReutilizada;
import com.vsalescode.minierp.vendas.aplicacao.ExcecaoEstoqueInsuficienteParaVenda;
import com.vsalescode.minierp.vendas.aplicacao.ExcecaoProdutoIndisponivelParaVenda;
import com.vsalescode.minierp.vendas.aplicacao.ExcecaoVendaNaoEncontrada;
import com.vsalescode.minierp.vendas.dominio.ExcecaoVendaInvalida;

/**
 * Converte as exceções do módulo de vendas em respostas no formato Problem Details (RFC 9457).
 */
@RestControllerAdvice(assignableTypes = ControladorVendas.class)
@Order(Ordered.HIGHEST_PRECEDENCE)
class TratadorErrosVendas {

	@ExceptionHandler(ExcecaoVendaInvalida.class)
	ProblemDetail vendaInvalida(ExcecaoVendaInvalida excecao) {
		return problema(HttpStatus.BAD_REQUEST, "Requisição inválida", excecao);
	}

	@ExceptionHandler(ExcecaoVendaNaoEncontrada.class)
	ProblemDetail naoEncontrada(ExcecaoVendaNaoEncontrada excecao) {
		return problema(HttpStatus.NOT_FOUND, "Venda não encontrada", excecao);
	}

	@ExceptionHandler(ExcecaoEstoqueInsuficienteParaVenda.class)
	ProblemDetail estoqueInsuficiente(ExcecaoEstoqueInsuficienteParaVenda excecao) {
		return problema(HttpStatus.CONFLICT, "Estoque insuficiente", excecao);
	}

	@ExceptionHandler(ExcecaoProdutoIndisponivelParaVenda.class)
	ProblemDetail produtoIndisponivel(ExcecaoProdutoIndisponivelParaVenda excecao) {
		return problema(HttpStatus.UNPROCESSABLE_CONTENT, "Produto indisponível", excecao);
	}

	@ExceptionHandler(ExcecaoChaveVendaReutilizada.class)
	ProblemDetail chaveReutilizada(ExcecaoChaveVendaReutilizada excecao) {
		return problema(HttpStatus.UNPROCESSABLE_CONTENT, "Chave de idempotência reutilizada", excecao);
	}

	private static ProblemDetail problema(HttpStatus status, String titulo, RuntimeException excecao) {
		ProblemDetail problema = ProblemDetail.forStatusAndDetail(status, excecao.getMessage());
		problema.setTitle(titulo);
		return problema;
	}

}
