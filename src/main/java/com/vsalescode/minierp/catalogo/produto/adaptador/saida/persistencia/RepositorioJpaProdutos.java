package com.vsalescode.minierp.catalogo.produto.adaptador.saida.persistencia;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

interface RepositorioJpaProdutos extends JpaRepository<EntidadeProduto, UUID>, JpaSpecificationExecutor<EntidadeProduto> {
}
