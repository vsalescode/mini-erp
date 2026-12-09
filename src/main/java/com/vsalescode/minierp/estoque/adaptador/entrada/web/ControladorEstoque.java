package com.vsalescode.minierp.estoque.adaptador.entrada.web;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.vsalescode.minierp.estoque.aplicacao.porta.entrada.ComandoRegistrarMovimentacao;
import com.vsalescode.minierp.estoque.aplicacao.porta.entrada.ConsultarSaldoCasoDeUso;
import com.vsalescode.minierp.estoque.aplicacao.porta.entrada.RegistrarMovimentacaoCasoDeUso;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/produtos/{identificadorProduto}/estoque")
@RequiredArgsConstructor
class ControladorEstoque {

	static final String CABECALHO_IDEMPOTENCIA = "Idempotency-Key";

	private final RegistrarMovimentacaoCasoDeUso registrarMovimentacao;
	private final ConsultarSaldoCasoDeUso consultarSaldo;

	@GetMapping
	RespostaSaldo saldo(@PathVariable UUID identificadorProduto) {
		return RespostaSaldo.aPartirDe(consultarSaldo.executar(identificadorProduto));
	}

	@PostMapping("/movimentacoes")
	@ResponseStatus(HttpStatus.CREATED)
	RespostaMovimentacao movimentar(
			@PathVariable UUID identificadorProduto,
			@RequestHeader(CABECALHO_IDEMPOTENCIA) String chaveIdempotencia,
			@RequestBody @Valid RequisicaoRegistrarMovimentacao requisicao) {
		ComandoRegistrarMovimentacao comando = new ComandoRegistrarMovimentacao(
				chaveIdempotencia,
				identificadorProduto,
				requisicao.tipo(),
				requisicao.quantidade(),
				requisicao.observacao());
		return RespostaMovimentacao.aPartirDe(registrarMovimentacao.executar(comando));
	}

}
