package br.com.catalogo.domain.model;

import br.com.catalogo.domain.exception.PrecoInvalidoException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PrecoTest {

    @Test
    void deveUsarRealComoMoedaPadrao() {
        Preco preco = new Preco(new BigDecimal("10.00"), null);

        assertThat(preco.moeda()).isEqualTo("BRL");
    }

    @Test
    void naoDeveAceitarValorNegativo() {
        assertThatThrownBy(() -> new Preco(new BigDecimal("-0.01"), "BRL"))
                .isInstanceOf(PrecoInvalidoException.class);
    }

    @Test
    void naoDeveAceitarValorNulo() {
        assertThatThrownBy(() -> new Preco(null, "BRL"))
                .isInstanceOf(PrecoInvalidoException.class);
    }
}
