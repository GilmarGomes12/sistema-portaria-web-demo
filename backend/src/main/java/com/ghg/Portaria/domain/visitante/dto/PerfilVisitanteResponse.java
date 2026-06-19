package com.ghg.Portaria.domain.visitante.dto;

import com.ghg.Portaria.domain.visitante.PerfilVisitante;

public record PerfilVisitanteResponse(
        Long id,
        String nome,
        String rg,
        String telefone
) {
    public static PerfilVisitanteResponse from(PerfilVisitante p) {
        return new PerfilVisitanteResponse(p.getId(), p.getNome(), p.getRg(), p.getTelefone());
    }
}
