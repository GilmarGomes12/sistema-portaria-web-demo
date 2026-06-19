package com.ghg.Portaria.domain.prestador;

import com.ghg.Portaria.domain.prestador.dto.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.OffsetDateTime;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Tag(name = "Prestadores", description = "Gestão de perfis de prestadores e registros de entrada/saída")
public class PrestadorController {

    private final PrestadorService prestadorService;

    // ── Perfis de Prestador ──────────────────────────────────────────────────

    @GetMapping("/perfis-prestador")
    @Operation(summary = "Lista perfis de prestadores. Parâmetro ?termo= filtra por nome, empresa ou RG.")
    public ResponseEntity<Page<PerfilPrestadorResponse>> listarPerfis(
            @RequestParam(required = false) String termo,
            @PageableDefault(size = 20, sort = "nomePrestador") Pageable pageable) {
        return ResponseEntity.ok(prestadorService.listarPerfis(termo, pageable));
    }

    @PostMapping("/perfis-prestador")
    @PreAuthorize("hasAnyRole('ADMIN','SINDICO','SUBSINDICO','PORTEIRO','ZELADOR')")
    @Operation(summary = "Cria um novo perfil de prestador")
    public ResponseEntity<PerfilPrestadorResponse> criarPerfil(
            @Valid @RequestBody PerfilPrestadorRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(prestadorService.criarPerfil(request));
    }

    @PutMapping("/perfis-prestador/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','SINDICO','SUBSINDICO','PORTEIRO','ZELADOR')")
    @Operation(summary = "Atualiza dados de um perfil de prestador")
    public ResponseEntity<PerfilPrestadorResponse> atualizarPerfil(
            @PathVariable Long id,
            @Valid @RequestBody PerfilPrestadorRequest request) {
        return ResponseEntity.ok(prestadorService.atualizarPerfil(id, request));
    }

    @PatchMapping("/perfis-prestador/{id}/desativar")
    @PreAuthorize("hasAnyRole('ADMIN','SINDICO')")
    @Operation(summary = "Desativa perfil sem exclusão (soft-disable)")
    public ResponseEntity<PerfilPrestadorResponse> desativarPerfil(@PathVariable Long id) {
        return ResponseEntity.ok(prestadorService.desativarPerfil(id));
    }

    // ── Registros de Visita / Prestador ──────────────────────────────────────

    @GetMapping("/prestadores")
    @Operation(summary = "Lista registros de prestadores com filtros opcionais.")
    public ResponseEntity<Page<PrestadorResumoResponse>> listar(
            @RequestParam(required = false) String termo,
            @RequestParam(required = false) CategoriaPrestador categoria,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime inicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime fim,
            @PageableDefault(size = 20, sort = "dataHoraEntrada", direction = Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(
                prestadorService.listar(termo, categoria, inicio, fim, pageable));
    }

    @GetMapping("/prestadores/{id}")
    @Operation(summary = "Retorna dados completos de um registro de prestador")
    public ResponseEntity<PrestadorResponse> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(prestadorService.buscarPorId(id));
    }

    @PostMapping("/prestadores")
    @PreAuthorize("hasAnyRole('ADMIN','SINDICO','SUBSINDICO','PORTEIRO','ZELADOR')")
    @Operation(summary = "Registra a entrada de um prestador de serviço")
    public ResponseEntity<PrestadorResponse> registrarEntrada(
            @Valid @RequestBody PrestadorRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(prestadorService.registrarEntrada(request));
    }

    @PatchMapping("/prestadores/{id}/saida")
    @PreAuthorize("hasAnyRole('ADMIN','SINDICO','SUBSINDICO','PORTEIRO','ZELADOR')")
    @Operation(summary = "Registra a saída de um prestador")
    public ResponseEntity<PrestadorResponse> registrarSaida(@PathVariable Long id) {
        return ResponseEntity.ok(prestadorService.registrarSaida(id));
    }

    @PutMapping("/prestadores/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','SINDICO','SUBSINDICO','PORTEIRO','ZELADOR')")
    @Operation(summary = "Atualiza dados de um registro de prestador")
    public ResponseEntity<PrestadorResponse> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody PrestadorRequest request) {
        return ResponseEntity.ok(prestadorService.atualizar(id, request));
    }

    /**
     * Exclusão restrita: ADMIN, SINDICO, PORTEIRO, ZELADOR.
     * SUBSINDICO não possui permissão conforme regra de negócio.
     */
    @DeleteMapping("/prestadores/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','SINDICO','PORTEIRO','ZELADOR')")
    @Operation(summary = "Exclui um registro de prestador (restrito: sem SUBSINDICO)")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        prestadorService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
