package br.com.catalogo.application.usecase;

import br.com.catalogo.application.dto.ProdutoResponse;
import br.com.catalogo.domain.exception.ProdutoNaoEncontradoException;
import br.com.catalogo.domain.model.Preco;
import br.com.catalogo.domain.model.Produto;
import br.com.catalogo.domain.repository.ProdutoRepository;
import br.com.catalogo.infrastructure.messaging.RabbitMQPublisher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
public class AtualizarPrecoProdutoUseCase {

    private static final Logger log = LoggerFactory.getLogger(AtualizarPrecoProdutoUseCase.class);

    private final ProdutoRepository produtoRepository;
    private final RabbitMQPublisher publisher;

    public AtualizarPrecoProdutoUseCase(ProdutoRepository produtoRepository, RabbitMQPublisher publisher) {
        this.produtoRepository = produtoRepository;
        this.publisher = publisher;
    }

    @Transactional
    @CacheEvict(value = "produtos", key = "#id")
    public ProdutoResponse executar(UUID id, BigDecimal novoValor, String moeda) {
        Produto produto = produtoRepository.buscarPorId(id)
                .orElseThrow(() -> new ProdutoNaoEncontradoException(id));

        produto.atualizarPreco(new Preco(novoValor, moeda));

        ProdutoResponse response = ProdutoResponse.de(produtoRepository.salvar(produto));
        publisher.publicarPrecoAtualizado(response);

        log.info("Preço do produto {} atualizado para {} {}", id, response.preco(), response.moeda());
        return response;
    }
}
