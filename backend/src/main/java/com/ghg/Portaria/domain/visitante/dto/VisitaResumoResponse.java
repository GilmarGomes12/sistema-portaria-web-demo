package com.ghg.Portaria.domain.visitante.dto;

import com.ghg.Portaria.domain.visitante.Visita;

import java.time.LocalDate;
import java.time.LocalTime;

/** Projeção resumida usada na listagem/tabela. */
public record VisitaResumoResponse(
        Long id,
        String codigo,
        String nomeVisitante,
        String bloco,
        String apartamento,
        LocalDate dataVisita,
        LocalTime horaEntrada,
        LocalTime horaSaida,
        String quemAutorizou,
        String observacoes
) {
    public static VisitaResumoResponse from(Visita v) {
        return new VisitaResumoResponse(
                v.getId(),
                v.getCodigo(),
                v.getNomeVisitante(),
                v.getBloco(),
                v.getApartamento(),
                v.getDataVisita(),
                v.getHoraEntrada(),
                v.getHoraSaida(),
                v.getQuemAutorizou(),
                v.getObservacoes()
        );
    }
}
