package com.vsalescode.minierp.catalogo.categoria.adaptador.saida.persistencia;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "categoria")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
class EntidadeCategoria {

	@Id
	private UUID identificador;

	private String nome;

	private String descricao;

	private boolean ativa;

	private Instant criadaEm;

	private Instant atualizadaEm;

	@Version
	private Long versao;

	EntidadeCategoria(UUID identificador) {
		this.identificador = identificador;
	}

}
