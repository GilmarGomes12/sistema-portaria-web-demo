package com.ghg.Portaria.domain.ocorrencia.dto;

import com.ghg.Portaria.domain.ocorrencia.Ocorrencia;
import com.ghg.Portaria.domain.ocorrencia.OcorrenciaStatus;

import java.time.OffsetDateTime;

public record OcorrenciaResumoResponse(
        String protocolo,
        OffsetDateTime dataHora,
        String nomeFuncionario,
        /** Primeiros 100 caracteres da descrição. */
        String descricaoInicio,
        long totalAnexos,
        OcorrenciaStatus status
) {
    public static OcorrenciaResumoResponse from(Ocorrencia o, long totalAnexos) {
        String desc   = o.getDescricao();
        String inicio = (desc != null && desc.length() > 100) ? desc.substring(0, 100) + "…" : desc;
        return new OcorrenciaResumoResponse(
                o.getProtocolo(),
                o.getDataHora(),
                o.getNomeFuncionario(),
                inicio,
                totalAnexos,
                o.getStatus()
        );
    }
}
