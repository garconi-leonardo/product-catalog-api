package br.com.catalogo.application.usecase;

import br.com.catalogo.application.dto.ProdutoResponse;
import br.com.catalogo.domain.exception.ProdutoNaoEncontradoException;
import br.com.catalogo.domain.model.Preco;
import br.com.catalogo.domain.model.Produto;
import br.com.catalogo.domain.model.UnidadeManutencaoEstoque;
import br.com.catalogo.domain.repository.ProdutoRepository;
import br.com.catalogo.infrastructure.messaging.RabbitMQPublisher;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AtualizarPrecoProdutoUseCaseTest {

    @Mock
    private ProdutoRepository produtoRepository;

    @Mock
    private RabbitMQPublisher publisher;

    @InjectMocks
    private AtualizarPrecoProdutoUseCase useCase;

    @Test
    void deveAtualizarOPrecoEPublicarOEvento() {
        UUID id = UUID.randomUUID();
        Produto produto = new Produto(id, "Teclado", null, new Preco(new BigDecimal("100.00"), "BRL"),
                new UnidadeManutencaoEstoque("TEC-01"), null, null, true);
        when(produtoRepository.buscarPorId(id)).thenReturn(Optional.of(produto));
        when(produtoRepository.salvar(any(Produto.class))).thenAnswer(invocacao -> invocacao.getArgument(0));

        ProdutoResponse response = useCase.executar(id, new BigDecimal("89.90"), "BRL");

        assertThat(response.preco()).isEqualByComparingTo("89.90");
        verify(publisher).publicarPrecoAtualizado(response);
    }

    @Test
    void deveFalharQuandoOProdutoNaoExiste() {
        UUID id = UUID.randomUUID();
        when(produtoRepository.buscarPorId(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.executar(id, BigDecimal.TEN, "BRL"))
                .isInstanceOf(ProdutoNaoEncontradoException.class);
        verifyNoInteractions(publisher);
    }
}
