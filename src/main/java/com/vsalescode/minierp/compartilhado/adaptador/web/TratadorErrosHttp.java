package com.vsalescode.minierp.compartilhado.adaptador.web;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/**
 * Responde aos erros do próprio Spring MVC (cabeçalho ausente, JSON malformado, validação etc.)
 * no formato Problem Details, igual aos erros de negócio dos módulos.
 */
@RestControllerAdvice
class TratadorErrosHttp extends ResponseEntityExceptionHandler {

	@Override
	protected ResponseEntity<Object> handleHttpMessageNotReadable(
			HttpMessageNotReadableException excecao,
			HttpHeaders cabecalhos,
			HttpStatusCode status,
			WebRequest requisicao) {
		ProblemDetail problema = ProblemDetail.forStatusAndDetail(status,
				"O corpo da requisição está vazio ou não é um JSON válido");
		problema.setTitle("Corpo da requisição inválido");
		return handleExceptionInternal(excecao, problema, cabecalhos, status, requisicao);
	}

}
