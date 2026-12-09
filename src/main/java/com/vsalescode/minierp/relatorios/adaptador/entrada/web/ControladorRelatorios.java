package com.vsalescode.minierp.relatorios.adaptador.entrada.web;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.vsalescode.minierp.relatorios.aplicacao.ExcecaoPeriodoInvalido;
import com.vsalescode.minierp.relatorios.aplicacao.porta.entrada.ConsultaProdutosMaisVendidos;
import com.vsalescode.minierp.relatorios.aplicacao.porta.entrada.CriterioRanking;
import com.vsalescode.minierp.relatorios.aplicacao.porta.entrada.GerarRelatorioProdutosMaisVendidosCasoDeUso;
import com.vsalescode.minierp.relatorios.aplicacao.porta.entrada.RelatorioProdutosMaisVendidos;


import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import lombok.RequiredArgsConstructor;

@Tag(name = "Relatórios", description = "Relatórios em SQL")
@RestController
@RequestMapping("/api/relatorios")
@RequiredArgsConstructor
class ControladorRelatorios {

	private final GerarRelatorioProdutosMaisVendidosCasoDeUso produtosMaisVendidos;

	@GetMapping("/produtos-mais-vendidos")
	@Operation(summary = "Ranking de produtos mais vendidos no período")
	RelatorioProdutosMaisVendidos produtosMaisVendidos(
			@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
			@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim,
			@RequestParam(defaultValue = "10") int limite,
			@RequestParam(required = false) CriterioRanking criterio) {
		return produtosMaisVendidos.executar(new ConsultaProdutosMaisVendidos(inicio, fim, limite, criterio));
	}

	@ExceptionHandler(ExcecaoPeriodoInvalido.class)
	ProblemDetail periodoInvalido(ExcecaoPeriodoInvalido excecao) {
		ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, excecao.getMessage());
		problema.setTitle("Requisição inválida");
		return problema;
	}

}
