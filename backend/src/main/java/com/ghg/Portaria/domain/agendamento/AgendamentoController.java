package com.ghg.Portaria.domain.agendamento;

import com.ghg.Portaria.domain.agendamento.dto.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@Tag(name = "Agendamentos", description = "Reserva de espaços comuns do condomínio")
public class AgendamentoController {

    private final AgendamentoService agendamentoService;

    // ── Agendamentos ──────────────────────────────────────────────────────────

    /**
     * Lista agendamentos paginados. Aceita filtro por termo de busca OU por data da reserva.
     */
    @GetMapping("/api/v1/agendamentos")
    @Operation(summary = "Lista agendamentos. ?termo= para busca, ?data=YYYY-MM-DD para filtrar por data.")
    public ResponseEntity<Page<AgendamentoResumoResponse>> listar(
            @RequestParam(required = false) String termo,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data,
            @PageableDefault(size = 20, sort = "dataReserva", direction = Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(agendamentoService.listar(termo, data, pageable));
    }

    /**
     * Retorna dados completos de um agendamento.
     */
    @GetMapping("/api/v1/agendamentos/{id}")
    @Operation(summary = "Retorna dados completos de um agendamento")
    public ResponseEntity<AgendamentoResponse> buscar(@PathVariable Long id) {
        return ResponseEntity.ok(agendamentoService.buscarPorId(id));
    }

    /**
     * Registra novo agendamento. Código UUID de 8 chars gerado automaticamente.
     * Verifica conflito de local+data+período (409 se ocupado).
     */
    @PostMapping("/api/v1/agendamentos")
    @PreAuthorize("hasAnyRole('ADMIN','SINDICO','SUBSINDICO','PORTEIRO','ZELADOR')")
    @Operation(summary = "Registra novo agendamento. Retorna 409 se local/data/período já ocupado.")
    public ResponseEntity<AgendamentoResponse> registrar(@Valid @RequestBody AgendamentoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(agendamentoService.registrar(request));
    }

    /**
     * Atualiza um agendamento existente.
     * Verifica conflito excluindo o próprio registro.
     */
    @PutMapping("/api/v1/agendamentos/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','SINDICO','SUBSINDICO','PORTEIRO','ZELADOR')")
    @Operation(summary = "Atualiza dados de um agendamento")
    public ResponseEntity<AgendamentoResponse> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody AgendamentoRequest request) {
        return ResponseEntity.ok(agendamentoService.atualizar(id, request));
    }

    /**
     * Exclui um agendamento. Restrito a ADMIN e SINDICO.
     */
    @DeleteMapping("/api/v1/agendamentos/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','SINDICO')")
    @Operation(summary = "Exclui um agendamento. Restrito a ADMIN e SINDICO.")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        agendamentoService.excluir(id);
        return ResponseEntity.noContent().build();
    }

    // ── Notificações WhatsApp ─────────────────────────────────────────────────

    /**
     * Gera link WhatsApp com o Termo de Responsabilidade para o morador.
     */
    @GetMapping("/api/v1/agendamentos/{id}/notificar/termo")
    @PreAuthorize("hasAnyRole('ADMIN','SINDICO','SUBSINDICO','PORTEIRO','ZELADOR')")
    @Operation(summary = "Gera link wa.me com Termo de Responsabilidade. Retorna 422 se sem telefone.")
    public ResponseEntity<Map<String, String>> notificarTermo(@PathVariable Long id) {
        return ResponseEntity.ok(Map.of("url", agendamentoService.gerarLinkTermo(id)));
    }

    /**
     * Gera link WhatsApp para solicitar lista de convidados.
     */
    @GetMapping("/api/v1/agendamentos/{id}/notificar/lista")
    @PreAuthorize("hasAnyRole('ADMIN','SINDICO','SUBSINDICO','PORTEIRO','ZELADOR')")
    @Operation(summary = "Gera link wa.me para solicitar lista de convidados.")
    public ResponseEntity<Map<String, String>> notificarLista(@PathVariable Long id) {
        return ResponseEntity.ok(Map.of("url", agendamentoService.gerarLinkSolicitarLista(id)));
    }

    /**
     * Gera link WhatsApp com o Regulamento do espaço.
     */
    @GetMapping("/api/v1/agendamentos/{id}/notificar/regulamento")
    @PreAuthorize("hasAnyRole('ADMIN','SINDICO','SUBSINDICO','PORTEIRO','ZELADOR')")
    @Operation(summary = "Gera link wa.me com Regulamento do espaço.")
    public ResponseEntity<Map<String, String>> notificarRegulamento(@PathVariable Long id) {
        return ResponseEntity.ok(Map.of("url", agendamentoService.gerarLinkRegulamento(id)));
    }

    // ── Documentos (Termo / Regulamento PDF) ──────────────────────────────────

    /**
     * Faz upload de PDF do Termo de Responsabilidade ou Regulamento.
     * Desativa a versão anterior automaticamente.
     * Restrito a ADMIN e SINDICO.
     */
    @PostMapping(value = "/api/v1/documentos-agendamento", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('ADMIN','SINDICO')")
    @Operation(summary = "Upload de PDF (Termo ou Regulamento). Versão anterior desativada automaticamente.")
    public ResponseEntity<DocumentoAgendamentoResponse> uploadDocumento(
            @RequestParam("tipo") TipoDocumentoAgendamento tipo,
            @RequestParam("arquivo") MultipartFile arquivo,
            @AuthenticationPrincipal UserDetails usuario) {
        String nomeUsuario = usuario != null ? usuario.getUsername() : "sistema";
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(agendamentoService.salvarDocumento(tipo, arquivo, nomeUsuario));
    }

    /**
     * Retorna metadados do documento ativo (Termo ou Regulamento).
     */
    @GetMapping("/api/v1/documentos-agendamento")
    @Operation(summary = "Retorna metadados do documento ativo. ?tipo=TERMO_RESPONSABILIDADE ou REGULAMENTO")
    public ResponseEntity<DocumentoAgendamentoResponse> getDocumento(
            @RequestParam TipoDocumentoAgendamento tipo) {
        return ResponseEntity.ok(agendamentoService.buscarDocumentoAtivo(tipo));
    }

    /**
     * Download do conteúdo PDF do documento ativo.
     * Restrito a ADMIN e SINDICO.
     */
    @GetMapping("/api/v1/documentos-agendamento/download")
    @PreAuthorize("hasAnyRole('ADMIN','SINDICO')")
    @Operation(summary = "Download do PDF ativo. Restrito a ADMIN e SINDICO.")
    public ResponseEntity<byte[]> downloadDocumento(@RequestParam TipoDocumentoAgendamento tipo) {
        DocumentoAgendamento doc = agendamentoService.buscarConteudoDocumento(tipo);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + doc.getNomeArquivo() + "\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(doc.getConteudoPdf());
    }
}
