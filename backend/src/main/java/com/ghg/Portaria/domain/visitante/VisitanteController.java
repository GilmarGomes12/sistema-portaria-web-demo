package com.ghg.Portaria.domain.visitante;

import com.ghg.Portaria.domain.visitante.dto.*;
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
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Tag(name = "Visitantes", description = "Gestão de perfis de visitantes e registro de visitas")
public class VisitanteController {

    private final VisitanteService visitanteService;

    // ── Perfis de Visitante ──────────────────────────────────────────────────

    /**
     * Lista perfis de visitantes.
     * Acessível a todos os perfis autenticados.
     */
    @GetMapping("/perfis-visitante")
    @Operation(summary = "Lista perfis de visitantes. Parâmetro ?termo= filtra por nome ou RG.")
    public ResponseEntity<Page<PerfilVisitanteResponse>> listarPerfis(
            @RequestParam(required = false) String termo,
            @PageableDefault(size = 20, sort = "nome") Pageable pageable) {
        return ResponseEntity.ok(visitanteService.listarPerfis(termo, pageable));
    }

    /**
     * Cria perfil de visitante.
     * Porteiros e acima podem cadastrar visitantes.
     */
    @PostMapping("/perfis-visitante")
    @PreAuthorize("hasAnyRole('ADMIN','SINDICO','SUBSINDICO','PORTEIRO','ZELADOR')")
    @Operation(summary = "Cria um novo perfil de visitante")
    public ResponseEntity<PerfilVisitanteResponse> criarPerfil(
            @Valid @RequestBody PerfilVisitanteRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(visitanteService.criarPerfil(request));
    }

    /**
     * Atualiza perfil de visitante.
     */
    @PutMapping("/perfis-visitante/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','SINDICO','SUBSINDICO','PORTEIRO','ZELADOR')")
    @Operation(summary = "Atualiza dados de um perfil de visitante")
    public ResponseEntity<PerfilVisitanteResponse> atualizarPerfil(
            @PathVariable Long id,
            @Valid @RequestBody PerfilVisitanteRequest request) {
        return ResponseEntity.ok(visitanteService.atualizarPerfil(id, request));
    }

    // ── Visitas ──────────────────────────────────────────────────────────────

    /**
     * Lista visitas com paginação e busca.
     */
    @GetMapping("/visitas")
    @Operation(summary = "Lista visitas. Parâmetro ?termo= filtra por nome do visitante ou código.")
    public ResponseEntity<Page<VisitaResumoResponse>> listarVisitas(
            @RequestParam(required = false) String termo,
            @PageableDefault(size = 20, sort = "dataVisita,horaEntrada", direction = org.springframework.data.domain.Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(visitanteService.listarVisitas(termo, pageable));
    }

    /**
     * Busca visita completa por ID.
     */
    @GetMapping("/visitas/{id}")
    @Operation(summary = "Retorna dados completos de uma visita")
    public ResponseEntity<VisitaResponse> buscarVisita(@PathVariable Long id) {
        return ResponseEntity.ok(visitanteService.buscarVisitaPorId(id));
    }

    /**
     * Busca visita por código UUID.
     */
    @GetMapping("/visitas/codigo/{codigo}")
    @Operation(summary = "Busca visita pelo código único")
    public ResponseEntity<VisitaResponse> buscarPorCodigo(@PathVariable String codigo) {
        return ResponseEntity.ok(visitanteService.buscarVisitaPorCodigo(codigo));
    }

    /**
     * Registra entrada de visitante.
     * Todos os perfis operacionais podem registrar.
     */
    @PostMapping("/visitas")
    @PreAuthorize("hasAnyRole('ADMIN','SINDICO','SUBSINDICO','PORTEIRO','ZELADOR')")
    @Operation(summary = "Registra a entrada de um visitante")
    public ResponseEntity<VisitaResponse> registrarEntrada(
            @Valid @RequestBody VisitaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(visitanteService.registrarEntrada(request));
    }

    /**
     * Registra saída do visitante.
     */
    @PatchMapping("/visitas/{id}/saida")
    @PreAuthorize("hasAnyRole('ADMIN','SINDICO','SUBSINDICO','PORTEIRO','ZELADOR')")
    @Operation(summary = "Registra a saída de um visitante")
    public ResponseEntity<VisitaResponse> registrarSaida(@PathVariable Long id) {
        return ResponseEntity.ok(visitanteService.registrarSaida(id));
    }

    /**
     * Atualiza dados de uma visita.
     */
    @PutMapping("/visitas/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','SINDICO','SUBSINDICO','PORTEIRO','ZELADOR')")
    @Operation(summary = "Atualiza dados de uma visita")
    public ResponseEntity<VisitaResponse> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody VisitaRequest request) {
        return ResponseEntity.ok(visitanteService.atualizar(id, request));
    }

    /**
     * Exclui uma visita.
     * Restrito a perfis com permissão: ADMIN, SINDICO, PORTEIRO, ZELADOR.
     * SUBSINDICO não possui permissão de exclusão conforme regra de negócio.
     */
    @DeleteMapping("/visitas/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','SINDICO','PORTEIRO','ZELADOR')")
    @Operation(summary = "Exclui uma visita (restrito: sem SUBSINDICO)")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        visitanteService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
