package com.vsalescode.minierp.catalogo.produto.adaptador.saida.persistencia;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

import com.vsalescode.minierp.catalogo.categoria.dominio.IdentificadorCategoria;
import com.vsalescode.minierp.catalogo.produto.aplicacao.ExcecaoSkuDuplicado;
import com.vsalescode.minierp.catalogo.produto.aplicacao.porta.saida.CriteriosPesquisaProdutos;
import com.vsalescode.minierp.catalogo.produto.aplicacao.porta.saida.RepositorioProdutos;
import com.vsalescode.minierp.catalogo.produto.aplicacao.porta.saida.ResultadoPesquisaProdutos;
import com.vsalescode.minierp.catalogo.produto.dominio.IdentificadorProduto;
import com.vsalescode.minierp.catalogo.produto.dominio.Produto;

import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
class AdaptadorPersistenciaProdutos implements RepositorioProdutos {

	private static final String RESTRICAO_SKU_UNICO = "uk_produto_sku";

	private final RepositorioJpaProdutos repositorioJpa;

	@Override
	public void salvar(Produto produto) {
		EntidadeProduto entidade = repositorioJpa.findById(produto.identificador().valor())
				.orElseGet(() -> new EntidadeProduto(produto.identificador().valor()));
		entidade.setSku(produto.sku());
		entidade.setNome(produto.nome());
		entidade.setPrecoVenda(produto.precoVenda());
		entidade.setIdentificadorCategoria(produto.categoria().valor());
		entidade.setAtivo(produto.estaAtivo());
		entidade.setCriadoEm(produto.criadoEm());
		entidade.setAtualizadoEm(produto.atualizadoEm());

		try {
			repositorioJpa.saveAndFlush(entidade);
		} catch (DataIntegrityViolationException excecao) {
			if (violouSkuUnico(excecao)) {
				throw new ExcecaoSkuDuplicado("Já existe um produto com o SKU \"" + produto.sku() + "\"");
			}
			throw excecao;
		}
	}

	private static boolean violouSkuUnico(DataIntegrityViolationException excecao) {
		for (Throwable causa = excecao; causa != null; causa = causa.getCause()) {
			if (causa instanceof ConstraintViolationException violacao
					&& RESTRICAO_SKU_UNICO.equalsIgnoreCase(violacao.getConstraintName())) {
				return true;
			}
		}
		return false;
	}

	@Override
	public Optional<Produto> buscarPorIdentificador(IdentificadorProduto identificador) {
		return repositorioJpa.findById(identificador.valor()).map(AdaptadorPersistenciaProdutos::paraDominio);
	}

	@Override
	public ResultadoPesquisaProdutos pesquisar(CriteriosPesquisaProdutos criterios) {
		// O identificador desempata produtos com o mesmo nome e mantém as páginas estáveis.
		Sort ordenacao = Sort.by(Sort.Order.asc("nome").ignoreCase(), Sort.Order.asc("identificador"));
		PageRequest pagina = PageRequest.of(criterios.pagina(), criterios.tamanho(), ordenacao);
		Page<EntidadeProduto> resultado = repositorioJpa.findAll(filtros(criterios), pagina);
		List<Produto> produtos = resultado.getContent().stream()
				.map(AdaptadorPersistenciaProdutos::paraDominio)
				.toList();

		return new ResultadoPesquisaProdutos(produtos, resultado.getTotalElements());
	}

	private static Specification<EntidadeProduto> filtros(CriteriosPesquisaProdutos criterios) {
		return (raiz, consulta, construtor) -> {
			List<Predicate> predicados = new ArrayList<>();
			if (criterios.nome() != null) {
				String padrao = "%" + escaparCuringas(criterios.nome().toLowerCase(Locale.ROOT)) + "%";
				predicados.add(construtor.like(construtor.lower(raiz.get("nome")), padrao, '\\'));
			}
			if (criterios.sku() != null) {
				predicados.add(construtor.equal(raiz.get("sku"), criterios.sku()));
			}
			if (criterios.identificadorCategoria() != null) {
				predicados.add(construtor.equal(raiz.get("identificadorCategoria"), criterios.identificadorCategoria()));
			}
			return construtor.and(predicados.toArray(Predicate[]::new));
		};
	}

	private static String escaparCuringas(String valor) {
		return valor.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
	}

	private static Produto paraDominio(EntidadeProduto entidade) {
		return Produto.reconstituir(
				new IdentificadorProduto(entidade.getIdentificador()),
				entidade.getSku(),
				entidade.getNome(),
				entidade.getPrecoVenda(),
				new IdentificadorCategoria(entidade.getIdentificadorCategoria()),
				entidade.isAtivo(),
				entidade.getCriadoEm(),
				entidade.getAtualizadoEm());
	}

}
