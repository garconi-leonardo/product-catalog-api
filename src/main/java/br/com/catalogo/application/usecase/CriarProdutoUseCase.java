package br.com.catalogo.application.usecase;

import br.com.catalogo.application.dto.ProdutoRequest;
import br.com.catalogo.application.dto.ProdutoResponse;
import br.com.catalogo.domain.model.Preco;
import br.com.catalogo.domain.model.Produto;
import br.com.catalogo.domain.model.UnidadeManutencaoEstoque;
import br.com.catalogo.domain.repository.ProdutoRepository;
import br.com.catalogo.infrastructure.messaging.RabbitMQPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class CriarProdutoUseCase {

    private final ProdutoRepository produtoRepository;
    private final RabbitMQPublisher publisher;

    public CriarProdutoUseCase(ProdutoRepository produtoRepository, RabbitMQPublisher publisher) {
        this.produtoRepository = produtoRepository;
        this.publisher = publisher;
    }

    @Transactional
    public ProdutoResponse executar(ProdutoRequest request) {
        Produto novoProduto = new Produto(
                UUID.randomUUID(),
                request.nome(),
                request.descricao(),
                new Preco(request.preco(), request.moeda()),
                new UnidadeManutencaoEstoque(request.unidadeManutencaoEstoque()),
                null,
                null,
                true
        );

        ProdutoResponse response = ProdutoResponse.de(produtoRepository.salvar(novoProduto));
        publisher.publicarProdutoCriado(response);
        return response;
    }
}
