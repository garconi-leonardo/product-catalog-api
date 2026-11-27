package br.com.catalogo.application.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.UUID;

public record ProdutoRequest(
        @NotBlank @Size(max = 255) String nome,
        String descricao,
        @NotNull @DecimalMin("0.00") BigDecimal preco,
        @Size(min = 3, max = 3) String moeda,
        @NotBlank @Pattern(regexp = "^[A-Z0-9-]+$") String unidadeManutencaoEstoque,
        UUID categoriaId
) {
}
