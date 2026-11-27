package br.com.catalogo.domain.model;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class UnidadeManutencaoEstoqueTest {

    @ParameterizedTest
    @ValueSource(strings = {"SKU-001", "ABC123", "X"})
    void deveAceitarCodigosValidos(String codigo) {
        assertThat(new UnidadeManutencaoEstoque(codigo).codigo()).isEqualTo(codigo);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "sku-001", "SKU 001", "SKU_001"})
    void deveRejeitarCodigosInvalidos(String codigo) {
        assertThatThrownBy(() -> new UnidadeManutencaoEstoque(codigo))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
