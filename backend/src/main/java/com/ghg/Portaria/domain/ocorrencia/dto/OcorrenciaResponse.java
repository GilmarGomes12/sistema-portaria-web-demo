package com.ghg.Portaria.domain.ocorrencia.dto;

import com.ghg.Portaria.domain.ocorrencia.Ocorrencia;
import com.ghg.Portaria.domain.ocorrencia.OcorrenciaStatus;
import com.ghg.Portaria.domain.ocorrencia.AnexoOcorrencia;

import java.time.OffsetDateTime;
import java.util.List;

public record OcorrenciaResponse(
        String protocolo,
        OffsetDateTime dataHora,
        String nomeFuncionario,
        String descricao,
        OcorrenciaStatus status,
        OffsetDateTime criadoEm,
        List<AnexoOcorrenciaResponse> anexos
) {
    public static OcorrenciaResponse from(Ocorrencia o, List<AnexoOcorrencia> anexos) {
        return new OcorrenciaResponse(
                o.getProtocolo(),
                o.getDataHora(),
                o.getNomeFuncionario(),
                o.getDescricao(),
                o.getStatus(),
                o.getCriadoEm(),
                anexos.stream().map(AnexoOcorrenciaResponse::from).toList()
        );
    }
}
