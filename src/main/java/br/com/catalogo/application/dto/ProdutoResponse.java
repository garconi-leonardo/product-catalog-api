package br.com.catalogo.application.dto;

import br.com.catalogo.domain.model.Produto;

import java.math.BigDecimal;
import java.util.UUID;

public record ProdutoResponse(
        UUID id,
        String nome,
        BigDecimal preco,
        String moeda,
        String unidadeManutencaoEstoque,
        boolean ativo
) {

    public static ProdutoResponse de(Produto produto) {
        return new ProdutoResponse(
                produto.getId(),
                produto.getNome(),
                produto.getPreco().valor(),
                produto.getPreco().moeda(),
                produto.getUnidadeManutencaoEstoque().codigo(),
                produto.isAtivo()
        );
    }
}
