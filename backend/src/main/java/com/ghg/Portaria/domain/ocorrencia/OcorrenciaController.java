package com.ghg.Portaria.domain.ocorrencia;

import com.ghg.Portaria.domain.ocorrencia.dto.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/v1/ocorrencias")
@RequiredArgsConstructor
@Tag(name = "Ocorrências", description = "Registro e consulta de ocorrências no condomínio")
public class OcorrenciaController {

    private final OcorrenciaService ocorrenciaService;

    /**
     * Lista todas as ocorrências.
     * Parâmetro opcional ?data=dd/MM/yyyy filtra por data de ocorrência.
     */
    @GetMapping
    @Operation(summary = "Lista ocorrências. ?data=dd/MM/yyyy filtra por data.")
    public ResponseEntity<List<OcorrenciaResumoResponse>> listar(
            @RequestParam(required = false) String data) {
        return ResponseEntity.ok(ocorrenciaService.listar(data));
    }

    /**
     * Retorna ocorrência completa com todos os anexos (imagens em base64).
     */
    @GetMapping("/{protocolo}")
    @Operation(summary = "Retorna ocorrência completa com anexos em base64")
    public ResponseEntity<OcorrenciaResponse> buscar(@PathVariable String protocolo) {
        return ResponseEntity.ok(ocorrenciaService.buscarPorProtocolo(protocolo));
    }

    /**
     * Registra nova ocorrência.
     * Part 'dados': JSON com nomeFuncionario e descricao (e protocolo opcional).
     * Part 'fotos': arquivos de imagem (JPG, PNG, GIF), máx. 10 por 5 MB cada.
     */
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('ADMIN','SINDICO','SUBSINDICO','PORTEIRO','ZELADOR')")
    @Operation(summary = "Registra ocorrência. Part 'dados' (JSON) + 'fotos' (opcional).")
    public ResponseEntity<OcorrenciaResponse> registrar(
            @RequestPart("dados") @Valid OcorrenciaRequest request,
            @RequestPart(value = "fotos", required = false) List<MultipartFile> fotos) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ocorrenciaService.registrar(request, fotos));
    }

    /**
     * Retorna os bytes brutos de um anexo de imagem.
     * Útil para carregar imagens individualmente sem o payload base64 completo.
     */
    @GetMapping("/{protocolo}/anexos/{id}")
    @Operation(summary = "Retorna bytes brutos de um anexo de imagem")
    public ResponseEntity<byte[]> getAnexo(
            @PathVariable String protocolo,
            @PathVariable Long id) {
        AnexoOcorrencia anexo = ocorrenciaService.getAnexo(protocolo, id);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(anexo.getTipoMime()))
                .contentLength(anexo.getTamanhoBytes())
                .body(anexo.getImagemBlob());
    }

    /**
     * Exclui ocorrência e todos os seus anexos (ON DELETE CASCADE).
     * Restrito a Admin e Síndico.
     */
    @DeleteMapping("/{protocolo}")
    @PreAuthorize("hasAnyRole('ADMIN','SINDICO')")
    @Operation(summary = "Exclui ocorrência. Restrito a Admin e Síndico.")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable String protocolo) {
        ocorrenciaService.excluir(protocolo);
    }
}
