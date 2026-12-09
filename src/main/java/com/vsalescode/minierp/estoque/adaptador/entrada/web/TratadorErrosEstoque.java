package com.vsalescode.minierp.estoque.adaptador.entrada.web;

import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.vsalescode.minierp.estoque.aplicacao.ExcecaoChaveMovimentacaoReutilizada;
import com.vsalescode.minierp.estoque.aplicacao.ExcecaoEstoqueInsuficiente;
import com.vsalescode.minierp.estoque.aplicacao.ExcecaoMovimentacaoInvalida;
import com.vsalescode.minierp.estoque.aplicacao.ExcecaoProdutoSemCadastro;

/**
 * Converte as exceções do módulo de estoque em respostas no formato Problem Details (RFC 9457).
 */
@RestControllerAdvice(assignableTypes = ControladorEstoque.class)
@Order(Ordered.HIGHEST_PRECEDENCE)
class TratadorErrosEstoque {

	@ExceptionHandler(ExcecaoMovimentacaoInvalida.class)
	ProblemDetail movimentacaoInvalida(ExcecaoMovimentacaoInvalida excecao) {
		return problema(HttpStatus.BAD_REQUEST, "Requisição inválida", excecao);
	}

	@ExceptionHandler(ExcecaoProdutoSemCadastro.class)
	ProblemDetail produtoNaoEncontrado(ExcecaoProdutoSemCadastro excecao) {
		return problema(HttpStatus.NOT_FOUND, "Produto não encontrado", excecao);
	}

	@ExceptionHandler(ExcecaoEstoqueInsuficiente.class)
	ProblemDetail estoqueInsuficiente(ExcecaoEstoqueInsuficiente excecao) {
		return problema(HttpStatus.CONFLICT, "Estoque insuficiente", excecao);
	}

	@ExceptionHandler(ExcecaoChaveMovimentacaoReutilizada.class)
	ProblemDetail chaveReutilizada(ExcecaoChaveMovimentacaoReutilizada excecao) {
		return problema(HttpStatus.UNPROCESSABLE_CONTENT, "Chave de idempotência reutilizada", excecao);
	}

	private static ProblemDetail problema(HttpStatus status, String titulo, RuntimeException excecao) {
		ProblemDetail problema = ProblemDetail.forStatusAndDetail(status, excecao.getMessage());
		problema.setTitle(titulo);
		return problema;
	}

}
