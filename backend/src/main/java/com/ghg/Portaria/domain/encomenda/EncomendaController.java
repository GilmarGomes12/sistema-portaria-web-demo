package com.ghg.Portaria.domain.encomenda;

import com.ghg.Portaria.domain.encomenda.dto.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/encomendas")
@RequiredArgsConstructor
@Tag(name = "Encomendas", description = "Controle de recebimento e retirada de encomendas")
public class EncomendaController {

    private final EncomendaService encomendaService;

    /**
     * Lista encomendas.
     * Padrão: somente pendentes (não retiradas).
     * Busca por nome do destinatário ou protocolo ignora o filtro de pendentes.
     */
    @GetMapping
    @Operation(summary = "Lista encomendas. ?pendentes=true (padrão) | ?termo= para buscar por nome ou protocolo.")
    public ResponseEntity<Page<EncomendaResumoResponse>> listar(
            @RequestParam(required = false) String termo,
            @RequestParam(defaultValue = "true") boolean pendentes,
            @PageableDefault(size = 20, sort = "dataHoraRecebimento", direction = Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(encomendaService.listar(termo, pendentes, pageable));
    }

    /**
     * Detalhe completo de uma encomenda.
     */
    @GetMapping("/{id}")
    @Operation(summary = "Retorna dados completos de uma encomenda")
    public ResponseEntity<EncomendaResponse> buscar(@PathVariable Long id) {
        return ResponseEntity.ok(encomendaService.buscarPorId(id));
    }

    /**
     * Registra nova encomenda. Protocolo ENC-YYYYMMDD-XXXX gerado automaticamente.
     * Telefone do destinatário resolvido automaticamente pelo cadastro do morador.
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','SINDICO','SUBSINDICO','PORTEIRO','ZELADOR')")
    @Operation(summary = "Registra nova encomenda. Protocolo gerado automaticamente.")
    public ResponseEntity<EncomendaResponse> registrar(
            @Valid @RequestBody EncomendaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(encomendaService.registrar(request));
    }

    /**
     * Atualiza dados de uma encomenda.
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','SINDICO','SUBSINDICO','PORTEIRO','ZELADOR')")
    @Operation(summary = "Atualiza dados de uma encomenda")
    public ResponseEntity<EncomendaResponse> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody EncomendaRequest request) {
        return ResponseEntity.ok(encomendaService.atualizar(id, request));
    }

    /**
     * Registra a retirada da encomenda.
     * Retorna 409 se a encomenda já foi retirada anteriormente.
     */
    @PatchMapping("/{id}/retirada")
    @PreAuthorize("hasAnyRole('ADMIN','SINDICO','SUBSINDICO','PORTEIRO','ZELADOR')")
    @Operation(summary = "Registra retirada. Retorna 409 se já retirada.")
    public ResponseEntity<EncomendaResponse> registrarRetirada(
            @PathVariable Long id,
            @Valid @RequestBody RegistrarRetiradaRequest request) {
        return ResponseEntity.ok(encomendaService.registrarRetirada(id, request));
    }

    /**
     * Gera link WhatsApp para notificar o morador.
     * - Valida se o telefone está cadastrado (422 se ausente)
     * - Registra notificação nas observações da encomenda
     * - Retorna a URL para o cliente abrir no navegador
     */
    @PatchMapping("/{id}/notificar")
    @PreAuthorize("hasAnyRole('ADMIN','SINDICO','SUBSINDICO','PORTEIRO','ZELADOR')")
    @Operation(summary = "Gera link wa.me para notificar o morador. Registra nota nas observações.")
    public ResponseEntity<Map<String, String>> notificarWhatsApp(@PathVariable Long id) {
        String link = encomendaService.gerarLinkWhatsApp(id);
        return ResponseEntity.ok(Map.of("url", link));
    }

    /**
     * Exclui uma encomenda.
     * Restrito exclusivamente a ADMIN e SINDICO.
     * Porteiro e Zelador recebem 403 ao tentar executar esta operação.
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','SINDICO')")
    @Operation(summary = "Exclui uma encomenda. Restrito a ADMIN e SINDICO.")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        encomendaService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
