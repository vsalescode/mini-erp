package com.vsalescode.minierp.vendas.adaptador.entrada.web;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.vsalescode.minierp.vendas.aplicacao.ExcecaoVendaNaoEncontrada;
import com.vsalescode.minierp.vendas.aplicacao.porta.entrada.BuscarVendaCasoDeUso;
import com.vsalescode.minierp.vendas.aplicacao.porta.entrada.ComandoRegistrarVenda;
import com.vsalescode.minierp.vendas.aplicacao.porta.entrada.ListarVendasCasoDeUso;
import com.vsalescode.minierp.vendas.aplicacao.porta.entrada.RegistrarVendaCasoDeUso;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

@Tag(name = "Vendas", description = "Vendas com baixa de estoque")
@RestController
@RequestMapping("/api/vendas")
@RequiredArgsConstructor
class ControladorVendas {

	static final String CABECALHO_IDEMPOTENCIA = "Idempotency-Key";

	private final RegistrarVendaCasoDeUso registrarVenda;
	private final BuscarVendaCasoDeUso buscarVenda;
	private final ListarVendasCasoDeUso listarVendas;

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	@Operation(summary = "Registra uma venda e baixa o estoque (exige Idempotency-Key)")
	RespostaVenda registrar(
			@RequestHeader(CABECALHO_IDEMPOTENCIA) String chaveIdempotencia,
			@RequestBody @Valid RequisicaoRegistrarVenda requisicao) {
		ComandoRegistrarVenda comando = new ComandoRegistrarVenda(
				chaveIdempotencia,
				requisicao.itens().stream()
						.map(item -> new ComandoRegistrarVenda.Item(item.identificadorProduto(), item.quantidade()))
						.toList());
		return RespostaVenda.aPartirDe(registrarVenda.executar(comando));
	}

	@GetMapping("/{identificador}")
	@Operation(summary = "Busca uma venda")
	RespostaVenda buscar(@PathVariable UUID identificador) {
		return buscarVenda.executar(identificador)
				.map(RespostaVenda::aPartirDe)
				.orElseThrow(() -> new ExcecaoVendaNaoEncontrada("Venda não encontrada"));
	}

	@GetMapping
	@Operation(summary = "Lista as vendas mais recentes")
	RespostaPaginaVendas listar(
			@RequestParam(defaultValue = "0") int pagina,
			@RequestParam(defaultValue = "20") int tamanho) {
		return RespostaPaginaVendas.aPartirDe(listarVendas.executar(pagina, tamanho));
	}

}
