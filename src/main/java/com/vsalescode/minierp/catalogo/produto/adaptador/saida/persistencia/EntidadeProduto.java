package com.vsalescode.minierp.catalogo.produto.adaptador.saida.persistencia;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "produto")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
class EntidadeProduto {

	@Id
	private UUID identificador;

	private String sku;

	private String nome;

	@Column(precision = 12, scale = 2)
	private BigDecimal precoVenda;

	private UUID identificadorCategoria;

	private boolean ativo;

	private Instant criadoEm;

	private Instant atualizadoEm;

	@Version
	private Long versao;

	EntidadeProduto(UUID identificador) {
		this.identificador = identificador;
	}

}
