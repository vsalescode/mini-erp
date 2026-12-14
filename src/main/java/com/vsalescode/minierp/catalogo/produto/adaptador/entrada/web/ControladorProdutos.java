package com.vsalescode.minierp.catalogo.produto.adaptador.entrada.web;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.vsalescode.minierp.catalogo.produto.aplicacao.ExcecaoProdutoNaoEncontrado;
import com.vsalescode.minierp.catalogo.produto.aplicacao.porta.entrada.BuscarProdutoCasoDeUso;
import com.vsalescode.minierp.catalogo.produto.aplicacao.porta.entrada.ComandoCriarProduto;
import com.vsalescode.minierp.catalogo.produto.aplicacao.porta.entrada.ConsultaProdutos;
import com.vsalescode.minierp.catalogo.produto.aplicacao.porta.entrada.CriarProdutoCasoDeUso;
import com.vsalescode.minierp.catalogo.produto.aplicacao.porta.entrada.ListarProdutosCasoDeUso;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

@Tag(name = "Produtos", description = "Produtos do catálogo")
@RestController
@RequestMapping("/api/produtos")
@RequiredArgsConstructor
class ControladorProdutos {

	private final CriarProdutoCasoDeUso criarProduto;
	private final BuscarProdutoCasoDeUso buscarProduto;
	private final ListarProdutosCasoDeUso listarProdutos;

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	@Operation(summary = "Cria um produto numa categoria ativa")
	RespostaProduto criar(@RequestBody @Valid RequisicaoCriarProduto requisicao) {
		ComandoCriarProduto comando = new ComandoCriarProduto(
				requisicao.sku(),
				requisicao.nome(),
				requisicao.precoVenda(),
				requisicao.identificadorCategoria());
		return RespostaProduto.aPartirDe(criarProduto.executar(comando));
	}

	@GetMapping("/{identificador}")
	@Operation(summary = "Busca um produto")
	RespostaProduto buscar(@PathVariable UUID identificador) {
		return buscarProduto.executar(identificador)
				.map(RespostaProduto::aPartirDe)
				.orElseThrow(() -> new ExcecaoProdutoNaoEncontrado("Produto não encontrado"));
	}

	@GetMapping
	@Operation(summary = "Lista produtos por nome, SKU e categoria")
	RespostaPaginaProdutos listar(
			@RequestParam(required = false) String nome,
			@RequestParam(required = false) String sku,
			@RequestParam(required = false) UUID identificadorCategoria,
			@RequestParam(defaultValue = "0") int pagina,
			@RequestParam(defaultValue = "20") int tamanho) {
		ConsultaProdutos consulta = new ConsultaProdutos(nome, sku, identificadorCategoria, pagina, tamanho);
		return RespostaPaginaProdutos.aPartirDe(listarProdutos.executar(consulta));
	}

}
