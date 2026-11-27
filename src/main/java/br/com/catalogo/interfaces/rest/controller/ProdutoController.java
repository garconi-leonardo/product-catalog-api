package br.com.catalogo.interfaces.rest.controller;

import br.com.catalogo.application.dto.ProdutoRequest;
import br.com.catalogo.application.dto.ProdutoResponse;
import br.com.catalogo.application.usecase.AtualizarPrecoProdutoUseCase;
import br.com.catalogo.application.usecase.BuscarProdutoPorIdUseCase;
import br.com.catalogo.application.usecase.CriarProdutoUseCase;
import br.com.catalogo.application.usecase.InativarProdutoUseCase;
import br.com.catalogo.application.usecase.ListarProdutosUseCase;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.math.BigDecimal;
import java.net.URI;
import java.util.UUID;

@Validated
@RestController
@RequestMapping("/v1/produtos")
public class ProdutoController {

    private final CriarProdutoUseCase criarProdutoUseCase;
    private final BuscarProdutoPorIdUseCase buscarProdutoPorIdUseCase;
    private final AtualizarPrecoProdutoUseCase atualizarPrecoProdutoUseCase;
    private final InativarProdutoUseCase inativarProdutoUseCase;
    private final ListarProdutosUseCase listarProdutosUseCase;

    public ProdutoController(CriarProdutoUseCase criarProdutoUseCase,
                             BuscarProdutoPorIdUseCase buscarProdutoPorIdUseCase,
                             AtualizarPrecoProdutoUseCase atualizarPrecoProdutoUseCase,
                             InativarProdutoUseCase inativarProdutoUseCase,
                             ListarProdutosUseCase listarProdutosUseCase) {
        this.criarProdutoUseCase = criarProdutoUseCase;
        this.buscarProdutoPorIdUseCase = buscarProdutoPorIdUseCase;
        this.atualizarPrecoProdutoUseCase = atualizarPrecoProdutoUseCase;
        this.inativarProdutoUseCase = inativarProdutoUseCase;
        this.listarProdutosUseCase = listarProdutosUseCase;
    }

    @PostMapping
    public ResponseEntity<ProdutoResponse> criar(@RequestBody @Valid ProdutoRequest request) {
        ProdutoResponse response = criarProdutoUseCase.executar(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(response.id())
                .toUri();
        return ResponseEntity.created(location).body(response);
    }

    @GetMapping("/{id}")
    public ProdutoResponse buscarPorId(@PathVariable UUID id) {
        return buscarProdutoPorIdUseCase.executar(id);
    }

    @GetMapping
    public Page<ProdutoResponse> listar(@PageableDefault(size = 10, sort = "nome") Pageable pageable) {
        return listarProdutosUseCase.executar(pageable);
    }

    @PatchMapping("/{id}/preco")
    public ProdutoResponse atualizarPreco(@PathVariable UUID id,
                                          @RequestParam @DecimalMin("0.00") BigDecimal valor,
                                          @RequestParam(defaultValue = "BRL") String moeda) {
        return atualizarPrecoProdutoUseCase.executar(id, valor, moeda);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void inativar(@PathVariable UUID id) {
        inativarProdutoUseCase.executar(id);
    }
}
