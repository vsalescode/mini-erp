package com.vsalescode.minierp.catalogo.produto.aplicacao.porta.entrada;

import java.math.BigDecimal;
import java.util.UUID;

public record ComandoCriarProduto(String sku, String nome, BigDecimal precoVenda, UUID identificadorCategoria) {
}
