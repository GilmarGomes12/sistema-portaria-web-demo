package com.ghg.Portaria.domain.ocorrencia.dto;

import com.ghg.Portaria.domain.ocorrencia.AnexoOcorrencia;

import java.time.OffsetDateTime;
import java.util.Base64;

public record AnexoOcorrenciaResponse(
        Long id,
        String nomeArquivo,
        String tipoMime,
        Long tamanhoBytes,
        OffsetDateTime dataUpload,
        String descricaoAnexo,
        Integer ordemExibicao,
        String imagemBase64
) {
    public static AnexoOcorrenciaResponse from(AnexoOcorrencia a) {
        return new AnexoOcorrenciaResponse(
                a.getId(),
                a.getNomeArquivo(),
                a.getTipoMime(),
                a.getTamanhoBytes(),
                a.getDataUpload(),
                a.getDescricaoAnexo(),
                a.getOrdemExibicao(),
                Base64.getEncoder().encodeToString(a.getImagemBlob())
        );
    }
}
