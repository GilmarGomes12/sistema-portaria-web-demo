package com.ghg.Portaria.domain.morador;

import com.ghg.Portaria.domain.morador.dto.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/moradores")
@RequiredArgsConstructor
@Tag(name = "Moradores", description = "Cadastro e gestão de moradores do condomínio")
public class MoradorController {

    private final MoradorService moradorService;

    /**
     * Lista e busca moradores ativos.
     * Acessível a todos os perfis autenticados (porteiros precisam consultar moradores).
     */
    @GetMapping
    @Operation(summary = "Lista moradores ativos com paginação. Parâmetro ?termo= filtra por nome, bloco ou apto.")
    public ResponseEntity<Page<MoradorResumoResponse>> listar(
            @RequestParam(required = false) String termo,
            @PageableDefault(size = 20, sort = "nome") Pageable pageable) {
        return ResponseEntity.ok(moradorService.listar(termo, pageable));
    }

    /**
     * Busca morador completo por ID.
     */
    @GetMapping("/{id}")
    @Operation(summary = "Retorna dados completos de um morador")
    public ResponseEntity<MoradorResponse> buscar(@PathVariable Long id) {
        return ResponseEntity.ok(moradorService.buscarPorId(id));
    }

    /**
     * Busca o morador ativo de uma unidade específica.
     * Usado para auto-preenchimento de telefone no registro de encomendas.
     */
    @GetMapping("/unidade")
    @Operation(summary = "Busca o morador ativo de uma unidade (bloco + apartamento)")
    public ResponseEntity<MoradorResponse> buscarPorUnidade(
            @RequestParam String bloco,
            @RequestParam String apartamento) {
        return moradorService.buscarPorUnidade(bloco, apartamento)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Cria novo morador.
     * Restrito a perfis com responsabilidade administrativa.
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','SINDICO','SUBSINDICO')")
    @Operation(summary = "Cria um novo morador")
    public ResponseEntity<MoradorResponse> criar(@Valid @RequestBody MoradorRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(moradorService.criar(request));
    }

    /**
     * Atualiza morador existente.
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','SINDICO','SUBSINDICO')")
    @Operation(summary = "Atualiza dados de um morador")
    public ResponseEntity<MoradorResponse> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody MoradorRequest request) {
        return ResponseEntity.ok(moradorService.atualizar(id, request));
    }

    /**
     * Desativa (soft-delete) um morador.
     * Restrito a administradores e síndico.
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','SINDICO')")
    @Operation(summary = "Desativa (soft-delete) um morador")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        moradorService.excluir(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/ex-moradores")
    @PreAuthorize("hasAnyRole('ADMIN','SINDICO','SUBSINDICO')")
    @Operation(summary = "Lista ex-moradores (inativos) com paginação. Parâmetro ?termo= filtra por nome, bloco ou apto.")
    public ResponseEntity<Page<ExMoradorResumoResponse>> listarExMoradores(
            @RequestParam(required = false) String termo,
            @PageableDefault(size = 20, sort = "nome") Pageable pageable) {
        return ResponseEntity.ok(moradorService.listarExMoradores(termo, pageable));
    }

    @PatchMapping("/{id}/reativar")
    @PreAuthorize("hasAnyRole('ADMIN','SINDICO')")
    @Operation(summary = "Reativa um ex-morador")
    public ResponseEntity<MoradorResponse> reativar(@PathVariable Long id) {
        return ResponseEntity.ok(moradorService.reativar(id));
    }
}
