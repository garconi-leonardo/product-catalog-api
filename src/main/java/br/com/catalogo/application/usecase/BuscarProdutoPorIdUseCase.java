package br.com.catalogo.application.usecase;

import br.com.catalogo.application.dto.ProdutoResponse;
import br.com.catalogo.domain.exception.ProdutoNaoEncontradoException;
import br.com.catalogo.domain.repository.ProdutoRepository;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class BuscarProdutoPorIdUseCase {

    private final ProdutoRepository produtoRepository;

    public BuscarProdutoPorIdUseCase(ProdutoRepository produtoRepository) {
        this.produtoRepository = produtoRepository;
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "produtos", key = "#id")
    public ProdutoResponse executar(UUID id) {
        return produtoRepository.buscarPorId(id)
                .map(ProdutoResponse::de)
                .orElseThrow(() -> new ProdutoNaoEncontradoException(id));
    }
}
