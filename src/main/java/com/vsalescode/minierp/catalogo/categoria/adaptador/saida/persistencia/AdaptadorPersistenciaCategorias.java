package com.vsalescode.minierp.catalogo.categoria.adaptador.saida.persistencia;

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

import com.vsalescode.minierp.catalogo.categoria.aplicacao.DirecaoOrdenacao;
import com.vsalescode.minierp.catalogo.categoria.aplicacao.ExcecaoNomeCategoriaDuplicado;
import com.vsalescode.minierp.catalogo.categoria.aplicacao.porta.saida.CriteriosPesquisaCategorias;
import com.vsalescode.minierp.catalogo.categoria.aplicacao.porta.saida.RepositorioCategorias;
import com.vsalescode.minierp.catalogo.categoria.aplicacao.porta.saida.ResultadoPesquisaCategorias;
import com.vsalescode.minierp.catalogo.categoria.dominio.Categoria;
import com.vsalescode.minierp.catalogo.categoria.dominio.IdentificadorCategoria;

import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
class AdaptadorPersistenciaCategorias implements RepositorioCategorias {

	private static final String INDICE_NOME_UNICO = "uk_categoria_nome";

	private final RepositorioJpaCategorias repositorioJpa;

	@Override
	public void salvar(Categoria categoria) {
		EntidadeCategoria entidade = repositorioJpa.findById(categoria.identificador().valor())
				.orElseGet(() -> new EntidadeCategoria(categoria.identificador().valor()));
		entidade.setNome(categoria.nome());
		entidade.setDescricao(categoria.descricao().orElse(null));
		entidade.setAtiva(categoria.estaAtiva());
		entidade.setCriadaEm(categoria.criadaEm());
		entidade.setAtualizadaEm(categoria.atualizadaEm());

		try {
			// O flush grava a linha na hora: o controle de idempotência pode referenciá-la e a
			// violação do nome único aparece aqui, onde dá para traduzi-la.
			repositorioJpa.saveAndFlush(entidade);
		} catch (DataIntegrityViolationException excecao) {
			if (violouNomeUnico(excecao)) {
				throw new ExcecaoNomeCategoriaDuplicado(
						"Já existe uma categoria com o nome \"" + categoria.nome() + "\"");
			}
			throw excecao;
		}
	}

	private static boolean violouNomeUnico(DataIntegrityViolationException excecao) {
		for (Throwable causa = excecao; causa != null; causa = causa.getCause()) {
			if (causa instanceof ConstraintViolationException violacao
					&& INDICE_NOME_UNICO.equalsIgnoreCase(violacao.getConstraintName())) {
				return true;
			}
		}
		return false;
	}

	@Override
	public Optional<Categoria> buscarPorIdentificador(IdentificadorCategoria identificador) {
		return repositorioJpa.findById(identificador.valor()).map(AdaptadorPersistenciaCategorias::paraDominio);
	}

	@Override
	public ResultadoPesquisaCategorias pesquisar(CriteriosPesquisaCategorias criterios) {
		PageRequest pagina = PageRequest.of(criterios.pagina(), criterios.tamanho(), ordenacao(criterios));
		Page<EntidadeCategoria> resultado = repositorioJpa.findAll(filtros(criterios), pagina);
		List<Categoria> categorias = resultado.getContent().stream()
				.map(AdaptadorPersistenciaCategorias::paraDominio)
				.toList();

		return new ResultadoPesquisaCategorias(categorias, resultado.getTotalElements());
	}

	private static Specification<EntidadeCategoria> filtros(CriteriosPesquisaCategorias criterios) {
		return (raiz, consulta, construtor) -> {
			List<Predicate> predicados = new ArrayList<>();
			if (criterios.nome() != null) {
				String padrao = "%" + escaparCuringas(criterios.nome().toLowerCase(Locale.ROOT)) + "%";
				predicados.add(construtor.like(construtor.lower(raiz.get("nome")), padrao, '\\'));
			}
			if (criterios.ativa() != null) {
				predicados.add(construtor.equal(raiz.get("ativa"), criterios.ativa()));
			}
			return construtor.and(predicados.toArray(Predicate[]::new));
		};
	}

	private static String escaparCuringas(String valor) {
		return valor.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
	}

	private static Sort ordenacao(CriteriosPesquisaCategorias criterios) {
		Sort.Direction direcao = criterios.direcao() == DirecaoOrdenacao.DESCENDENTE
				? Sort.Direction.DESC
				: Sort.Direction.ASC;
		Sort.Order principal = switch (criterios.ordenarPor()) {
			case NOME -> new Sort.Order(direcao, "nome").ignoreCase();
			case CRIADA_EM -> new Sort.Order(direcao, "criadaEm");
		};

		// O identificador desempata registros iguais e mantém as páginas estáveis.
		return Sort.by(principal, new Sort.Order(direcao, "identificador"));
	}

	private static Categoria paraDominio(EntidadeCategoria entidade) {
		return Categoria.reconstituir(
				new IdentificadorCategoria(entidade.getIdentificador()),
				entidade.getNome(),
				entidade.getDescricao(),
				entidade.isAtiva(),
				entidade.getCriadaEm(),
				entidade.getAtualizadaEm());
	}

}
