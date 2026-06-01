package com.desafio.cupom.controller;

import com.desafio.cupom.dto.AtualizarCupomRequisicao;
import com.desafio.cupom.dto.CriarCupomRequisicao;
import com.desafio.cupom.dto.RespostaCupom;
import com.desafio.cupom.service.CupomService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/cupons")
@Tag(name = "Cupons", description = "Endpoints para gerenciamento de cupons")
public class CupomController {

    private final CupomService cupomService;

    public CupomController(CupomService cupomService) {
        this.cupomService = cupomService;
    }

    @PostMapping
    @Operation(summary = "Criar cupom")
    public ResponseEntity<RespostaCupom> criar(@Valid @RequestBody CriarCupomRequisicao requisicao) {
        RespostaCupom resposta = cupomService.criar(requisicao);
        URI localizacao = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(resposta.id())
                .toUri();

        return ResponseEntity.created(localizacao).body(resposta);
    }

    @GetMapping
    @Operation(summary = "Listar cupons ativos")
    public ResponseEntity<List<RespostaCupom>> buscarTodos() {
        return ResponseEntity.ok(cupomService.buscarTodos());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar cupom ativo por id")
    public ResponseEntity<RespostaCupom> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(cupomService.buscarPorId(id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar cupom ativo")
    public ResponseEntity<RespostaCupom> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody AtualizarCupomRequisicao requisicao
    ) {
        return ResponseEntity.ok(cupomService.atualizar(id, requisicao));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Excluir cupom de forma logica")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        cupomService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
