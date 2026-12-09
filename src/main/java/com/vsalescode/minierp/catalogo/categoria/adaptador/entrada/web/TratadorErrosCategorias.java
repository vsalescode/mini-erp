package com.vsalescode.minierp.catalogo.categoria.adaptador.entrada.web;

import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.vsalescode.minierp.catalogo.categoria.aplicacao.ExcecaoChaveIdempotenciaInvalida;
import com.vsalescode.minierp.catalogo.categoria.aplicacao.ExcecaoChaveIdempotenciaReutilizada;
import com.vsalescode.minierp.catalogo.categoria.aplicacao.ExcecaoNomeCategoriaDuplicado;
import com.vsalescode.minierp.catalogo.categoria.aplicacao.ExcecaoPaginacaoInvalida;
import com.vsalescode.minierp.catalogo.categoria.dominio.ExcecaoCategoriaInvalida;

/**
 * Converte as exceções do módulo de categoria em respostas no formato Problem Details (RFC 9457).
 */
@RestControllerAdvice(assignableTypes = ControladorCategorias.class)
@Order(Ordered.HIGHEST_PRECEDENCE)
class TratadorErrosCategorias {

	@ExceptionHandler({
			ExcecaoCategoriaInvalida.class,
			ExcecaoChaveIdempotenciaInvalida.class,
			ExcecaoPaginacaoInvalida.class })
	ProblemDetail requisicaoInvalida(RuntimeException excecao) {
		return problema(HttpStatus.BAD_REQUEST, "Requisição inválida", excecao);
	}

	@ExceptionHandler(ExcecaoChaveIdempotenciaReutilizada.class)
	ProblemDetail chaveReutilizada(ExcecaoChaveIdempotenciaReutilizada excecao) {
		return problema(HttpStatus.UNPROCESSABLE_CONTENT, "Chave de idempotência reutilizada", excecao);
	}

	@ExceptionHandler(ExcecaoNomeCategoriaDuplicado.class)
	ProblemDetail nomeDuplicado(ExcecaoNomeCategoriaDuplicado excecao) {
		return problema(HttpStatus.CONFLICT, "Categoria já existe", excecao);
	}

	private static ProblemDetail problema(HttpStatus status, String titulo, RuntimeException excecao) {
		ProblemDetail problema = ProblemDetail.forStatusAndDetail(status, excecao.getMessage());
		problema.setTitle(titulo);
		return problema;
	}

}
