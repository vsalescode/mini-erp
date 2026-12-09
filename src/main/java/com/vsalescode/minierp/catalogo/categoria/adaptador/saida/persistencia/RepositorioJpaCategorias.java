package com.vsalescode.minierp.catalogo.categoria.adaptador.saida.persistencia;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

interface RepositorioJpaCategorias
		extends JpaRepository<EntidadeCategoria, UUID>, JpaSpecificationExecutor<EntidadeCategoria> {
}
