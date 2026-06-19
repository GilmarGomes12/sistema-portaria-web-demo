package com.ghg.Portaria.domain.visitante.dto;

import com.ghg.Portaria.domain.visitante.Visita;

import java.time.LocalDate;
import java.time.LocalTime;

public record VisitaResponse(
        Long id,
        String codigo,
        String nomeVisitante,
        String bloco,
        String apartamento,
        LocalDate dataVisita,
        LocalTime horaEntrada,
        LocalTime horaSaida,
        String quemAutorizou,
        String observacoes,
        Long perfilId,
        Long moradorId,
        String nomeMorador
) {
    public static VisitaResponse from(Visita v) {
        return new VisitaResponse(
                v.getId(),
                v.getCodigo(),
                v.getNomeVisitante(),
                v.getBloco(),
                v.getApartamento(),
                v.getDataVisita(),
                v.getHoraEntrada(),
                v.getHoraSaida(),
                v.getQuemAutorizou(),
                v.getObservacoes(),
                v.getPerfil() != null ? v.getPerfil().getId() : null,
                v.getMorador() != null ? v.getMorador().getId() : null,
                v.getMorador() != null ? v.getMorador().getNome() : null
        );
    }
}
