package com.vsalescode.minierp.catalogo.categoria.adaptador.entrada.web;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.vsalescode.minierp.catalogo.categoria.aplicacao.CampoOrdenacaoCategoria;
import com.vsalescode.minierp.catalogo.categoria.aplicacao.DirecaoOrdenacao;
import com.vsalescode.minierp.catalogo.categoria.aplicacao.porta.entrada.ComandoCriarCategoria;
import com.vsalescode.minierp.catalogo.categoria.aplicacao.porta.entrada.ConsultaCategorias;
import com.vsalescode.minierp.catalogo.categoria.aplicacao.porta.entrada.CriarCategoriaCasoDeUso;
import com.vsalescode.minierp.catalogo.categoria.aplicacao.porta.entrada.ListarCategoriasCasoDeUso;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/categorias")
@RequiredArgsConstructor
class ControladorCategorias {

	static final String CABECALHO_IDEMPOTENCIA = "Idempotency-Key";

	private final CriarCategoriaCasoDeUso criarCategoria;
	private final ListarCategoriasCasoDeUso listarCategorias;

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	RespostaCategoria criar(
			@RequestHeader(CABECALHO_IDEMPOTENCIA) @Size(max = 255) String chaveIdempotencia,
			@RequestBody @Valid RequisicaoCriarCategoria requisicao) {
		ComandoCriarCategoria comando = new ComandoCriarCategoria(
				chaveIdempotencia,
				requisicao.nome(),
				requisicao.descricao());
		return RespostaCategoria.aPartirDe(criarCategoria.executar(comando));
	}

	@GetMapping
	RespostaPaginaCategorias listar(
			@RequestParam(required = false) String nome,
			@RequestParam(required = false) Boolean ativa,
			@RequestParam(defaultValue = "0") int pagina,
			@RequestParam(defaultValue = "20") int tamanho,
			@RequestParam(required = false) CampoOrdenacaoCategoria ordenarPor,
			@RequestParam(required = false) DirecaoOrdenacao direcao) {
		ConsultaCategorias consulta = new ConsultaCategorias(nome, ativa, pagina, tamanho, ordenarPor, direcao);
		return RespostaPaginaCategorias.aPartirDe(listarCategorias.executar(consulta));
	}

}
