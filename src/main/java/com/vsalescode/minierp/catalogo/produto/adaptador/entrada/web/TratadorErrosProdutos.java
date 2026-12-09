package com.vsalescode.minierp.catalogo.produto.adaptador.entrada.web;

import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.vsalescode.minierp.catalogo.produto.aplicacao.ExcecaoCategoriaIndisponivel;
import com.vsalescode.minierp.catalogo.produto.aplicacao.ExcecaoProdutoNaoEncontrado;
import com.vsalescode.minierp.catalogo.produto.aplicacao.ExcecaoSkuDuplicado;
import com.vsalescode.minierp.catalogo.produto.dominio.ExcecaoProdutoInvalido;

/**
 * Converte as exceções do módulo de produto em respostas no formato Problem Details (RFC 9457).
 */
@RestControllerAdvice(assignableTypes = ControladorProdutos.class)
@Order(Ordered.HIGHEST_PRECEDENCE)
class TratadorErrosProdutos {

	@ExceptionHandler(ExcecaoProdutoInvalido.class)
	ProblemDetail produtoInvalido(ExcecaoProdutoInvalido excecao) {
		return problema(HttpStatus.BAD_REQUEST, "Requisição inválida", excecao);
	}

	@ExceptionHandler(ExcecaoProdutoNaoEncontrado.class)
	ProblemDetail naoEncontrado(ExcecaoProdutoNaoEncontrado excecao) {
		return problema(HttpStatus.NOT_FOUND, "Produto não encontrado", excecao);
	}

	@ExceptionHandler(ExcecaoSkuDuplicado.class)
	ProblemDetail skuDuplicado(ExcecaoSkuDuplicado excecao) {
		return problema(HttpStatus.CONFLICT, "Produto já existe", excecao);
	}

	@ExceptionHandler(ExcecaoCategoriaIndisponivel.class)
	ProblemDetail categoriaIndisponivel(ExcecaoCategoriaIndisponivel excecao) {
		return problema(HttpStatus.UNPROCESSABLE_CONTENT, "Categoria indisponível", excecao);
	}

	private static ProblemDetail problema(HttpStatus status, String titulo, RuntimeException excecao) {
		ProblemDetail problema = ProblemDetail.forStatusAndDetail(status, excecao.getMessage());
		problema.setTitle(titulo);
		return problema;
	}

}
