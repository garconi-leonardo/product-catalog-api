package br.com.catalogo.domain.repository;

import br.com.catalogo.domain.model.Produto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;
import java.util.UUID;

public interface ProdutoRepository {

    Produto salvar(Produto produto);

    Optional<Produto> buscarPorId(UUID id);

    Page<Produto> listarTodos(Pageable pageable);

    void deletar(UUID id);
}

